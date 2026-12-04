package com.gamehub.games.snake;

import java.awt.Point;
import java.util.LinkedList;
import java.util.Random;

public class SnakeModel {
    public static final int GRID_WIDTH = 24;
    public static final int GRID_HEIGHT = 20;

    private final LinkedList<Point> snake = new LinkedList<>();
    private final Random random = new Random();

    private Point food;
    private Direction currentDir;
    private Direction nextDir;
    private int score;
    private boolean gameOver;
    private boolean paused;

    public SnakeModel() {
        reset();
    }

    public void reset() {
        snake.clear();
        int startX = GRID_WIDTH / 2;
        int startY = GRID_HEIGHT / 2;
        snake.add(new Point(startX, startY));
        snake.add(new Point(startX - 1, startY));
        snake.add(new Point(startX - 2, startY));

        currentDir = Direction.RIGHT;
        nextDir = Direction.RIGHT;
        score = 0;
        gameOver = false;
        paused = false;
        spawnFood();
    }

    public void setNextDirection(Direction dir) {
        if (paused || gameOver) return;
        if (dir == Direction.UP && currentDir != Direction.DOWN) nextDir = dir;
        else if (dir == Direction.DOWN && currentDir != Direction.UP) nextDir = dir;
        else if (dir == Direction.LEFT && currentDir != Direction.RIGHT) nextDir = dir;
        else if (dir == Direction.RIGHT && currentDir != Direction.LEFT) nextDir = dir;
    }

    public boolean step() {
        if (gameOver || paused) return false;

        currentDir = nextDir;
        Point head = snake.getFirst();
        Point newHead = switch (currentDir) {
            case UP -> new Point(head.x, head.y - 1);
            case DOWN -> new Point(head.x, head.y + 1);
            case LEFT -> new Point(head.x - 1, head.y);
            case RIGHT -> new Point(head.x + 1, head.y);
        };

        boolean hitWall = newHead.x < 0 || newHead.x >= GRID_WIDTH
                       || newHead.y < 0 || newHead.y >= GRID_HEIGHT;
        boolean hitSelf = snake.contains(newHead);

        if (hitWall || hitSelf) {
            gameOver = true;
            return false;
        }

        snake.addFirst(newHead);
        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
            return true;
        } else {
            snake.removeLast();
            return false;
        }
    }

    private void spawnFood() {
        while (true) {
            Point p = new Point(random.nextInt(GRID_WIDTH), random.nextInt(GRID_HEIGHT));
            if (!snake.contains(p)) {
                food = p;
                break;
            }
        }
    }

    public LinkedList<Point> getSnake() { return snake; }
    public Point getFood() { return food; }
    public Direction getCurrentDir() { return currentDir; }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return paused; }
    public void togglePause() { if (!gameOver) paused = !paused; }
}