package com.submarinehunter.ui;

import com.submarinehunter.Main;
import com.submarinehunter.engine.GameEngine;
import com.submarinehunter.engine.GameLoop;
import com.submarinehunter.model.*;
import com.submarinehunter.util.DataStorage;
import javafx.application.Platform;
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
import javafx.scene.text.Text;

import java.util.Optional;

public class GameUI {
    private Scene scene;
    private GameEngine gameEngine;
    private GameLoop gameLoop;
    private Canvas canvas;
    private GraphicsContext gc;
    private TextArea messageArea;

    private static final int CELL_SIZE = 30;
    private static final int GRID_SIZE = GameEngine.GRID_SIZE;
    private static final int CANVAS_SIZE = CELL_SIZE * GRID_SIZE;

    private Difficulty difficulty;
    private Level level;

    public GameUI(Difficulty difficulty, Level level) {
        this.difficulty = difficulty;
        this.level = level;
        this.gameEngine = new GameEngine();
        this.gameLoop = new GameLoop(gameEngine);
        createUI();
        startGame();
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
            if (gameEngine.getState() != GameState.PLAYING) return;

            int gridX = (int) (e.getX() / CELL_SIZE);
            int gridY = (int) (e.getY() / CELL_SIZE);

            if (gridX >= 0 && gridX < GRID_SIZE && gridY >= 0 && gridY < GRID_SIZE) {
                Position pos = new Position(gridX, gridY);
                if (e.getButton() == MouseButton.PRIMARY) {
                    gameEngine.useSonar(pos);
                } else if (e.getButton() == MouseButton.SECONDARY) {
                    gameEngine.dropDepthCharge(pos);
                }
                render();
            }
        });

        centerBox.getChildren().add(canvas);

        Label hintLabel = new Label("左键: 声呐探测 | 右键: 投掷深水炸弹 | WASD: 移动");
        hintLabel.setFont(Font.font("Arial", 12));
        hintLabel.setTextFill(Color.LIGHTGRAY);
        centerBox.getChildren().add(hintLabel);

        root.setCenter(centerBox);

        VBox rightPanel = createRightPanel();
        root.setRight(rightPanel);

        scene = new Scene(root, 950, 750);

        scene.setOnKeyPressed(e -> {
            if (gameEngine.getState() != GameState.PLAYING) return;

            int dx = 0, dy = 0;
            switch (e.getCode()) {
                case W, UP -> dy = -1;
                case S, DOWN -> dy = 1;
                case A, LEFT -> dx = -1;
                case D, RIGHT -> dx = 1;
                case ESCAPE -> pauseGame();
            }
            if (dx != 0 || dy != 0) {
                gameEngine.moveDestroyer(dx, dy);
                render();
            }
        });

        gameLoop.setOnUpdate(this::render);

        gameEngine.setOnMessage(msg -> addMessage(msg));
        gameEngine.setOnStateChange(engine -> {
            if (engine.getState() == GameState.VICTORY || engine.getState() == GameState.DEFEAT) {
                gameLoop.stop();
                Platform.runLater(this::showGameOver);
            }
        });
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setStyle("-fx-background-color: #1b263b; -fx-border-color: #415a77; -fx-border-width: 0 0 2 0;");

        Label titleLabel = new Label("🎮 潜水艇猎手");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.LIGHTCYAN);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button pauseBtn = createSmallButton("暂停", "#f39c12");
        pauseBtn.setOnAction(e -> pauseGame());

        Button menuBtn = createSmallButton("返回菜单", "#e74c3c");
        menuBtn.setOnAction(e -> returnToMenu());

        topBar.getChildren().addAll(titleLabel, spacer, pauseBtn, menuBtn);
        return topBar;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #1b263b;");

        VBox statusBox = createStatusBox();

        Label logLabel = new Label("📋 战斗日志");
        logLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        logLabel.setTextFill(Color.LIGHTCYAN);

        messageArea = new TextArea();
        messageArea.setPrefHeight(300);
        messageArea.setEditable(false);
        messageArea.setWrapText(true);
        messageArea.setStyle("-fx-control-inner-background: #0d1b2a; -fx-text-fill: #e0e1dd; -fx-font-family: Consolas;");

        panel.getChildren().addAll(statusBox, logLabel, messageArea);
        return panel;
    }

    private VBox createStatusBox() {
        VBox box = new VBox(10);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10; -fx-padding: 15;");

        Label statusTitle = new Label("📊 状态面板");
        statusTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusTitle.setTextFill(Color.LIGHTCYAN);

        VBox statsBox = new VBox(8);

        addStatusLabel(statsBox, "回合: ", "turnLabel", "0");
        addStatusLabel(statsBox, "得分: ", "scoreLabel", "0");
        addStatusLabel(statsBox, "🔊 声呐: ", "sonarLabel", "0");
        addStatusLabel(statsBox, "💣 深弹: ", "bombLabel", "0");
        addStatusLabel(statsBox, "⛽ 燃料: ", "fuelLabel", "0");
        addStatusLabel(statsBox, "🚢 潜艇: ", "subLabel", "0");

        box.getChildren().addAll(statusTitle, statsBox);
        return box;
    }

    private void addStatusLabel(VBox parent, String prefix, String id, String defaultValue) {
        HBox row = new HBox(5);
        Label prefixLbl = new Label(prefix);
        prefixLbl.setTextFill(Color.LIGHTGRAY);
        prefixLbl.setFont(Font.font("Arial", 12));

        Label valueLbl = new Label(defaultValue);
        valueLbl.setId(id);
        valueLbl.setTextFill(Color.WHITE);
        valueLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        row.getChildren().addAll(prefixLbl, valueLbl);
        parent.getChildren().add(row);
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

    private void startGame() {
        gameEngine.startNewGame(difficulty, level);
        gameLoop.start();
        render();
        addMessage("游戏开始！祝你好运，舰长！");
    }

    private void pauseGame() {
        if (gameEngine.getState() == GameState.PLAYING) {
            gameEngine.setState(GameState.PAUSED);
            gameLoop.stop();

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("游戏暂停");
            alert.setHeaderText("游戏已暂停");
            alert.setContentText("选择操作:");

            ButtonType resumeBtn = new ButtonType("继续游戏");
            ButtonType menuBtn = new ButtonType("返回菜单");
            alert.getButtonTypes().setAll(resumeBtn, menuBtn);

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                if (result.get() == resumeBtn) {
                    gameEngine.setState(GameState.PLAYING);
                    gameLoop.start();
                } else {
                    returnToMenu();
                }
            }
        }
    }

    private void returnToMenu() {
        gameLoop.stop();
        MainMenu mainMenu = new MainMenu();
        Main.switchScene(mainMenu.getScene());
    }

    private void showGameOver() {
        boolean isVictory = gameEngine.getState() == GameState.VICTORY;
        int finalScore = gameEngine.getScore();

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(isVictory ? "🎉 胜利！" : "💀 失败");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);
        content.setStyle(isVictory ? "-fx-background-color: #1a5c3a;" : "-fx-background-color: #5c1a1a;");

        Label resultLabel = new Label(isVictory ? "🏆 任务完成！" : "💔 任务失败");
        resultLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        resultLabel.setTextFill(Color.WHITE);

        Label scoreLabel = new Label("最终得分: " + finalScore);
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        scoreLabel.setTextFill(isVictory ? Color.LIGHTGREEN : Color.LIGHTCORAL);

        if (isVictory) {
            VBox inputBox = new VBox(10);
            Label saveLabel = new Label("保存你的成绩:");
            saveLabel.setFont(Font.font("Arial", 14));
            saveLabel.setTextFill(Color.WHITE);

            TextField nameField = new TextField("舰长");
            nameField.setMaxWidth(200);

            Button saveBtn = new Button("保存成绩");
            saveBtn.setStyle("-fx-background-color: #f1c40f; -fx-text-fill: #000;");
            saveBtn.setOnAction(e -> {
                String name = nameField.getText().trim();
                if (name.isEmpty()) name = "舰长";
                DataStorage.HighScore highScore = new DataStorage.HighScore(
                        name, finalScore, gameEngine.getDifficulty()
                );
                DataStorage.saveHighScore(highScore);
                addMessage("成绩已保存: " + name + " - " + finalScore + "分");
                dialog.close();
            });

            inputBox.getChildren().addAll(saveLabel, nameField, saveBtn);
            content.getChildren().addAll(resultLabel, scoreLabel, inputBox);
        } else {
            Label reasonLabel = new Label(
                    gameEngine.getDestroyer().isDestroyed()
                            ? "驱逐舰被摧毁了..."
                            : "资源耗尽，无法继续战斗..."
            );
            reasonLabel.setFont(Font.font("Arial", 16));
            reasonLabel.setTextFill(Color.LIGHTGRAY);
            content.getChildren().addAll(resultLabel, scoreLabel, reasonLabel);
        }

        Button menuBtn = new Button("返回菜单");
        menuBtn.setOnAction(e -> {
            dialog.close();
            returnToMenu();
        });
        content.getChildren().add(menuBtn);

        dialog.getDialogPane().setContent(content);
        dialog.setOnCloseRequest(e -> returnToMenu());
        dialog.showAndWait();
    }

    private void render() {
        gc.clearRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);
        long currentTime = System.nanoTime();

        drawBackground();
        drawGrid();
        drawObstacles();
        drawSonarHistory();
        drawSupplyShips();
        drawExplosions();
        drawSubmarines(currentTime);
        drawTorpedoes();
        drawDestroyer();
        updateStatusLabels();
    }

    private void drawBackground() {
        gc.setFill(Color.rgb(13, 27, 42));
        gc.fillRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);

        for (int i = 0; i < 50; i++) {
            double x = Math.random() * CANVAS_SIZE;
            double y = Math.random() * CANVAS_SIZE;
            double size = Math.random() * 3 + 1;
            gc.setFill(Color.rgb(65, 90, 119, 0.3));
            gc.fillOval(x, y, size, size);
        }
    }

    private void drawGrid() {
        gc.setStroke(Color.rgb(65, 90, 119, 0.5));
        gc.setLineWidth(0.5);

        for (int i = 0; i <= GRID_SIZE; i++) {
            gc.strokeLine(i * CELL_SIZE, 0, i * CELL_SIZE, CANVAS_SIZE);
            gc.strokeLine(0, i * CELL_SIZE, CANVAS_SIZE, i * CELL_SIZE);
        }
    }

    private void drawObstacles() {
        gc.setFill(Color.rgb(100, 100, 100));
        for (Position pos : gameEngine.getObstacles()) {
            double x = pos.getX() * CELL_SIZE;
            double y = pos.getY() * CELL_SIZE;
            gc.fillRect(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);
        }
    }

    private void drawSonarHistory() {
        for (SonarResult result : gameEngine.getSonarHistory()) {
            Position pos = result.getTargetPosition();
            double x = pos.getX() * CELL_SIZE + CELL_SIZE / 2.0;
            double y = pos.getY() * CELL_SIZE + CELL_SIZE / 2.0;

            Color color;
            if (result.getDistance() <= 2) {
                color = Color.rgb(255, 100, 100, 0.4);
            } else if (result.getDistance() <= 5) {
                color = Color.rgb(255, 200, 100, 0.3);
            } else if (result.getDistance() <= 9) {
                color = Color.rgb(100, 200, 255, 0.2);
            } else {
                color = Color.rgb(150, 150, 255, 0.15);
            }

            gc.setFill(color);
            gc.fillOval(x - 10, y - 10, 20, 20);

            gc.setStroke(color.darker());
            gc.setLineWidth(1);
            gc.strokeOval(x - 12, y - 12, 24, 24);
        }
    }

    private void drawSupplyShips() {
        for (SupplyShip ship : gameEngine.getSupplyShips()) {
            if (ship.isUsed()) continue;

            double x = ship.getPosition().getX() * CELL_SIZE;
            double y = ship.getPosition().getY() * CELL_SIZE;
            double centerX = x + CELL_SIZE / 2.0;
            double centerY = y + CELL_SIZE / 2.0;

            gc.setFill(Color.rgb(46, 204, 113));
            gc.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            Text text = new Text("+");
            double textX = centerX - text.getLayoutBounds().getWidth() / 2.0;
            double textY = centerY + text.getLayoutBounds().getHeight() / 2.0 - 3;
            gc.fillText("+", textX, textY);
        }
    }

    private void drawExplosions() {
        for (DepthCharge charge : gameEngine.getDepthCharges()) {
            if (!charge.isExplosionActive()) continue;

            double centerX = charge.getTargetPosition().getX() * CELL_SIZE + CELL_SIZE / 2.0;
            double centerY = charge.getTargetPosition().getY() * CELL_SIZE + CELL_SIZE / 2.0;
            int frame = charge.getExplosionFrame();
            int maxFrames = DepthCharge.getMaxExplosionFrames();

            double progress = (double) frame / maxFrames;
            double radius = charge.getExplosionRadius() * CELL_SIZE * (0.5 + progress * 0.8);
            double alpha = 1.0 - progress * 0.8;

            Color innerColor = Color.rgb(255, 200, 50, alpha);
            Color outerColor = Color.rgb(255, 100, 0, alpha * 0.6);

            gc.setFill(outerColor);
            gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

            gc.setFill(innerColor);
            gc.fillOval(centerX - radius * 0.6, centerY - radius * 0.6, radius * 1.2, radius * 1.2);
        }
    }

    private void drawSubmarines(long currentTime) {
        for (Submarine sub : gameEngine.getSubmarines()) {
            if (sub.isDestroyed()) continue;

            boolean isVisible = sub.isVisible(currentTime);
            boolean isTemporarilyRevealed = sub.isTemporarilyRevealed(currentTime);

            if (!isVisible) {
                continue;
            }

            double x = sub.getPosition().getX() * CELL_SIZE;
            double y = sub.getPosition().getY() * CELL_SIZE;
            double centerX = x + CELL_SIZE / 2.0;
            double centerY = y + CELL_SIZE / 2.0;

            if (isTemporarilyRevealed) {
                gc.setFill(Color.rgb(255, 200, 50, 0.8));
                gc.fillOval(x, y, CELL_SIZE, CELL_SIZE);

                gc.setFill(Color.rgb(52, 73, 94));
                gc.fillOval(x + 3, y + 8, CELL_SIZE - 6, CELL_SIZE - 16);

                gc.setFill(Color.rgb(44, 62, 80));
                gc.fillRect(x + 10, y + 5, CELL_SIZE - 20, 10);

                gc.setFill(Color.YELLOW);
                gc.fillOval(centerX - 4, y + 1, 8, 8);

                gc.setFill(Color.RED);
                gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
                gc.fillText("!", centerX - 3, y - 5);
            } else if (sub.isInjured()) {
                gc.setFill(Color.rgb(231, 76, 60, 0.4));
                gc.fillOval(x - 2, y - 2, CELL_SIZE + 4, CELL_SIZE + 4);

                gc.setFill(Color.rgb(192, 57, 43));
                gc.fillOval(x + 3, y + 8, CELL_SIZE - 6, CELL_SIZE - 16);

                gc.setFill(Color.rgb(150, 40, 30));
                gc.fillRect(x + 10, y + 5, CELL_SIZE - 20, 10);

                gc.setFill(Color.ORANGE);
                gc.fillOval(centerX - 3, y + 2, 6, 6);

                gc.setFill(Color.RED);
                gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                gc.fillText("×", centerX - 5, centerY + 4);
            } else if (sub.isDiving()) {
                gc.setFill(Color.rgb(100, 150, 200, 0.5));
                gc.fillOval(x + 2, y + 2, CELL_SIZE - 4, CELL_SIZE - 4);

                gc.setFill(Color.rgb(70, 120, 170, 0.7));
                gc.fillOval(x + 3, y + 8, CELL_SIZE - 6, CELL_SIZE - 16);

                gc.setFill(Color.rgb(50, 90, 130, 0.7));
                gc.fillRect(x + 10, y + 5, CELL_SIZE - 20, 10);
            } else {
                gc.setFill(Color.rgb(52, 73, 94));
                gc.fillOval(x + 3, y + 8, CELL_SIZE - 6, CELL_SIZE - 16);

                gc.setFill(Color.rgb(44, 62, 80));
                gc.fillRect(x + 10, y + 5, CELL_SIZE - 20, 10);

                gc.setFill(Color.rgb(231, 76, 60));
                gc.fillOval(centerX - 3, y + 2, 6, 6);
            }

            if (sub.isRevealed() && !isTemporarilyRevealed) {
                gc.setStroke(Color.rgb(52, 152, 219, 0.6));
                gc.setLineWidth(2);
                gc.strokeRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);
            }
        }
    }

    private void drawTorpedoes() {
        gc.setFill(Color.rgb(255, 87, 51));
        for (Torpedo torpedo : gameEngine.getTorpedoes()) {
            if (!torpedo.isActive()) continue;

            double x = torpedo.getPosition().getX() * CELL_SIZE + CELL_SIZE / 2.0;
            double y = torpedo.getPosition().getY() * CELL_SIZE + CELL_SIZE / 2.0;

            gc.fillOval(x - 5, y - 5, 10, 10);

            gc.setFill(Color.rgb(255, 165, 0, 0.5));
            int trailDx = -torpedo.getDx() * 10;
            int trailDy = -torpedo.getDy() * 10;
            gc.fillOval(x + trailDx - 3, y + trailDy - 3, 6, 6);

            gc.setFill(Color.rgb(255, 87, 51));
        }
    }

    private void drawDestroyer() {
        Destroyer destroyer = gameEngine.getDestroyer();
        if (destroyer.isDestroyed()) return;

        double x = destroyer.getPosition().getX() * CELL_SIZE;
        double y = destroyer.getPosition().getY() * CELL_SIZE;
        double centerX = x + CELL_SIZE / 2.0;
        double centerY = y + CELL_SIZE / 2.0;

        gc.setFill(Color.rgb(149, 165, 166));
        gc.fillRect(x + 5, y + 10, CELL_SIZE - 10, CELL_SIZE - 20);

        gc.setFill(Color.rgb(189, 195, 199));
        gc.fillRect(x + 8, y + 5, CELL_SIZE - 16, 8);

        gc.setFill(Color.rgb(52, 152, 219));
        gc.fillRect(centerX - 2, y - 5, 4, 15);

        gc.setFill(Color.RED);
        gc.fillOval(centerX - 3, y - 8, 6, 6);
    }

    private void updateStatusLabels() {
        updateLabel("turnLabel", String.valueOf(gameEngine.getTurn()));
        updateLabel("scoreLabel", String.valueOf(gameEngine.getScore()));
        updateLabel("sonarLabel", String.valueOf(gameEngine.getDestroyer().getSonarCount()));
        updateLabel("bombLabel", String.valueOf(gameEngine.getDestroyer().getDepthChargeCount()));

        int fuel = gameEngine.getDestroyer().getFuel();
        Label fuelLabel = (Label) scene.lookup("#fuelLabel");
        if (fuelLabel != null) {
            fuelLabel.setText(String.valueOf(fuel));
            if (fuel <= 10) {
                fuelLabel.setTextFill(Color.RED);
            } else if (fuel <= 30) {
                fuelLabel.setTextFill(Color.ORANGE);
            } else {
                fuelLabel.setTextFill(Color.WHITE);
            }
        }

        long subsLeft = gameEngine.getSubmarines().stream()
                .filter(s -> !s.isDestroyed())
                .count();
        updateLabel("subLabel", subsLeft + " / " + gameEngine.getSubmarines().size());
    }

    private void updateLabel(String id, String text) {
        Label label = (Label) scene.lookup("#" + id);
        if (label != null) {
            label.setText(text);
        }
    }

    private void addMessage(String message) {
        if (messageArea != null) {
            messageArea.appendText("[" + gameEngine.getTurn() + "] " + message + "\n");
            messageArea.setScrollTop(Double.MAX_VALUE);
        }
    }

    public Scene getScene() {
        return scene;
    }
}
