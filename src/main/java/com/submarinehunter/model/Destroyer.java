package com.submarinehunter.model;

public class Destroyer {
    private Position position;
    private int fuel;
    private int maxFuel;
    private int sonarCount;
    private int depthChargeCount;
    private boolean isDestroyed;

    public Destroyer(Position position, int maxFuel, int initialSonarCount, int initialDepthChargeCount) {
        this.position = position;
        this.maxFuel = maxFuel;
        this.fuel = maxFuel;
        this.sonarCount = initialSonarCount;
        this.depthChargeCount = initialDepthChargeCount;
        this.isDestroyed = false;
    }

    public Destroyer(int x, int y, int maxFuel, int initialSonarCount, int initialDepthChargeCount) {
        this(new Position(x, y), maxFuel, initialSonarCount, initialDepthChargeCount);
    }

    public boolean move(int dx, int dy, int gridSize) {
        if (fuel <= 0) {
            return false;
        }

        int newX = position.getX() + dx;
        int newY = position.getY() + dy;

        if (newX >= 0 && newX < gridSize && newY >= 0 && newY < gridSize) {
            position.setX(newX);
            position.setY(newY);
            fuel--;
            return true;
        }
        return false;
    }

    public boolean useSonar() {
        if (sonarCount > 0) {
            sonarCount--;
            return true;
        }
        return false;
    }

    public boolean useDepthCharge() {
        if (depthChargeCount > 0) {
            depthChargeCount--;
            return true;
        }
        return false;
    }

    public void replenishFuel(int amount) {
        fuel = Math.min(fuel + amount, maxFuel);
    }

    public void replenishSonar(int amount) {
        sonarCount += amount;
    }

    public void replenishDepthCharges(int amount) {
        depthChargeCount += amount;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getFuel() {
        return fuel;
    }

    public void setFuel(int fuel) {
        this.fuel = fuel;
    }

    public int getMaxFuel() {
        return maxFuel;
    }

    public int getSonarCount() {
        return sonarCount;
    }

    public void setSonarCount(int sonarCount) {
        this.sonarCount = sonarCount;
    }

    public int getDepthChargeCount() {
        return depthChargeCount;
    }

    public void setDepthChargeCount(int depthChargeCount) {
        this.depthChargeCount = depthChargeCount;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean destroyed) {
        isDestroyed = destroyed;
    }
}
