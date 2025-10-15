package com.example.runner;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * GameClient renders the endless runner locally using Swing and relays player
 * input to the server. The server remains authoritative and broadcasts the
 * simulation state to every client.
 */
public class GameClient extends JFrame {
    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 540;
    private static final double WORLD_HEIGHT = 12.0;
    private static final double PLAYER_X = 5.0;
    private static final double PLAYER_WIDTH = 1.4;
    private static final double PLAYER_HEIGHT = 2.4;
    private static final double OBSTACLE_WIDTH = 1.6;
    private static final double OBSTACLE_HEIGHT = 2.0;

    private final transient Socket socket;
    private final transient PrintWriter writer;
    private final transient BufferedReader reader;

    private final AtomicBoolean running = new AtomicBoolean(true);
    private volatile Role role = Role.SPECTATOR;

    private final GamePanel panel = new GamePanel();

    private volatile boolean serverRunning = true;
    private volatile double scoreOne;
    private volatile double scoreTwo;
    private volatile int winsOne;
    private volatile int winsTwo;
    private volatile double playerOneY;
    private volatile double playerTwoY;
    private volatile List<Double> obstacles = new ArrayList<>();

    private GameClient(String host, int port) throws IOException {
        super("Endless Runner - Cliente");
        this.socket = new Socket(host, port);
        this.writer = new PrintWriter(socket.getOutputStream(), true);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        add(panel);
        addKeyListener(new InputHandler());

        new Thread(this::listenLoop, "network-listener").start();
        Timer timer = new Timer(16, panel);
        timer.start();
    }

