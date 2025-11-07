package org.arkanoid.arkanoid.myProject.GameRunner;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.System.GameWorldManager;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;

public class Main extends Application {

    private static AnimationTimer gameLoop;
    private static GameWorldManager gameWorldManager;
    private static Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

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

        gameWorldManager.switchToMenu();
        gameWorldManager.setPrimaryInputHandling(gameWorldManager.getActiveScene());

        // Bật nhạc nền cho menu (resource path tính từ src/main/resources)
        MusicService.getInstance().playBgm("org/arkanoid/arkanoid/Sound/BG_Music.mp3", 0.5);
        // Java
        var cl = Thread.currentThread().getContextClassLoader();
        System.out.println(cl.getResource("org/arkanoid/arkanoid/Sound/BG_Music.mp3"));
        // nếu in ra null => path còn sai hoặc file không được copy vào target/classes

        startGameLoop();
        primaryStage.setScene(gameWorldManager.getActiveScene());
        primaryStage.setTitle("Arkanoid Game");
        primaryStage.setResizable(false);
        primaryStage.show();

    }

    @Override
    public void stop() throws Exception {
        // Dọn audio khi thoát game
        MusicService.getInstance().shutdown();
        super.stop();
    }
}
