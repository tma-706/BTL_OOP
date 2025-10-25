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
<<<<<<< HEAD
    public void start(Stage primaryStage) throws Exception {
        Main.primaryStage = primaryStage;

        //init game world
        gameWorldManager = new GameWorldManager();

        startGameLoop();
        Scene scene = gameWorldManager.getActiveScene();
=======
    public void start(Stage primaryStage) {
        Render renderer = new Render();
        Paddle paddle = new Paddle(350, 632, 100, 38);
        Ball ball = new Ball(400, 600, 20, 20);
        GameManager gameManager = new GameManager(paddle, ball, renderer);

        renderer.setGameManager(gameManager);
        renderer.initializeUI(gameManager);

//        renderer.gameLayer.getChildren().add(renderer.gamePane);
        Scene scene = new Scene(renderer.root, 850, 700);
        scene.setFill(Color.BLACK);
>>>>>>> main

        gameWorldManager.setActiveScene(scene);
        gameWorldManager.SetPrimaryInputHandling(gameWorldManager.getActiveScene());


        primaryStage.setScene(gameWorldManager.getActiveScene());
        primaryStage.setTitle("Arkanoid Game");
        primaryStage.show();

<<<<<<< HEAD
=======
        gameManager.setupMouseControl(scene);
        gameManager.drawAll();
//        renderer.drawEverything();
        gameManager.startGameLoop(); // vòng lặp chạy trong GameManager
>>>>>>> main
    }

    public static void main(String[] args) {
        launch(args);
    }
}
