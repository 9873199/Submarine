package com.submarinehunter.util;

import com.submarinehunter.model.Difficulty;
import com.submarinehunter.model.Level;
import com.submarinehunter.model.Position;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DataStorage {
    private static final String DATA_DIR = "data";
    private static final String HIGH_SCORE_FILE = "highscores.json";
    private static final String CUSTOM_LEVELS_FILE = "custom_levels.json";

    public static class HighScore implements Comparable<HighScore> {
        private String playerName;
        private int score;
        private String difficulty;
        private long timestamp;

        public HighScore(String playerName, int score, Difficulty difficulty) {
            this.playerName = playerName;
            this.score = score;
            this.difficulty = difficulty.getDisplayName();
            this.timestamp = System.currentTimeMillis();
        }

        public HighScore(JSONObject json) {
            this.playerName = json.optString("playerName", "Unknown");
            this.score = json.optInt("score", 0);
            this.difficulty = json.optString("difficulty", "中等");
            this.timestamp = json.optLong("timestamp", System.currentTimeMillis());
        }

        public JSONObject toJSON() {
            JSONObject json = new JSONObject();
            json.put("playerName", playerName);
            json.put("score", score);
            json.put("difficulty", difficulty);
            json.put("timestamp", timestamp);
            return json;
        }

        @Override
        public int compareTo(HighScore other) {
            return Integer.compare(other.score, this.score);
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getScore() {
            return score;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }

    private static void ensureDataDir() throws IOException {
        Path dataDir = Paths.get(DATA_DIR);
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }
    }

    public static List<HighScore> loadHighScores() {
        List<HighScore> scores = new ArrayList<>();
        try {
            ensureDataDir();
            Path filePath = Paths.get(DATA_DIR, HIGH_SCORE_FILE);
            if (!Files.exists(filePath)) {
                return scores;
            }

            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(content);
            JSONArray scoresArray = json.optJSONArray("highScores");

            if (scoresArray != null) {
                for (int i = 0; i < scoresArray.length(); i++) {
                    scores.add(new HighScore(scoresArray.getJSONObject(i)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        scores.sort(null);
        return scores;
    }

    public static void saveHighScore(HighScore score) {
        try {
            ensureDataDir();
            List<HighScore> scores = loadHighScores();
            scores.add(score);
            scores.sort(null);

            if (scores.size() > 10) {
                scores = scores.subList(0, 10);
            }

            JSONObject json = new JSONObject();
            JSONArray scoresArray = new JSONArray();
            for (HighScore s : scores) {
                scoresArray.put(s.toJSON());
            }
            json.put("highScores", scoresArray);

            Path filePath = Paths.get(DATA_DIR, HIGH_SCORE_FILE);
            Files.writeString(filePath, json.toString(4), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Level> loadCustomLevels() {
        List<Level> levels = new ArrayList<>();
        try {
            ensureDataDir();
            Path filePath = Paths.get(DATA_DIR, CUSTOM_LEVELS_FILE);
            if (!Files.exists(filePath)) {
                return levels;
            }

            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(content);
            JSONArray levelsArray = json.optJSONArray("levels");

            if (levelsArray != null) {
                for (int i = 0; i < levelsArray.length(); i++) {
                    levels.add(levelFromJSON(levelsArray.getJSONObject(i)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return levels;
    }

    public static void saveCustomLevel(Level level) {
        try {
            ensureDataDir();
            List<Level> levels = loadCustomLevels();

            levels.removeIf(l -> l.getName().equals(level.getName()));
            levels.add(level);

            JSONObject json = new JSONObject();
            JSONArray levelsArray = new JSONArray();
            for (Level l : levels) {
                levelsArray.put(levelToJSON(l));
            }
            json.put("levels", levelsArray);

            Path filePath = Paths.get(DATA_DIR, CUSTOM_LEVELS_FILE);
            Files.writeString(filePath, json.toString(4), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteCustomLevel(String levelName) {
        try {
            List<Level> levels = loadCustomLevels();
            levels.removeIf(l -> l.getName().equals(levelName));

            ensureDataDir();
            JSONObject json = new JSONObject();
            JSONArray levelsArray = new JSONArray();
            for (Level l : levels) {
                levelsArray.put(levelToJSON(l));
            }
            json.put("levels", levelsArray);

            Path filePath = Paths.get(DATA_DIR, CUSTOM_LEVELS_FILE);
            Files.writeString(filePath, json.toString(4), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static JSONObject levelToJSON(Level level) {
        JSONObject json = new JSONObject();
        json.put("name", level.getName());
        json.put("description", level.getDescription());
        json.put("gridSize", level.getGridSize());
        json.put("difficulty", level.getDifficulty().name());

        JSONArray subsArray = new JSONArray();
        for (Position pos : level.getSubmarinePositions()) {
            subsArray.put(positionToJSON(pos));
        }
        json.put("submarinePositions", subsArray);

        JSONArray suppliesArray = new JSONArray();
        for (Position pos : level.getSupplyShipPositions()) {
            suppliesArray.put(positionToJSON(pos));
        }
        json.put("supplyShipPositions", suppliesArray);

        JSONArray obstaclesArray = new JSONArray();
        for (Position pos : level.getObstaclePositions()) {
            obstaclesArray.put(positionToJSON(pos));
        }
        json.put("obstaclePositions", obstaclesArray);

        if (level.getPlayerStartPosition() != null) {
            json.put("playerStartPosition", positionToJSON(level.getPlayerStartPosition()));
        }

        return json;
    }

    private static Level levelFromJSON(JSONObject json) {
        String name = json.optString("name", "未命名关卡");
        String description = json.optString("description", "");
        int gridSize = json.optInt("gridSize", 20);
        String difficultyStr = json.optString("difficulty", "MEDIUM");
        Difficulty difficulty = Difficulty.valueOf(difficultyStr);

        Level level = new Level(name, description, gridSize, difficulty);

        JSONArray subsArray = json.optJSONArray("submarinePositions");
        if (subsArray != null) {
            for (int i = 0; i < subsArray.length(); i++) {
                level.addSubmarinePosition(positionFromJSON(subsArray.getJSONObject(i)));
            }
        }

        JSONArray suppliesArray = json.optJSONArray("supplyShipPositions");
        if (suppliesArray != null) {
            for (int i = 0; i < suppliesArray.length(); i++) {
                level.addSupplyShipPosition(positionFromJSON(suppliesArray.getJSONObject(i)));
            }
        }

        JSONArray obstaclesArray = json.optJSONArray("obstaclePositions");
        if (obstaclesArray != null) {
            for (int i = 0; i < obstaclesArray.length(); i++) {
                level.addObstaclePosition(positionFromJSON(obstaclesArray.getJSONObject(i)));
            }
        }

        JSONObject playerPos = json.optJSONObject("playerStartPosition");
        if (playerPos != null) {
            level.setPlayerStartPosition(positionFromJSON(playerPos));
        }

        return level;
    }

    private static JSONObject positionToJSON(Position pos) {
        JSONObject json = new JSONObject();
        json.put("x", pos.getX());
        json.put("y", pos.getY());
        return json;
    }

    private static Position positionFromJSON(JSONObject json) {
        return new Position(
                json.optInt("x", 10),
                json.optInt("y", 10)
        );
    }
}
