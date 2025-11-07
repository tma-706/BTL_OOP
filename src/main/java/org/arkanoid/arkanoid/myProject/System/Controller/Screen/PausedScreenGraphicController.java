package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class PausedScreenGraphicController {
    @FXML
    private Button ResumeButton;
    @FXML
    private Button RestartButton;
    @FXML
    private Button HelpButton;
    @FXML
    private Button MainMenuButton;
    @FXML
    private Button Exit;

    // Callbacks that will be set by PausedScreenManager
    private Runnable onResume;
    private Runnable onRestart;
    private Runnable onHelp;
    private Runnable onMainMenu;
    private Runnable onExit;

    @FXML
    public void initialize() {
        // This method is automatically called after FXML loading
        ResumeButton.setOnAction(e -> handleResume());
        RestartButton.setOnAction(e -> handleRestart());
        HelpButton.setOnAction(e -> handleHelp());
        MainMenuButton.setOnAction(e -> handleMainMenu());
        Exit.setOnAction(e -> handleExit());
    }

    private void handleResume() {
        if (onResume != null) {
            onResume.run();
        }
    }

    private void handleRestart() {
        if (onRestart != null) {
            onRestart.run();
        }
    }

    private void handleHelp() {
        if (onHelp != null) {
            onHelp.run();
        }
    }

    private void handleMainMenu() {
        if (onMainMenu != null) {
            onMainMenu.run();
        }
    }

    private void handleExit() {
        Platform.exit();
    }

    // Setters for callbacks
    public void setOnResume(Runnable onResume) {
        this.onResume = onResume;
    }

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public void setOnHelp(Runnable onHelp) {
        this.onHelp = onHelp;
    }

    public void setOnMainMenu(Runnable onMainMenu) {
        this.onMainMenu = onMainMenu;
    }

    public void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }
}
