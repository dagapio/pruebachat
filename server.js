const path = require("path");
const express = require("express");
const http = require("http");
const { WebSocketServer } = require("ws");

const PORT = process.env.PORT || 3000;
const CANVAS_WIDTH = 900;
const CANVAS_HEIGHT = 360;
const GROUND_Y = CANVAS_HEIGHT - 60;
const GRAVITY = 0.85;
const JUMP_STRENGTH = 16;
const OBSTACLE_MIN_GAP = 220;
const TICK_RATE = 1000 / 60;

const app = express();
app.use(express.static(path.join(__dirname)));

const server = http.createServer(app);
const wss = new WebSocketServer({ server, path: "/ws" });

const players = [
  {
    id: 1,
    label: "Jugador 1",
    color: "#facc15",
    spawnX: 90,
  },
  {
    id: 2,
    label: "Jugador 2",
    color: "#38bdf8",
    spawnX: 150,
  },
].map((base) => ({
  ...base,
  width: 42,
  height: 58,
  x: base.spawnX,
  y: GROUND_Y - 58,
  velocityY: 0,
  score: 0,
  isJumping: false,
  alive: false,
  connected: false,
  socket: null,
}));

let obstacles = [];
let gameSpeed = 6;
let distance = 0;
let running = false;
let lastUpdate = Date.now();

function resetGame() {
  obstacles = [];
  gameSpeed = 6;
  distance = 0;
  running = players.some((player) => player.connected);
  lastUpdate = Date.now();

  players.forEach((player) => {
    player.x = player.spawnX;
    player.y = GROUND_Y - player.height;
    player.velocityY = 0;
    player.score = 0;
    player.isJumping = false;
    player.alive = player.connected;
  });

  broadcastState();
}

function spawnObstacle() {
  const height = 40 + Math.random() * 40;
  const width = 26 + Math.random() * 24;
  obstacles.push({
    x: CANVAS_WIDTH + width,
    y: GROUND_Y - height,
    width,
    height,
  });
}

function updateObstacles() {
  if (obstacles.length === 0) {
    spawnObstacle();
  }

  const lastObstacle = obstacles[obstacles.length - 1];
  const gap = CANVAS_WIDTH - (lastObstacle ? lastObstacle.x : 0);
  if (gap > OBSTACLE_MIN_GAP + Math.random() * 160) {
    spawnObstacle();
  }

  obstacles.forEach((obstacle) => {
    obstacle.x -= gameSpeed;
  });

  obstacles = obstacles.filter((obstacle) => obstacle.x + obstacle.width > 0);
}

function applyPhysics(player) {
  if (!player.connected || !player.alive) return;
  player.velocityY += GRAVITY;
  player.y += player.velocityY;

  if (player.y >= GROUND_Y - player.height) {
    player.y = GROUND_Y - player.height;
    player.velocityY = 0;
    player.isJumping = false;
  }
}

function checkCollisions() {
  players.forEach((player) => {
    if (!player.connected || !player.alive) return;

    for (const obstacle of obstacles) {
      const horizontalOverlap =
        player.x < obstacle.x + obstacle.width &&
        player.x + player.width > obstacle.x;
      const verticalOverlap =
        player.y < obstacle.y + obstacle.height &&
        player.y + player.height > obstacle.y;

      if (horizontalOverlap && verticalOverlap) {
        player.alive = false;
        player.score = Math.floor(distance);
        break;
      }
    }
  });

  if (players.every((player) => !player.connected || !player.alive)) {
    running = false;
  }
}

function updateScores(delta) {
  distance += delta * gameSpeed * 0.01;
  players.forEach((player) => {
    if (player.connected && player.alive) {
      player.score = Math.floor(distance);
    }
  });
}

function gameStep(delta) {
  players.forEach(applyPhysics);
  updateObstacles();
  checkCollisions();
  updateScores(delta);
  gameSpeed += 0.0008 * delta;
}

function serializeState() {
  return {
    type: "state",
    state: {
      players: players.map((player) => ({
        id: player.id,
        label: player.label,
        color: player.color,
        width: player.width,
        height: player.height,
        x: player.x,
        y: player.y,
        score: player.score,
        alive: player.alive,
        connected: player.connected,
      })),
      obstacles: obstacles.map((obstacle) => ({
        x: obstacle.x,
        y: obstacle.y,
        width: obstacle.width,
        height: obstacle.height,
      })),
      distance,
      running,
    },
  };
}

function broadcastState() {
  const message = JSON.stringify(serializeState());
  wss.clients.forEach((client) => {
    if (client.readyState === client.OPEN) {
      client.send(message);
    }
  });
}

function sendState(socket) {
  if (socket.readyState === socket.OPEN) {
    socket.send(JSON.stringify(serializeState()));
  }
}

function findPlayerBySocket(socket) {
  return players.find((player) => player.socket === socket);
}

wss.on("connection", (socket) => {
  const availablePlayer = players.find((player) => !player.connected);
  if (availablePlayer) {
    availablePlayer.connected = true;
    availablePlayer.socket = socket;
    availablePlayer.alive = true;
    availablePlayer.isJumping = false;
    availablePlayer.velocityY = 0;
    availablePlayer.y = GROUND_Y - availablePlayer.height;
    socket.send(
      JSON.stringify({
        type: "assign",
        role: "player",
        playerId: availablePlayer.id,
        label: availablePlayer.label,
      }),
    );
  } else {
    socket.send(
      JSON.stringify({
        type: "assign",
        role: "spectator",
        playerId: null,
        label: null,
      }),
    );
  }

  sendState(socket);

  if (!running && players.some((player) => player.connected)) {
    resetGame();
  }

  socket.on("message", (rawMessage) => {
    let data;
    try {
      data = JSON.parse(rawMessage);
    } catch (error) {
      return;
    }

    const player = findPlayerBySocket(socket);
    if (!player || !player.connected) return;

    if (data.type === "input" && data.action === "jump") {
      if (player.alive && !player.isJumping) {
        player.velocityY = -JUMP_STRENGTH;
        player.isJumping = true;
      }
    }

    if (data.type === "restart" && !running) {
      resetGame();
    }
  });

  socket.on("close", () => {
    const player = findPlayerBySocket(socket);
    if (player) {
      player.socket = null;
      player.connected = false;
      player.alive = false;
      player.isJumping = false;
    }

    if (!players.some((p) => p.connected)) {
      running = false;
    }

    broadcastState();
  });

  socket.on("error", () => {
    socket.close();
  });
});

setInterval(() => {
  const now = Date.now();
  const delta = now - lastUpdate;
  lastUpdate = now;

  if (running) {
    gameStep(delta);
  }

  broadcastState();
}, TICK_RATE);

server.listen(PORT, () => {
  console.log(`Servidor listo en http://localhost:${PORT}`);
});
