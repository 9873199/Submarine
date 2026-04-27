package com.submarinehunter.model;

import java.util.Random;

public class Submarine {
    private Position position;
    private boolean isDestroyed;
    private boolean isDiving;
    private boolean isRevealed;
    private boolean isInjured;
    private long revealEndTime;
    private int id;
    private static int nextId = 1;
    private static final Random random = new Random();

    public static final long REVEAL_DURATION_NS = 500_000_000L;

    public Submarine(Position position) {
        this.position = position;
        this.isDestroyed = false;
        this.isDiving = false;
        this.isRevealed = false;
        this.isInjured = false;
        this.revealEndTime = 0;
        this.id = nextId++;
    }

    public Submarine(int x, int y) {
        this(new Position(x, y));
    }

    public void moveTowards(Position target, int gridSize) {
        int dx = Integer.compare(target.getX(), position.getX());
        int dy = Integer.compare(target.getY(), position.getY());

        if (random.nextBoolean() && dx != 0) {
            int newX = position.getX() + dx;
            if (newX >= 0 && newX < gridSize) {
                position.setX(newX);
            }
        } else if (dy != 0) {
            int newY = position.getY() + dy;
            if (newY >= 0 && newY < gridSize) {
                position.setY(newY);
            }
        } else if (dx != 0) {
            int newX = position.getX() + dx;
            if (newX >= 0 && newX < gridSize) {
                position.setX(newX);
            }
        }
    }

    public void moveRandom(int gridSize) {
        int[] directions = {-1, 0, 1};
        int dx = directions[random.nextInt(3)];
        int dy = directions[random.nextInt(3)];

        int newX = position.getX() + dx;
        int newY = position.getY() + dy;

        if (newX >= 0 && newX < gridSize) {
            position.setX(newX);
        }
        if (newY >= 0 && newY < gridSize) {
            position.setY(newY);
        }
    }

    public boolean canFireTorpedo(double chance) {
        return random.nextDouble() < chance;
    }

    public void toggleDive() {
        this.isDiving = !this.isDiving;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean destroyed) {
        isDestroyed = destroyed;
    }

    public boolean isDiving() {
        return isDiving;
    }

    public void setDiving(boolean diving) {
        isDiving = diving;
    }

    public boolean isRevealed() {
        return isRevealed;
    }

    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }

    public boolean isInjured() {
        return isInjured;
    }

    public void setInjured(boolean injured) {
        isInjured = injured;
    }

    public void revealTemporarily(long currentTime) {
        this.revealEndTime = currentTime + REVEAL_DURATION_NS;
    }

    public boolean isTemporarilyRevealed(long currentTime) {
        return currentTime < revealEndTime;
    }

    public boolean isVisible(long currentTime) {
        if (isDestroyed) return false;
        return isRevealed || isTemporarilyRevealed(currentTime);
    }

    public int getId() {
        return id;
    }

    public static void resetIdCounter() {
        nextId = 1;
    }
}
