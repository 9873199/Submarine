package com.submarinehunter.model;

public enum Difficulty {
    EASY("简单", 3, 20, 15, 100, 0.3, 3.0),
    MEDIUM("中等", 5, 15, 10, 80, 0.5, 2.0),
    HARD("困难", 8, 10, 8, 60, 0.7, 1.5);

    private final String displayName;
    private final int initialSubmarineCount;
    private final int initialSonarCount;
    private final int initialDepthChargeCount;
    private final int initialFuel;
    private final double torpedoChance;
    private final double supplyShipChance;

    Difficulty(String displayName, int initialSubmarineCount, int initialSonarCount,
               int initialDepthChargeCount, int initialFuel, double torpedoChance,
               double supplyShipChance) {
        this.displayName = displayName;
        this.initialSubmarineCount = initialSubmarineCount;
        this.initialSonarCount = initialSonarCount;
        this.initialDepthChargeCount = initialDepthChargeCount;
        this.initialFuel = initialFuel;
        this.torpedoChance = torpedoChance;
        this.supplyShipChance = supplyShipChance;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getInitialSubmarineCount() {
        return initialSubmarineCount;
    }

    public int getInitialSonarCount() {
        return initialSonarCount;
    }

    public int getInitialDepthChargeCount() {
        return initialDepthChargeCount;
    }

    public int getInitialFuel() {
        return initialFuel;
    }

    public double getTorpedoChance() {
        return torpedoChance;
    }

    public double getSupplyShipChance() {
        return supplyShipChance;
    }
}
