package com.example.runner;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * GameServer maintains the authoritative simulation for the endless runner and
 * broadcasts the state to every connected client. Two clients at a time are
 * assigned as players, while any extra connections become spectators. Clients
 * send commands (jump / restart) as single-line messages that the server turns
 * into simulation events.
 */
public class GameServer {
    private static final double FRAME_TIME_SECONDS = 1.0 / 60.0;
    private static final double GRAVITY = -60.0;
    private static final double JUMP_VELOCITY = 22.0;
    private static final double GROUND_Y = 0.0;
    private static final double PLAYER_X = 5.0;
    private static final double PLAYER_WIDTH = 1.4;
    private static final double OBSTACLE_WIDTH = 1.6;
    private static final double OBSTACLE_HEIGHT = 2.0;
    private static final double WORLD_WIDTH = 40.0;
    private static final double OBSTACLE_SPAWN_MIN = 12.0;
    private static final double OBSTACLE_SPAWN_MAX = 18.0;
    private static final double SCROLL_SPEED = 12.0;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "game-loop");
        t.setDaemon(true);
        return t;
    });

    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final GameState state = new GameState();

    private final AtomicBoolean running = new AtomicBoolean(true);

    private volatile ClientHandler playerOne;
    private volatile ClientHandler playerTwo;

    private final Object stateLock = new Object();

    public static void main(String[] args) throws IOException {
        int port = 7777;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        new GameServer().start(port);
    }

    private void start(int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.printf(Locale.US, "Game server listening on port %d%n", port);
            scheduler.scheduleAtFixedRate(this::tick, 0, (long) (FRAME_TIME_SECONDS * 1000), TimeUnit.MILLISECONDS);
            while (running.get()) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                handler.start();
            }
        } finally {
            shutdown();
        }
    }

    private void shutdown() {
        running.set(false);
        scheduler.shutdownNow();
        clients.forEach(ClientHandler::closeQuietly);
        clients.clear();
    }

    private void tick() {
        synchronized (stateLock) {
            state.update(FRAME_TIME_SECONDS);
            broadcastState();
        }
    }

    private void broadcastState() {
        String payload = state.toPayload();
        for (ClientHandler client : clients) {
            client.send(payload);
        }
    }

    private void handleCommand(ClientHandler sender, String command) {
        switch (command.trim().toUpperCase(Locale.ROOT)) {
            case "JUMP":
                synchronized (stateLock) {
                    if (sender == playerOne) {
                        state.queueJump(0);
                    } else if (sender == playerTwo) {
                        state.queueJump(1);
                    }
                }
                break;
            case "RESTART":
                synchronized (stateLock) {
                    state.tryRestart();
                }
                break;
            default:
                sender.send("MESSAGE|Comando desconocido: " + command);
        }
    }

    private class ClientHandler extends Thread {
        private final Socket socket;
        private PrintWriter out;
        private volatile boolean open = true;
        private Role role = Role.SPECTATOR;

        ClientHandler(Socket socket) {
            super("client-" + socket.getInetAddress().getHostAddress());
            this.socket = socket;
        }

        @Override
        public void run() {
            System.out.printf("Nueva conexión desde %s%n", socket.getRemoteSocketAddress());
            try (Socket s = socket;
                 var reader = new java.io.BufferedReader(new java.io.InputStreamReader(s.getInputStream()));
                 PrintWriter writer = new PrintWriter(s.getOutputStream(), true)) {
                this.out = writer;
                assignRole();
                writer.println("MESSAGE|Conectado al servidor. Rol: " + role);
                String line;
                while (open && (line = reader.readLine()) != null) {
                    handleCommand(this, line);
                }
            } catch (IOException e) {
                if (open) {
                    System.err.println("Error en cliente " + socket.getRemoteSocketAddress() + ": " + e.getMessage());
                }
            } finally {
                closeQuietly();
            }
        }

        private void assignRole() {
            if (playerOne == null) {
                playerOne = this;
                role = Role.PLAYER_ONE;
                state.markPlayerConnected(0);
                send("ROLE|PLAYER1");
            } else if (playerTwo == null) {
                playerTwo = this;
                role = Role.PLAYER_TWO;
                state.markPlayerConnected(1);
                send("ROLE|PLAYER2");
            } else {
                role = Role.SPECTATOR;
                send("ROLE|SPECTATOR");
            }
        }

        void send(String message) {
            PrintWriter writer = out;
            if (writer != null) {
                writer.println(message);
            }
        }

        void closeQuietly() {
            open = false;
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            clients.remove(this);
            synchronized (stateLock) {
                if (playerOne == this) {
                    playerOne = null;
                    state.markPlayerDisconnected(0);
                } else if (playerTwo == this) {
                    playerTwo = null;
                    state.markPlayerDisconnected(1);
                }
            }
        }
    }

    private enum Role {
        PLAYER_ONE,
        PLAYER_TWO,
        SPECTATOR
    }

    private static class GameState {
        private final Player[] players = new Player[] { new Player(), new Player() };
        private final List<Obstacle> obstacles = new ArrayList<>();
        private final boolean[] jumpQueued = new boolean[2];
        private boolean running = true;
        private double lastSpawnDistance = OBSTACLE_SPAWN_MIN;
        private double[] scores = new double[2];
        private int[] wins = new int[2];

        GameState() {
            resetPlayers();
            spawnInitialObstacles();
        }

        void queueJump(int index) {
            if (index < 0 || index >= players.length) {
                return;
            }
            if (!running) {
                return;
            }
            if (!players[index].connected) {
                return;
            }
            jumpQueued[index] = true;
        }

        void markPlayerDisconnected(int index) {
            if (index >= 0 && index < players.length) {
                players[index].connected = false;
            }
        }

        void markPlayerConnected(int index) {
            if (index >= 0 && index < players.length) {
                Player player = players[index];
                player.connected = true;
                player.y = GROUND_Y;
                player.velocity = 0.0;
                scores[index] = 0.0;
            }
        }

        void update(double deltaSeconds) {
            if (!running) {
                return;
            }
            for (int i = 0; i < players.length; i++) {
                Player player = players[i];
                if (!player.connected) {
                    continue;
                }
                if (jumpQueued[i] && player.onGround()) {
                    player.velocity = JUMP_VELOCITY;
                    jumpQueued[i] = false;
                }
                player.velocity += GRAVITY * deltaSeconds;
                player.y += player.velocity * deltaSeconds;
                if (player.y <= GROUND_Y) {
                    player.y = GROUND_Y;
                    player.velocity = 0.0;
                }
            }
            if (obstacles.isEmpty() || obstacles.get(obstacles.size() - 1).x < WORLD_WIDTH - lastSpawnDistance) {
                double distance = OBSTACLE_SPAWN_MIN + Math.random() * (OBSTACLE_SPAWN_MAX - OBSTACLE_SPAWN_MIN);
                lastSpawnDistance = distance;
                obstacles.add(new Obstacle(WORLD_WIDTH + distance));
            }
            List<Obstacle> toRemove = new ArrayList<>();
            for (Obstacle obstacle : obstacles) {
                obstacle.x -= SCROLL_SPEED * deltaSeconds;
                if (obstacle.x + OBSTACLE_WIDTH < 0) {
                    toRemove.add(obstacle);
                }
                for (int i = 0; i < players.length; i++) {
                    Player player = players[i];
                    if (!player.connected) {
                        continue;
                    }
                    if (collides(player, obstacle)) {
                        running = false;
                        wins[1 - i] += 1;
                        break;
                    }
                }
                if (!running) {
                    break;
                }
            }
            obstacles.removeAll(toRemove);
            if (!running) {
                return;
            }
            for (int i = 0; i < scores.length; i++) {
                if (players[i].connected) {
                    scores[i] += deltaSeconds;
                }
            }
        }

        private boolean collides(Player player, Obstacle obstacle) {
            double playerRight = PLAYER_X + PLAYER_WIDTH;
            double obstacleLeft = obstacle.x;
            double obstacleRight = obstacle.x + OBSTACLE_WIDTH;
            if (playerRight < obstacleLeft || PLAYER_X > obstacleRight) {
                return false;
            }
            return player.y < OBSTACLE_HEIGHT;
        }

        void tryRestart() {
            if (running) {
                return;
            }
            running = true;
            resetPlayers();
            obstacles.clear();
            spawnInitialObstacles();
            scores = new double[2];
        }

        private void resetPlayers() {
            for (Player player : players) {
                player.y = GROUND_Y;
                player.velocity = 0.0;
            }
        }

        private void spawnInitialObstacles() {
            obstacles.clear();
            obstacles.add(new Obstacle(WORLD_WIDTH + 10));
            obstacles.add(new Obstacle(WORLD_WIDTH + 20));
        }

        String toPayload() {
            List<String> obstacleStrings = new ArrayList<>();
            for (Obstacle obstacle : obstacles) {
                obstacleStrings.add(String.format(Locale.US, "%.2f", obstacle.x));
            }
            return String.join("|",
                    "STATE",
                    Boolean.toString(running),
                    String.format(Locale.US, "%.2f", scores[0]),
                    String.format(Locale.US, "%.2f", scores[1]),
                    String.format(Locale.US, "%.2f", players[0].y),
                    String.format(Locale.US, "%.2f", players[1].y),
                    String.valueOf(wins[0]),
                    String.valueOf(wins[1]),
                    String.join(",", obstacleStrings));
        }
    }

    private static class Player {
        double y = GROUND_Y;
        double velocity = 0.0;
        boolean connected = false;

        boolean onGround() {
            return Math.abs(y - GROUND_Y) < 1e-4;
        }
    }

    private static class Obstacle {
        double x;

        Obstacle(double x) {
            this.x = x;
        }
    }
}