    private void listenLoop() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                processMessage(line);
            }
        } catch (IOException e) {
            System.err.println("Conexión cerrada: " + e.getMessage());
        } finally {
            running.set(false);
            closeQuietly();
        }
    }

    private void processMessage(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 0) {
            return;
        }
        switch (parts[0]) {
            case "ROLE":
                if (parts.length >= 2) {
                    switch (parts[1]) {
                        case "PLAYER1":
                            role = Role.PLAYER_ONE;
                            break;
                        case "PLAYER2":
                            role = Role.PLAYER_TWO;
                            break;
                        default:
                            role = Role.SPECTATOR;
                            break;
                    }
                    panel.setStatus("Rol asignado: " + role.getDisplay());
                }
                break;
            case "MESSAGE":
                if (parts.length >= 2) {
                    panel.setStatus(parts[1]);
                }
                break;
            case "STATE":
                parseState(parts);
                break;
            default:
                break;
        }
    }

    private void parseState(String[] parts) {
        if (parts.length < 9) {
            return;
        }
        serverRunning = Boolean.parseBoolean(parts[1]);
        scoreOne = parseDouble(parts[2]);
        scoreTwo = parseDouble(parts[3]);
        playerOneY = parseDouble(parts[4]);
        playerTwoY = parseDouble(parts[5]);
        winsOne = (int) parseDouble(parts[6]);
        winsTwo = (int) parseDouble(parts[7]);
        obstacles = parseObstacleList(parts[8]);
        panel.repaint();
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private List<Double> parseObstacleList(String csv) {
        List<Double> list = new ArrayList<>();
        if (csv == null || csv.isEmpty()) {
            return list;
        }
        String[] items = csv.split(",");
        for (String item : items) {
            try {
                list.add(Double.parseDouble(item));
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }

    private void sendCommand(String command) {
        writer.println(command);
    }

    private void closeQuietly() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    private class InputHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (role == Role.PLAYER_ONE && e.getKeyCode() == KeyEvent.VK_W) {
                sendCommand("JUMP");
            } else if (role == Role.PLAYER_TWO && e.getKeyCode() == KeyEvent.VK_UP) {
                sendCommand("JUMP");
            }
            if (e.getKeyCode() == KeyEvent.VK_R) {
                sendCommand("RESTART");
            }
        }
    }

    private class GamePanel extends JPanel implements ActionListener {
        private static final int GROUND_HEIGHT = 80;
        private String statusText = "Conectando...";

        GamePanel() {
            setBackground(new Color(12, 22, 38));
        }

        void setStatus(String status) {
            this.statusText = status;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int groundY = getHeight() - GROUND_HEIGHT;
            g2d.setColor(new Color(20, 45, 70));
            g2d.fillRect(0, groundY, getWidth(), GROUND_HEIGHT);

            drawObstacles(g2d);
            drawPlayers(g2d);
            drawHud(g2d);
        }

        private void drawObstacles(Graphics2D g2d) {
            g2d.setColor(new Color(255, 200, 87));
            for (Double obstacleX : obstacles) {
                int screenX = scaleX(obstacleX);
                int width = scaleWidth(OBSTACLE_WIDTH);
                int height = scaleHeight(OBSTACLE_HEIGHT);
                int y = getHeight() - GROUND_HEIGHT - height;
                g2d.fillRoundRect(screenX, y, width, height, 12, 12);
            }
        }

        private void drawPlayers(Graphics2D g2d) {
            g2d.setColor(new Color(80, 220, 255));
            int p1x = scaleX(PLAYER_X);
            int p1h = scaleHeight(PLAYER_HEIGHT);
            int p1y = getHeight() - GROUND_HEIGHT - p1h - scaleHeight(playerOneY);
            g2d.fillRoundRect(p1x, p1y, scaleWidth(PLAYER_WIDTH), p1h, 18, 18);

            g2d.setColor(new Color(255, 120, 160));
            int p2x = scaleX(PLAYER_X + 3.5);
            int p2h = scaleHeight(PLAYER_HEIGHT);
            int p2y = getHeight() - GROUND_HEIGHT - p2h - scaleHeight(playerTwoY);
            g2d.fillRoundRect(p2x, p2y, scaleWidth(PLAYER_WIDTH), p2h, 18, 18);
        }

        private void drawHud(Graphics2D g2d) {
            g2d.setColor(new Color(0, 0, 0, 140));
            g2d.fillRoundRect(20, 20, 320, 140, 20, 20);
            g2d.setColor(Color.WHITE);
            g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 18f));
            g2d.drawString(String.format(Locale.US, "Jugador 1: %.1fs", scoreOne), 40, 60);
            g2d.drawString(String.format(Locale.US, "Jugador 2: %.1fs", scoreTwo), 40, 90);
            g2d.drawString(String.format(Locale.US, "Victorias 1: %d | 2: %d", winsOne, winsTwo), 40, 120);

            g2d.setFont(g2d.getFont().deriveFont(Font.PLAIN, 16f));
            String roleText = "Rol: " + role.getDisplay();
            g2d.drawString(roleText, 40, 150);

            String instructions = "Controles - P1: W, P2: Flecha arriba, R: Reiniciar";
            g2d.drawString(instructions, 40, getHeight() - 40);

            if (!serverRunning) {
                g2d.setColor(new Color(255, 80, 80));
                g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 26f));
                g2d.drawString("¡Fin del juego! Pulsa R para reiniciar", 260, 100);
            }

            g2d.setFont(g2d.getFont().deriveFont(Font.PLAIN, 14f));
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.drawString(statusText, 40, getHeight() - 20);
        }

        private int scaleX(double worldX) {
            double normalized = worldX / 30.0;
            return (int) (normalized * getWidth());
        }

        private int scaleWidth(double worldWidth) {
            double normalized = worldWidth / 30.0;
            return (int) (normalized * getWidth());
        }

        private int scaleHeight(double worldHeight) {
            double normalized = worldHeight / WORLD_HEIGHT;
            return (int) (normalized * (getHeight() - GROUND_HEIGHT));
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!running.get()) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        }
    }

    private enum Role {
        PLAYER_ONE("Jugador 1"),
        PLAYER_TWO("Jugador 2"),
        SPECTATOR("Espectador");

        private final String display;

        Role(String display) {
            this.display = display;
        }

        String getDisplay() {
            return display;
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Uso: java com.example.runner.GameClient <host> <puerto>");
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            try {
                GameClient client = new GameClient(args[0], Integer.parseInt(args[1]));
                client.setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "No se pudo conectar al servidor: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
