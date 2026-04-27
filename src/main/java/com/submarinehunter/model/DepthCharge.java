package com.submarinehunter.model;

public class DepthCharge {
    private Position targetPosition;
    private double explosionRadius;
    private boolean hasExploded;
    private int explosionFrame;
    private static final int MAX_EXPLOSION_FRAMES = 30;

    public DepthCharge(Position targetPosition, double explosionRadius) {
        this.targetPosition = targetPosition;
        this.explosionRadius = explosionRadius;
        this.hasExploded = false;
        this.explosionFrame = 0;
    }

    public DepthCharge(int x, int y, double explosionRadius) {
        this(new Position(x, y), explosionRadius);
    }

    public void explode() {
        this.hasExploded = true;
        this.explosionFrame = 1;
    }

    public void updateExplosion() {
        if (hasExploded && explosionFrame > 0) {
            explosionFrame++;
            if (explosionFrame > MAX_EXPLOSION_FRAMES) {
                explosionFrame = -1;
            }
        }
    }

    public boolean isInExplosionRange(Position position) {
        return targetPosition.euclideanDistance(position) <= explosionRadius;
    }

    public boolean isExplosionActive() {
        return explosionFrame > 0;
    }

    public boolean isExplosionFinished() {
        return explosionFrame < 0;
    }

    public Position getTargetPosition() {
        return targetPosition;
    }

    public double getExplosionRadius() {
        return explosionRadius;
    }

    public boolean hasExploded() {
        return hasExploded;
    }

    public int getExplosionFrame() {
        return explosionFrame;
    }

    public static int getMaxExplosionFrames() {
        return MAX_EXPLOSION_FRAMES;
    }
}
