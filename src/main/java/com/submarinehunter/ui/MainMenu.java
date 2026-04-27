package com.submarinehunter.ui;

import com.submarinehunter.Main;
import com.submarinehunter.model.Difficulty;
import com.submarinehunter.model.Level;
import com.submarinehunter.util.DataStorage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class MainMenu {
    private Scene scene;
    private Difficulty selectedDifficulty;
    private Level selectedLevel;

    public MainMenu() {
        this.selectedDifficulty = Difficulty.MEDIUM;
        this.selectedLevel = null;
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1a3a5c, #0d1b2a);");

        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));

        Label titleLabel = new Label("潜水艇猎手");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titleLabel.setTextFill(Color.LIGHTCYAN);

        Label subtitleLabel = new Label("Submarine Hunter");
        subtitleLabel.setFont(Font.font("Arial", 20));
        subtitleLabel.setTextFill(Color.LIGHTBLUE);

        VBox difficultyBox = createDifficultySelector();
        VBox levelBox = createLevelSelector();

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button startBtn = createStyledButton("开始游戏", "#27ae60");
        startBtn.setOnAction(e -> startGame());

        Button editorBtn = createStyledButton("关卡编辑器", "#3498db");
        editorBtn.setOnAction(e -> openLevelEditor());

        Button highScoreBtn = createStyledButton("最高分", "#9b59b6");
        highScoreBtn.setOnAction(e -> showHighScores());

        buttonBox.getChildren().addAll(startBtn, editorBtn, highScoreBtn);

        Label instructions = new Label("操作说明: WASD移动 | 左键使用声呐 | 右键投掷深水炸弹");
        instructions.setFont(Font.font("Arial", 14));
        instructions.setTextFill(Color.LIGHTGRAY);

        centerBox.getChildren().addAll(
                titleLabel, subtitleLabel,
                difficultyBox, levelBox,
                buttonBox, instructions
        );

        root.setCenter(centerBox);

        scene = new Scene(root, 900, 700);
    }

    private VBox createDifficultySelector() {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(400);
        box.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10; -fx-padding: 15;");

        Label label = new Label("选择难度:");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);

        ToggleGroup difficultyGroup = new ToggleGroup();

        HBox radioBox = new HBox(20);
        radioBox.setAlignment(Pos.CENTER);

        for (Difficulty diff : Difficulty.values()) {
            RadioButton radio = new RadioButton(diff.getDisplayName());
            radio.setFont(Font.font("Arial", 14));
            radio.setTextFill(Color.WHITE);
            radio.setToggleGroup(difficultyGroup);
            radio.setUserData(diff);

            if (diff == selectedDifficulty) {
                radio.setSelected(true);
            }

            radioBox.getChildren().add(radio);
        }

        difficultyGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedDifficulty = (Difficulty) newVal.getUserData();
            }
        });

        box.getChildren().addAll(label, radioBox);
        return box;
    }

    private VBox createLevelSelector() {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(500);
        box.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10; -fx-padding: 15;");

        Label label = new Label("选择关卡 (可选):");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);

        ComboBox<String> levelCombo = new ComboBox<>();
        levelCombo.setPrefWidth(300);
        levelCombo.setPromptText("随机生成");

        List<Level> presetLevels = Level.createPresetLevels();
        List<Level> customLevels = DataStorage.loadCustomLevels();

        levelCombo.getItems().add("随机生成");
        for (Level level : presetLevels) {
            levelCombo.getItems().add("[预设] " + level.getName());
        }
        for (Level level : customLevels) {
            levelCombo.getItems().add("[自定义] " + level.getName());
        }

        levelCombo.getSelectionModel().selectFirst();

        levelCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.equals("随机生成")) {
                selectedLevel = null;
            } else if (newVal.startsWith("[预设] ")) {
                String name = newVal.substring(5);
                for (Level level : presetLevels) {
                    if (level.getName().equals(name)) {
                        selectedLevel = level;
                        break;
                    }
                }
            } else if (newVal.startsWith("[自定义] ")) {
                String name = newVal.substring(6);
                for (Level level : customLevels) {
                    if (level.getName().equals(name)) {
                        selectedLevel = level;
                        break;
                    }
                }
            }
        });

        box.getChildren().addAll(label, levelCombo);
        return box;
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        btn.setTextFill(Color.WHITE);
        btn.setStyle(String.format(
                "-fx-background-color: %s; -fx-background-radius: 8; -fx-padding: 15 30;",
                color
        ));
        btn.setOnMouseEntered(e -> {
            btn.setStyle(String.format(
                    "-fx-background-color: %s; -fx-background-radius: 8; -fx-padding: 15 30; -fx-scale-x: 1.05; -fx-scale-y: 1.05;",
                    color
            ));
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(String.format(
                    "-fx-background-color: %s; -fx-background-radius: 8; -fx-padding: 15 30;",
                    color
            ));
        });
        return btn;
    }

    private void startGame() {
        GameUI gameUI = new GameUI(selectedDifficulty, selectedLevel);
        Main.switchScene(gameUI.getScene());
    }

    private void openLevelEditor() {
        LevelEditor editor = new LevelEditor();
        Main.switchScene(editor.getScene());
    }

    private void showHighScores() {
        List<DataStorage.HighScore> scores = DataStorage.loadHighScores();

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("最高分记录");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #1a3a5c;");

        Label title = new Label("🏆 最高分排名 🏆");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.GOLD);

        if (scores.isEmpty()) {
            Label emptyLabel = new Label("暂无记录，快去创造新纪录吧！");
            emptyLabel.setFont(Font.font("Arial", 16));
            emptyLabel.setTextFill(Color.LIGHTGRAY);
            content.getChildren().addAll(title, emptyLabel);
        } else {
            for (int i = 0; i < scores.size(); i++) {
                DataStorage.HighScore score = scores.get(i);
                HBox scoreRow = new HBox(20);
                scoreRow.setAlignment(Pos.CENTER_LEFT);

                String rankStr;
                if (i == 0) rankStr = "🥇";
                else if (i == 1) rankStr = "🥈";
                else if (i == 2) rankStr = "🥉";
                else rankStr = (i + 1) + ".";

                Label rankLabel = new Label(rankStr);
                rankLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                rankLabel.setTextFill(i < 3 ? Color.GOLD : Color.WHITE);
                rankLabel.setPrefWidth(50);

                Label nameLabel = new Label(score.getPlayerName());
                nameLabel.setFont(Font.font("Arial", 16));
                nameLabel.setTextFill(Color.WHITE);
                nameLabel.setPrefWidth(150);

                Label scoreLabel = new Label(score.getScore() + " 分");
                scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                scoreLabel.setTextFill(Color.LIGHTGREEN);
                scoreLabel.setPrefWidth(100);

                Label diffLabel = new Label("[" + score.getDifficulty() + "]");
                diffLabel.setFont(Font.font("Arial", 14));
                diffLabel.setTextFill(Color.LIGHTGRAY);

                scoreRow.getChildren().addAll(rankLabel, nameLabel, scoreLabel, diffLabel);
                content.getChildren().add(scoreRow);
            }
        }

        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    public Scene getScene() {
        return scene;
    }
}
