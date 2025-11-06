package org.arkanoid.arkanoid.myProject.System.Controller.Menu;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.io.IOException;

public class MenuManager {

    // Keep the scene object after it's loaded
    private Scene scene = null;
    Render render = new Render();
    MenuGraphicController controller = new MenuGraphicController();
    GameState gameState = null;
    // Callback mở Setting và game actions (có thể set trước hoặc sau khi init)
    private Runnable onOpenSettings;
    private Runnable onStartNewGame;
    private Runnable onContinueGame;
    private Runnable onOpenHighscore;
    private Runnable onOpenHelp;

    // A "getter" that also loads the scene if it hasn't been loaded yet (lazy loading)
    public Scene initMenuScene() {
        if (scene == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/arkanoid/arkanoid/FXML/Menu.fxml"));
                Parent root = loader.load();
                controller = loader.getController();
                if (controller != null) {
                    if (onOpenSettings != null) {
                        controller.setOnOpenSettings(onOpenSettings);
                    }
                    if (onStartNewGame != null) {
                        controller.setOnStartNewGame(onStartNewGame);
                    }
                    if (onContinueGame != null) {
                        controller.setOnContinueGame(onContinueGame);
                    }
                    if (onOpenHighscore != null) {
                        controller.setOnOpenHighscore(onOpenHighscore);
                    }
                    if (onOpenHelp != null) { // NEW
                        controller.setOnOpenHelp(onOpenHelp);
                    }
                }
                scene = new Scene(root, render.GAME_WIDTH + render.STATUS_WIDTH, Render.GAME_HEIGHT);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load Menu.fxml", e);
            }
        }
        return scene;
    }


    public void switchToMenu(Stage stage) {
        stage.setScene(initMenuScene());
        stage.setTitle("Menu");
        stage.show();
    }

    // Cho phép nơi gọi (GameWorldManager) inject hành vi
    public void setOnOpenSettings(Runnable onOpenSettings) {
        this.onOpenSettings = onOpenSettings;
        if (controller != null) {
            controller.setOnOpenSettings(onOpenSettings);
        }
    }

    public void setOnStartNewGame(Runnable onStartNewGame) {
        this.onStartNewGame = onStartNewGame;
        if (controller != null) controller.setOnStartNewGame(onStartNewGame);
    }

    public void setOnContinueGame(Runnable onContinueGame) {
        this.onContinueGame = onContinueGame;
        if (controller != null) controller.setOnContinueGame(onContinueGame);
    }

    public void setOnOpenHighscore(Runnable onOpenHighscore) {
        this.onOpenHighscore = onOpenHighscore;
        if (controller != null) controller.setOnOpenHighscore(onOpenHighscore);
    }

    public void setOnOpenHelp(Runnable onOpenHelp) { // NEW
        this.onOpenHelp = onOpenHelp;
        if (controller != null) controller.setOnOpenHelp(onOpenHelp);
    }

    public MenuManager() {
    }
}