package com.submarinehunter.model;

public class SupplyShip {
    private Position position;
    private int fuelSupply;
    private int sonarSupply;
    private int depthChargeSupply;
    private boolean isUsed;

    public SupplyShip(Position position, int fuelSupply, int sonarSupply, int depthChargeSupply) {
        this.position = position;
        this.fuelSupply = fuelSupply;
        this.sonarSupply = sonarSupply;
        this.depthChargeSupply = depthChargeSupply;
        this.isUsed = false;
    }

    public SupplyShip(int x, int y, int fuelSupply, int sonarSupply, int depthChargeSupply) {
        this(new Position(x, y), fuelSupply, sonarSupply, depthChargeSupply);
    }

    public void applyTo(Destroyer destroyer) {
        if (isUsed) return;
        destroyer.replenishFuel(fuelSupply);
        destroyer.replenishSonar(sonarSupply);
        destroyer.replenishDepthCharges(depthChargeSupply);
        isUsed = true;
    }

    public boolean isInRange(Position destroyerPos) {
        return position.equals(destroyerPos) || position.chebyshevDistance(destroyerPos) <= 1;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getFuelSupply() {
        return fuelSupply;
    }

    public int getSonarSupply() {
        return sonarSupply;
    }

    public int getDepthChargeSupply() {
        return depthChargeSupply;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }
}
