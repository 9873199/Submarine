package com.submarinehunter.ui;

import com.submarinehunter.Main;
import com.submarinehunter.model.Difficulty;
import com.submarinehunter.model.Level;
import com.submarinehunter.model.Position;
import com.submarinehunter.util.DataStorage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LevelEditor {
    private Scene scene;
    private Canvas canvas;
    private GraphicsContext gc;

    private static final int CELL_SIZE = 30;
    private static final int GRID_SIZE = 20;
    private static final int CANVAS_SIZE = CELL_SIZE * GRID_SIZE;

    private enum EditMode {
        PLAYER("玩家起始位置"),
        SUBMARINE("潜艇"),
        SUPPLY("补给舰"),
        OBSTACLE("障碍物"),
        ERASE("橡皮擦");

        private final String displayName;

        EditMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private EditMode currentMode;
    private Position playerStart;
    private List<Position> submarines;
    private List<Position> supplies;
    private List<Position> obstacles;
    private String levelName;
    private String levelDescription;
    private Difficulty difficulty;

    public LevelEditor() {
        this.currentMode = EditMode.SUBMARINE;
        this.submarines = new ArrayList<>();
        this.supplies = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.levelName = "新关卡";
        this.levelDescription = "";
        this.difficulty = Difficulty.MEDIUM;
        createUI();
    }

    private void createUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0d1b2a;");

        HBox topBar = createTopBar();
        root.setTop(topBar);

        VBox centerBox = new VBox(10);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(10));

        canvas = new Canvas(CANVAS_SIZE, CANVAS_SIZE);
        gc = canvas.getGraphicsContext2D();

        canvas.setOnMouseClicked(e -> {
            int gridX = (int) (e.getX() / CELL_SIZE);
            int gridY = (int) (e.getY() / CELL_SIZE);

            if (gridX >= 0 && gridX < GRID_SIZE && gridY >= 0 && gridY < GRID_SIZE) {
                Position pos = new Position(gridX, gridY);
                if (e.getButton() == MouseButton.PRIMARY) {
                    handleClick(pos);
                }
                render();
            }
        });

        centerBox.getChildren().add(canvas);

        Label hintLabel = new Label("左键放置/移除物体 | 选择右侧工具后点击地图");
        hintLabel.setFont(Font.font("Arial", 12));
        hintLabel.setTextFill(Color.LIGHTGRAY);
        centerBox.getChildren().add(hintLabel);

        root.setCenter(centerBox);

        VBox rightPanel = createRightPanel();
        root.setRight(rightPanel);

        scene = new Scene(root, 950, 750);
        render();
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setStyle("-fx-background-color: #1b263b; -fx-border-color: #415a77; -fx-border-width: 0 0 2 0;");

        Label titleLabel = new Label("🛠️ 关卡编辑器");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.LIGHTCYAN);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button saveBtn = createSmallButton("保存关卡", "#27ae60");
        saveBtn.setOnAction(e -> saveLevel());

        Button loadBtn = createSmallButton("加载关卡", "#3498db");
        loadBtn.setOnAction(e -> loadLevelDialog());

        Button clearBtn = createSmallButton("清空", "#e74c3c");
        clearBtn.setOnAction(e -> clearLevel());

        Button menuBtn = createSmallButton("返回菜单", "#f39c12");
        menuBtn.setOnAction(e -> returnToMenu());

        topBar.getChildren().addAll(titleLabel, spacer, saveBtn, loadBtn, clearBtn, menuBtn);
        return topBar;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #1b263b;");

        VBox settingsBox = new VBox(10);
        settingsBox.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10; -fx-padding: 15;");

        Label settingsTitle = new Label("⚙️ 关卡设置");
        settingsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        settingsTitle.setTextFill(Color.LIGHTCYAN);

        Label nameLabel = new Label("关卡名称:");
        nameLabel.setTextFill(Color.LIGHTGRAY);
        TextField nameField = new TextField(levelName);
        nameField.setPrefWidth(200);
        nameField.textProperty().addListener((obs, oldVal, newVal) -> levelName = newVal);

        Label descLabel = new Label("描述:");
        descLabel.setTextFill(Color.LIGHTGRAY);
        TextArea descArea = new TextArea(levelDescription);
        descArea.setPrefHeight(60);
        descArea.setWrapText(true);
        descArea.textProperty().addListener((obs, oldVal, newVal) -> levelDescription = newVal);

        Label diffLabel = new Label("难度:");
        diffLabel.setTextFill(Color.LIGHTGRAY);
        ComboBox<String> diffCombo = new ComboBox<>();
        for (Difficulty diff : Difficulty.values()) {
            diffCombo.getItems().add(diff.getDisplayName());
        }
        diffCombo.setValue(difficulty.getDisplayName());
        diffCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            for (Difficulty diff : Difficulty.values()) {
                if (diff.getDisplayName().equals(newVal)) {
                    difficulty = diff;
                    break;
                }
            }
        });

        settingsBox.getChildren().addAll(
                settingsTitle,
                nameLabel, nameField,
                descLabel, descArea,
                diffLabel, diffCombo
        );

        VBox toolsBox = new VBox(10);
        toolsBox.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10; -fx-padding: 15;");

        Label toolsTitle = new Label("🛠️ 编辑工具");
        toolsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        toolsTitle.setTextFill(Color.LIGHTCYAN);

        ToggleGroup toolsGroup = new ToggleGroup();
        VBox toolsRadioBox = new VBox(8);

        for (EditMode mode : EditMode.values()) {
            RadioButton radio = new RadioButton(mode.getDisplayName());
            radio.setTextFill(Color.WHITE);
            radio.setToggleGroup(toolsGroup);
            radio.setUserData(mode);

            if (mode == currentMode) {
                radio.setSelected(true);
            }

            toolsRadioBox.getChildren().add(radio);
        }

        toolsGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                currentMode = (EditMode) newVal.getUserData();
            }
        });

        toolsBox.getChildren().addAll(toolsTitle, toolsRadioBox);

        VBox statsBox = new VBox(8);
        statsBox.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10; -fx-padding: 15;");

        Label statsTitle = new Label("📊 当前统计");
        statsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statsTitle.setTextFill(Color.LIGHTCYAN);

        Label playerStat = new Label();
        playerStat.setId("playerStat");
        playerStat.setTextFill(Color.LIGHTGREEN);

        Label subStat = new Label();
        subStat.setId("subStat");
        subStat.setTextFill(Color.LIGHTBLUE);

        Label supplyStat = new Label();
        supplyStat.setId("supplyStat");
        supplyStat.setTextFill(Color.LIGHTGREEN);

        Label obstacleStat = new Label();
        obstacleStat.setId("obstacleStat");
        obstacleStat.setTextFill(Color.LIGHTGRAY);

        statsBox.getChildren().addAll(statsTitle, playerStat, subStat, supplyStat, obstacleStat);

        panel.getChildren().addAll(settingsBox, toolsBox, statsBox);
        return panel;
    }

    private Button createSmallButton(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", 12));
        btn.setTextFill(Color.WHITE);
        btn.setStyle(String.format(
                "-fx-background-color: %s; -fx-background-radius: 5; -fx-padding: 8 15;",
                color
        ));
        return btn;
    }

    private void handleClick(Position pos) {
        switch (currentMode) {
            case PLAYER:
                playerStart = pos;
                break;
            case SUBMARINE:
                if (submarines.contains(pos)) {
                    submarines.remove(pos);
                } else if (!isOccupied(pos)) {
                    submarines.add(pos);
                }
                break;
            case SUPPLY:
                if (supplies.contains(pos)) {
                    supplies.remove(pos);
                } else if (!isOccupied(pos)) {
                    supplies.add(pos);
                }
                break;
            case OBSTACLE:
                if (obstacles.contains(pos)) {
                    obstacles.remove(pos);
                } else if (!isOccupied(pos)) {
                    obstacles.add(pos);
                }
                break;
            case ERASE:
                if (playerStart != null && playerStart.equals(pos)) {
                    playerStart = null;
                }
                submarines.remove(pos);
                supplies.remove(pos);
                obstacles.remove(pos);
                break;
        }
        updateStats();
    }

    private boolean isOccupied(Position pos) {
        if (playerStart != null && playerStart.equals(pos)) return true;
        if (submarines.contains(pos)) return true;
        if (supplies.contains(pos)) return true;
        if (obstacles.contains(pos)) return true;
        return false;
    }

    private void updateStats() {
        updateLabel("playerStat", "玩家: " + (playerStart != null ? "已设置 " + playerStart : "未设置"));
        updateLabel("subStat", "潜艇: " + submarines.size() + " 艘");
        updateLabel("supplyStat", "补给舰: " + supplies.size() + " 艘");
        updateLabel("obstacleStat", "障碍物: " + obstacles.size() + " 个");
    }

    private void updateLabel(String id, String text) {
        Label label = (Label) scene.lookup("#" + id);
        if (label != null) {
            label.setText(text);
        }
    }

    private void render() {
        gc.clearRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);

        gc.setFill(Color.rgb(13, 27, 42));
        gc.fillRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);

        gc.setStroke(Color.rgb(65, 90, 119, 0.5));
        gc.setLineWidth(0.5);
        for (int i = 0; i <= GRID_SIZE; i++) {
            gc.strokeLine(i * CELL_SIZE, 0, i * CELL_SIZE, CANVAS_SIZE);
            gc.strokeLine(0, i * CELL_SIZE, CANVAS_SIZE, i * CELL_SIZE);
        }

        for (Position pos : obstacles) {
            drawCell(pos, Color.rgb(100, 100, 100));
        }

        for (Position pos : supplies) {
            drawCell(pos, Color.rgb(46, 204, 113));
        }

        for (Position pos : submarines) {
            drawCell(pos, Color.rgb(52, 73, 94));
        }

        if (playerStart != null) {
            drawCell(playerStart, Color.rgb(241, 196, 15));
        }

        updateStats();
    }

    private void drawCell(Position pos, Color color) {
        double x = pos.getX() * CELL_SIZE;
        double y = pos.getY() * CELL_SIZE;
        gc.setFill(color);
        gc.fillRect(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
    }

    private void saveLevel() {
        if (levelName == null || levelName.trim().isEmpty()) {
            showAlert("错误", "请输入关卡名称", Alert.AlertType.ERROR);
            return;
        }

        if (submarines.isEmpty()) {
            showAlert("错误", "请至少放置一艘潜艇", Alert.AlertType.ERROR);
            return;
        }

        Level level = new Level(levelName.trim(), levelDescription, GRID_SIZE, difficulty);
        level.setPlayerStartPosition(playerStart);
        level.setSubmarinePositions(new ArrayList<>(submarines));
        level.setSupplyShipPositions(new ArrayList<>(supplies));
        level.setObstaclePositions(new ArrayList<>(obstacles));

        DataStorage.saveCustomLevel(level);
        showAlert("成功", "关卡已保存: " + levelName, Alert.AlertType.INFORMATION);
    }

    private void loadLevelDialog() {
        List<Level> customLevels = DataStorage.loadCustomLevels();

        if (customLevels.isEmpty()) {
            showAlert("提示", "没有找到自定义关卡", Alert.AlertType.INFORMATION);
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>();
        dialog.setTitle("加载关卡");
        dialog.setHeaderText("选择要加载的关卡");
        dialog.setContentText("关卡:");

        for (Level level : customLevels) {
            dialog.getItems().add(level.getName());
        }
        if (!customLevels.isEmpty()) {
            dialog.setSelectedItem(customLevels.get(0).getName());
        }

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            for (Level level : customLevels) {
                if (level.getName().equals(name)) {
                    loadLevel(level);
                    break;
                }
            }
        });
    }

    private void loadLevel(Level level) {
        this.levelName = level.getName();
        this.levelDescription = level.getDescription();
        this.difficulty = level.getDifficulty();
        this.playerStart = level.getPlayerStartPosition();
        this.submarines = new ArrayList<>(level.getSubmarinePositions());
        this.supplies = new ArrayList<>(level.getSupplyShipPositions());
        this.obstacles = new ArrayList<>(level.getObstaclePositions());

        if (scene != null) {
            TextField nameField = (TextField) scene.lookup(".text-field");
            if (nameField != null) {
                nameField.setText(levelName);
            }
            TextArea descArea = (TextArea) scene.lookup(".text-area");
            if (descArea != null) {
                descArea.setText(levelDescription);
            }
        }

        render();
    }

    private void clearLevel() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("确认清空");
        confirm.setHeaderText("确定要清空当前关卡吗？");
        confirm.setContentText("此操作不可撤销。");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            playerStart = null;
            submarines.clear();
            supplies.clear();
            obstacles.clear();
            render();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void returnToMenu() {
        MainMenu mainMenu = new MainMenu();
        Main.switchScene(mainMenu.getScene());
    }

    public Scene getScene() {
        return scene;
    }
}
