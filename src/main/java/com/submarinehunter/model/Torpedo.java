package com.submarinehunter.model;

public class Torpedo {
    private Position position;
    private int dx;
    private int dy;
    private boolean isActive;
    private int gridSize;

    public Torpedo(Position startPosition, Position targetPosition, int gridSize) {
        this.position = new Position(startPosition.getX(), startPosition.getY());
        this.gridSize = gridSize;
        this.isActive = true;

        int dxTarget = Integer.compare(targetPosition.getX(), startPosition.getX());
        int dyTarget = Integer.compare(targetPosition.getY(), startPosition.getY());

        if (Math.abs(dxTarget) >= Math.abs(dyTarget)) {
            this.dx = dxTarget;
            this.dy = 0;
        } else {
            this.dx = 0;
            this.dy = dyTarget;
        }
    }

    public Torpedo(int startX, int startY, int targetX, int targetY, int gridSize) {
        this(new Position(startX, startY), new Position(targetX, targetY), gridSize);
    }

    public void move() {
        if (!isActive) return;

        int newX = position.getX() + dx;
        int newY = position.getY() + dy;

        if (newX < 0 || newX >= gridSize || newY < 0 || newY >= gridSize) {
            isActive = false;
            return;
        }

        position.setX(newX);
        position.setY(newY);
    }

    public boolean checkCollision(Position target) {
        return position.equals(target);
    }

    public Position getPosition() {
        return position;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
