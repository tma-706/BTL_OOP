package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class PausedScreen {

    private final Scene scene;

    // Callback có thể gắn từ bên ngoài
    private Runnable onResume = () -> {};
    private Runnable onRestart = () -> {};
    private Runnable onHelp = () -> {};
    private Runnable onMainMenu = () -> {};
    private Runnable onExit = () -> {};

    public PausedScreen(int width, int height) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: rgba(10,10,40,0.95);");

        Button resumeBtn = new Button("RESUME");
        Button restartBtn = new Button("RESTART");
        Button helpBtn = new Button("HELP");
        Button mainMenuBtn = new Button("MAIN MENU");
        Button exitBtn = new Button("EXIT");

        resumeBtn.setOnAction(e -> onResume.run());
        restartBtn.setOnAction(e -> onRestart.run());
        helpBtn.setOnAction(e -> onHelp.run());
        mainMenuBtn.setOnAction(e -> onMainMenu.run());
        exitBtn.setOnAction(e -> onExit.run());

        box.getChildren().addAll(resumeBtn, restartBtn, helpBtn, mainMenuBtn, exitBtn);

        scene = new Scene(box, width, height, Color.BLACK);

        // ESC/P để resume nhanh
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.P) {
                onResume.run();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnResume(Runnable onResume) {
        this.onResume = onResume != null ? onResume : () -> {};
    }

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart != null ? onRestart : () -> {};
    }

    public void setOnHelp(Runnable onHelp) {
        this.onHelp = onHelp != null ? onHelp : () -> {};
    }

    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu != null ? onMainMenu : () -> {};
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit != null ? onExit : () -> {};
    }
}