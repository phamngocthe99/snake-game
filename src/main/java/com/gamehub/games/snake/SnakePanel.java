package com.gamehub.games.snake;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

public class SnakePanel extends JPanel {
    private static final int TILE_SIZE = 25;
    private static final int WIDTH = SnakeModel.GRID_WIDTH * TILE_SIZE;
    private static final int HEIGHT = SnakeModel.GRID_HEIGHT * TILE_SIZE;

    private final SnakeModel model = new SnakeModel();
    private final Timer timer;
    private final Runnable onEatCallback;
    private final Consumer<Integer> onGameOverCallback;
    private int baseDelayMs = 115;

    public SnakePanel(Runnable onEatCallback, Consumer<Integer> onGameOverCallback) {
        this.onEatCallback = onEatCallback;
        this.onGameOverCallback = onGameOverCallback;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 30, 46));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP, KeyEvent.VK_W -> model.setNextDirection(Direction.UP);
                    case KeyEvent.VK_DOWN, KeyEvent.VK_S -> model.setNextDirection(Direction.DOWN);
                    case KeyEvent.VK_LEFT, KeyEvent.VK_A -> model.setNextDirection(Direction.LEFT);
                    case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> model.setNextDirection(Direction.RIGHT);
                    case KeyEvent.VK_P -> {
                        model.togglePause();
                        repaint();
                    }
                    case KeyEvent.VK_SPACE -> {
                        if (model.isGameOver()) startNewGame(baseDelayMs);
                    }
                }
            }
        });

        timer = new Timer(baseDelayMs, e -> updateGame());
    }

    public void startNewGame(int delayMs) {
        this.baseDelayMs = delayMs;
        model.reset();
        timer.setDelay(delayMs);
        timer.start();
        requestFocusInWindow();
        repaint();
    }

    public void stopGame() {
        timer.stop();
    }

    private void updateGame() {
        boolean ateFood = model.step();
        if (ateFood) {
            if (onEatCallback != null) onEatCallback.run();
            int newDelay = Math.max(55, baseDelayMs - (model.getScore() / 20) * 5);
            timer.setDelay(newDelay);
        }
        if (model.isGameOver()) {
            timer.stop();
            if (onGameOverCallback != null) onGameOverCallback.accept(model.getScore());
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(42, 42, 60));
        for (int x = 0; x <= WIDTH; x += TILE_SIZE) g2.drawLine(x, 0, x, HEIGHT);
        for (int y = 0; y <= HEIGHT; y += TILE_SIZE) g2.drawLine(0, y, WIDTH, y);

        Point food = model.getFood();
        g2.setColor(new Color(243, 139, 168));
        g2.fillOval(food.x * TILE_SIZE + 3, food.y * TILE_SIZE + 3, TILE_SIZE - 6, TILE_SIZE - 6);

        var snake = model.getSnake();
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            int px = p.x * TILE_SIZE;
            int py = p.y * TILE_SIZE;
            g2.setColor(i == 0 ? new Color(166, 227, 161) : new Color(64, 160, 43));
            g2.fillRoundRect(px + 1, py + 1, TILE_SIZE - 2, TILE_SIZE - 2, 8, 8);
            if (i == 0) drawEyes(g2, px, py, model.getCurrentDir());
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString("Điểm: " + model.getScore(), 12, 24);

        if (model.isPaused()) {
            drawOverlay(g2, "TẠM DỪNG", "Nhấn P để tiếp tục", new Color(249, 226, 175));
        } else if (model.isGameOver()) {
            drawOverlay(g2, "GAME OVER", "Điểm: " + model.getScore() + "  |  Nhấn SPACE chơi lại", new Color(243, 139, 168));
        }
    }

    private void drawEyes(Graphics2D g2, int px, int py, Direction dir) {
        g2.setColor(new Color(17, 17, 27));
        int eyeSize = 4;
        switch (dir) {
            case RIGHT -> { g2.fillOval(px + 16, py + 5, eyeSize, eyeSize); g2.fillOval(px + 16, py + 15, eyeSize, eyeSize); }
            case LEFT  -> { g2.fillOval(px + 5, py + 5, eyeSize, eyeSize);  g2.fillOval(px + 5, py + 15, eyeSize, eyeSize); }
            case UP    -> { g2.fillOval(px + 5, py + 5, eyeSize, eyeSize);  g2.fillOval(px + 15, py + 5, eyeSize, eyeSize); }
            case DOWN  -> { g2.fillOval(px + 5, py + 16, eyeSize, eyeSize); g2.fillOval(px + 15, py + 16, eyeSize, eyeSize); }
        }
    }

    private void drawOverlay(Graphics2D g2, String title, String subtitle, Color titleColor) {
        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(titleColor);
        g2.setFont(new Font("Arial", Font.BOLD, 38));
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(title, (WIDTH - fmTitle.stringWidth(title)) / 2, HEIGHT / 2 - 10);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 18));
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(subtitle, (WIDTH - fmSub.stringWidth(subtitle)) / 2, HEIGHT / 2 + 28);
    }
}