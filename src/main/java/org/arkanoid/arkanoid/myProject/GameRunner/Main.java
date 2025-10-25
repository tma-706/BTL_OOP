package org.arkanoid.arkanoid.myProject.GameRunner;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.System.GameWorldManager;
import org.arkanoid.arkanoid.myProject.System.States.CurrentState;
import org.arkanoid.arkanoid.myProject.System.States.GameState;
import org.arkanoid.arkanoid.myProject.View.GameplayRenderer;
import javafx.scene.paint.Color;

public class Main extends Application {

    private static AnimationTimer gameLoop;
    private static GameWorldManager gameWorldManager;
    private static Stage primaryStage;

    public void startGameLoop() {
        if (gameLoop != null) return;
        gameLoop =
                new AnimationTimer() {
                    @Override
                    public void handle(long now) {
                        gameWorldManager.updateGameWorld();
                        Scene newScene = gameWorldManager.getActiveScene();

                        //Change scene if necessary
                        if (primaryStage.getScene() != newScene && newScene != null) {
                            primaryStage.setScene(newScene);
                        }
                    }
                };
        gameLoop.start();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Main.primaryStage = primaryStage;

        //init game world
        gameWorldManager = new GameWorldManager();

        startGameLoop();
        Scene scene = gameWorldManager.getActiveScene();

        gameWorldManager.setActiveScene(scene);
        gameWorldManager.SetPrimaryInputHandling(gameWorldManager.getActiveScene());


        primaryStage.setScene(gameWorldManager.getActiveScene());
        primaryStage.setTitle("Arkanoid Game");
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}