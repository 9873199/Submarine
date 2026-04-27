package com.submarinehunter.engine;

import javafx.animation.AnimationTimer;

public class GameLoop extends AnimationTimer {
    private final GameEngine gameEngine;
    private Runnable onUpdate;

    public GameLoop(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public void handle(long now) {
        gameEngine.update(now);
        if (onUpdate != null) {
            onUpdate.run();
        }
    }

    public void setOnUpdate(Runnable onUpdate) {
        this.onUpdate = onUpdate;
    }
}
