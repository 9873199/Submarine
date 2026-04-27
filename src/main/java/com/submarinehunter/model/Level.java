package com.submarinehunter.model;

import java.util.ArrayList;
import java.util.List;

public class Level {
    private String name;
    private String description;
    private int gridSize;
    private List<Position> submarinePositions;
    private List<Position> supplyShipPositions;
    private List<Position> obstaclePositions;
    private Position playerStartPosition;
    private Difficulty difficulty;

    public Level(String name, String description, int gridSize) {
        this.name = name;
        this.description = description;
        this.gridSize = gridSize;
        this.submarinePositions = new ArrayList<>();
        this.supplyShipPositions = new ArrayList<>();
        this.obstaclePositions = new ArrayList<>();
        this.difficulty = Difficulty.MEDIUM;
    }

    public Level(String name, String description, int gridSize, Difficulty difficulty) {
        this(name, description, gridSize);
        this.difficulty = difficulty;
    }

    public static List<Level> createPresetLevels() {
        List<Level> presets = new ArrayList<>();

        Level level1 = new Level("新手海域", "适合新手练习的简单海域，潜艇较少", 20, Difficulty.EASY);
        level1.setPlayerStartPosition(new Position(10, 10));
        level1.addSubmarinePosition(new Position(5, 5));
        level1.addSubmarinePosition(new Position(15, 15));
        level1.addSubmarinePosition(new Position(5, 15));
        level1.addSupplyShipPosition(new Position(3, 10));
        level1.addSupplyShipPosition(new Position(17, 10));
        presets.add(level1);

        Level level2 = new Level("危险水域", "中等难度，潜艇数量增加", 20, Difficulty.MEDIUM);
        level2.setPlayerStartPosition(new Position(10, 10));
        level2.addSubmarinePosition(new Position(3, 3));
        level2.addSubmarinePosition(new Position(17, 3));
        level2.addSubmarinePosition(new Position(3, 17));
        level2.addSubmarinePosition(new Position(17, 17));
        level2.addSubmarinePosition(new Position(10, 3));
        level2.addSupplyShipPosition(new Position(10, 0));
        level2.addObstaclePosition(new Position(8, 8));
        level2.addObstaclePosition(new Position(12, 8));
        level2.addObstaclePosition(new Position(8, 12));
        level2.addObstaclePosition(new Position(12, 12));
        presets.add(level2);

        Level level3 = new Level("死亡海域", "困难模式，潜艇众多，需要高超战术", 20, Difficulty.HARD);
        level3.setPlayerStartPosition(new Position(10, 10));
        for (int i = 0; i < 3; i++) {
            level3.addSubmarinePosition(new Position(2 + i * 2, 2));
            level3.addSubmarinePosition(new Position(2 + i * 2, 17));
        }
        level3.addSubmarinePosition(new Position(0, 10));
        level3.addSubmarinePosition(new Position(19, 10));
        level3.addSupplyShipPosition(new Position(10, 19));
        for (int i = 5; i <= 14; i++) {
            if (i != 10) {
                level3.addObstaclePosition(new Position(i, 5));
                level3.addObstaclePosition(new Position(i, 14));
            }
        }
        presets.add(level3);

        return presets;
    }

    public void addSubmarinePosition(Position pos) {
        submarinePositions.add(pos);
    }

    public void addSupplyShipPosition(Position pos) {
        supplyShipPositions.add(pos);
    }

    public void addObstaclePosition(Position pos) {
        obstaclePositions.add(pos);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getGridSize() {
        return gridSize;
    }

    public void setGridSize(int gridSize) {
        this.gridSize = gridSize;
    }

    public List<Position> getSubmarinePositions() {
        return submarinePositions;
    }

    public void setSubmarinePositions(List<Position> submarinePositions) {
        this.submarinePositions = submarinePositions;
    }

    public List<Position> getSupplyShipPositions() {
        return supplyShipPositions;
    }

    public void setSupplyShipPositions(List<Position> supplyShipPositions) {
        this.supplyShipPositions = supplyShipPositions;
    }

    public List<Position> getObstaclePositions() {
        return obstaclePositions;
    }

    public void setObstaclePositions(List<Position> obstaclePositions) {
        this.obstaclePositions = obstaclePositions;
    }

    public Position getPlayerStartPosition() {
        return playerStartPosition;
    }

    public void setPlayerStartPosition(Position playerStartPosition) {
        this.playerStartPosition = playerStartPosition;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
}
