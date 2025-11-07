package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.View.Render;

public class PausedScreen {

    private static PausedScreen instance;
    private Scene scene;
    // Callback có thể gắn từ bên ngoài
    private Runnable onResume = () -> {
    };
    private Runnable onRestart = () -> {
    };
    private Runnable onHelp = () -> {
    };
    private Runnable onMainMenu = () -> {
    };
    private Runnable onExit = () -> {
    };
    private PausedScreenGraphicController controller;

    public PausedScreen() {
    }

    public void initPauseScene(int width, int height) {
        if (scene == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/arkanoid/arkanoid/FXML/PausedScreen.fxml"));
                Parent root = loader.load();

                // Get the controller from the FXML loader
                controller = loader.getController();

                // Set up the callbacks in the controller
                controller.setOnResume(() -> onResume.run());
                controller.setOnRestart(() -> onRestart.run());
                controller.setOnHelp(() -> onHelp.run());
                controller.setOnMainMenu(() -> onMainMenu.run());
                controller.setOnExit(() -> onExit.run());

                scene = new Scene(root, width, height);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public Scene getScene() {
        if (scene == null) {
            initPauseScene(Render.GAME_WIDTH + Render.STATUS_WIDTH, Render.GAME_HEIGHT);
        }
        return scene;
    }

    public void setOnResume(Runnable onResume) {
        this.onResume = onResume != null ? onResume : () -> {
        };
    }

    @FXML
    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart != null ? onRestart : () -> {
        };
    }

    @FXML
    public void setOnHelp(Runnable onHelp) {
        this.onHelp = onHelp != null ? onHelp : () -> {
        };
    }

    @FXML
    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu != null ? onMainMenu : () -> {
        };
    }

    @FXML
    public void setOnExit(Runnable onExit) {
        this.onExit = onExit != null ? onExit : () -> {
        };
    }
}