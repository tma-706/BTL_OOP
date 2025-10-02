package org.arkanoid.arkanoid.myProject.GameRunner;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.Models.Ball;
import org.arkanoid.arkanoid.myProject.Models.Paddle;
import org.arkanoid.arkanoid.myProject.View.Render;
import org.arkanoid.arkanoid.myProject.Controller.GameManager;
import javafx.scene.paint.Color;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        Render renderer = new Render();
        Paddle paddle = new Paddle(350, 550, 100, 20);
        Ball ball = new Ball(400, 500, 20, 20);
        GameManager gameManager = new GameManager(paddle, ball, renderer);

        renderer.setGameManager(gameManager);

        Scene scene = new Scene(renderer.gamePane, 800, 600);
        scene.setFill(Color.BLACK);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Arkanoid Game");
        primaryStage.show();

        gameManager.setupMouseControl(scene);
        gameManager.drawAll();
        gameManager.startGameLoop(); // vòng lặp chạy trong GameManager
    }

    public static void main(String[] args) {
        launch(args);
    }
}