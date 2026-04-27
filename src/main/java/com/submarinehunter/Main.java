package com.submarinehunter;

import com.submarinehunter.ui.MainMenu;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage primaryStage;
    private static Scene currentScene;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("潜水艇猎手 - Submarine Hunter");
        primaryStage.setResizable(false);

        MainMenu mainMenu = new MainMenu();
        currentScene = mainMenu.getScene();
        primaryStage.setScene(currentScene);
        primaryStage.show();
    }

    public static void switchScene(Scene scene) {
        currentScene = scene;
        primaryStage.setScene(scene);
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }
}
