const canvas = document.getElementById("game");
const ctx = canvas.getContext("2d");
const restartBtn = document.getElementById("restart");
const scoreP1 = document.getElementById("score-p1");
const scoreP2 = document.getElementById("score-p2");
const connectionStatus = document.getElementById("connection-status");

const groundY = canvas.height - 60;
const playerBindings = {
  1: new Set(["KeyW", "Space"]),
  2: new Set(["ArrowUp", "Numpad8"]),
};

const gameState = {
  players: [],
  obstacles: [],
  distance: 0,
  running: false,
};

let socket;
let assignedPlayerId = null;
let reconnectAttempts = 0;
let reconnectTimer = null;

function getWebSocketURL() {
  const protocol = window.location.protocol === "https:" ? "wss" : "ws";
  const host = window.location.host || "localhost:3000";
  return `${protocol}://${host}/ws`;
}

function connect() {
  clearTimeout(reconnectTimer);
  const url = getWebSocketURL();
  socket = new WebSocket(url);
  updateStatusText("Conectando...", "");

  socket.addEventListener("open", () => {
    reconnectAttempts = 0;
    updateStatusText("Conectado", "");
  });

  socket.addEventListener("close", () => {
    updateStatusText("Desconectado. Reintentando...", "disconnected");
    scheduleReconnect();
  });

  socket.addEventListener("error", () => {
    updateStatusText("Error de conexión", "disconnected");
  });

  socket.addEventListener("message", (event) => {
    try {
      const payload = JSON.parse(event.data);
      if (payload.type === "assign") {
        handleAssign(payload);
      } else if (payload.type === "state") {
        handleState(payload.state);
      }
    } catch (error) {
      console.error("Mensaje inválido", error);
    }
  });
}

function scheduleReconnect() {
  reconnectAttempts += 1;
  const delay = Math.min(1000 * 2 ** (reconnectAttempts - 1), 10000);
  reconnectTimer = setTimeout(connect, delay);
}

function handleAssign({ playerId, label, role }) {
  if (role === "spectator") {
    assignedPlayerId = null;
    updateStatusText("Modo espectador", "spectator");
  } else {
    assignedPlayerId = playerId;
    const displayLabel = label ?? `Jugador ${playerId}`;
    updateStatusText(`Conectado como ${displayLabel}`, "");
  }
  updateRestartVisibility();
  updateScoreboard();
}

function handleState(state) {
  gameState.players = state.players ?? [];
  gameState.obstacles = state.obstacles ?? [];
  gameState.distance = state.distance ?? 0;
  gameState.running = Boolean(state.running);
  updateScoreboard();
  updateRestartVisibility();
}

function updateStatusText(text, modifierClass) {
  connectionStatus.textContent = text;
  connectionStatus.classList.remove("disconnected", "spectator");
  if (modifierClass) {
    connectionStatus.classList.add(modifierClass);
  }
}

function updateScoreboard() {
  scoreP1.textContent = formatPlayerScore(1);
  scoreP2.textContent = formatPlayerScore(2);
}

function formatPlayerScore(id) {
  const fallbackLabel = `Jugador ${id}`;
  const player = gameState.players.find((p) => p.id === id);
  if (!player) {
    return `${fallbackLabel}: — (esperando)`;
  }

  const label = player.label ?? fallbackLabel;
  const score = Number.isFinite(player.score) ? player.score : 0;

  if (!player.connected) {
    return `${label}: ${score} (libre)`;
  }

  const statusSuffix = (() => {
    const base = player.alive ? "" : " - KO";
    if (assignedPlayerId === player.id) {
      return ` (Tú${base})`;
    }
    return player.alive ? " (conectado)" : " (KO)";
  })();

  return `${label}: ${score}${statusSuffix}`;
}

function updateRestartVisibility() {
  const canShow =
    assignedPlayerId !== null &&
    socket &&
    socket.readyState === WebSocket.OPEN &&
    !gameState.running &&
    gameState.players.some((player) => player.connected);

  restartBtn.classList.toggle("hidden", !canShow);
  restartBtn.disabled = !canShow;
}

function sendMessage(message) {
  if (!socket || socket.readyState !== WebSocket.OPEN) return;
  socket.send(JSON.stringify(message));
}

function handleJumpRequest() {
  if (assignedPlayerId === null) return;
  sendMessage({ type: "input", action: "jump" });
}

document.addEventListener("keydown", (event) => {
  if (event.repeat) return;
  if (assignedPlayerId === null) return;
  const bindings = playerBindings[assignedPlayerId];
  if (bindings?.has(event.code)) {
    event.preventDefault();
    handleJumpRequest();
  }
});

restartBtn.addEventListener("click", () => {
  sendMessage({ type: "restart" });
});

function drawBackground() {
  const gradient = ctx.createLinearGradient(0, 0, 0, canvas.height);
  gradient.addColorStop(0, "#1e293b");
  gradient.addColorStop(1, "#0f172a");
  ctx.fillStyle = gradient;
  ctx.fillRect(0, 0, canvas.width, canvas.height);

  ctx.fillStyle = "rgba(226, 232, 240, 0.8)";
  for (let i = 0; i < 40; i += 1) {
    const x = (i * 97 + gameState.distance * 3) % canvas.width;
    const y = (i * 53) % (groundY - 40);
    ctx.fillRect(x, y, 2, 2);
  }
}

function drawGround() {
  ctx.fillStyle = "#16a34a";
  ctx.fillRect(0, groundY, canvas.width, canvas.height - groundY);
  ctx.fillStyle = "#14532d";
  ctx.fillRect(0, groundY, canvas.width, 4);
}

function drawObstacles() {
  ctx.fillStyle = "#f87171";
  gameState.obstacles.forEach((obstacle) => {
    ctx.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
  });
}

function drawPlayers() {
  gameState.players.forEach((player) => {
    if (!player.connected) return;
    ctx.fillStyle = player.alive ? player.color : "#64748b";
    ctx.fillRect(player.x, player.y, player.width, player.height);
    ctx.fillStyle = "rgba(15, 23, 42, 0.8)";
    ctx.fillRect(player.x + 8, player.y + 12, 10, 10);
  });
}

function render() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  drawBackground();
  drawGround();
  drawObstacles();
  drawPlayers();
  requestAnimationFrame(render);
}

connect();
render();
