package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class GameOverScreenGraphicController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label askLabel;
    @FXML
    private Button yesBtn;
    @FXML
    private Button noBtn;

    private Listener listener;

    @FXML
    public void initialize() {
        // Wire up button actions
        yesBtn.setOnAction(e -> handleRetry());
        noBtn.setOnAction(e -> handleMenu());

        // Disable focus traversal for cleaner look
        yesBtn.setFocusTraversable(false);
        noBtn.setFocusTraversable(false);
    }

    private void handleRetry() {
        if (listener != null) {
            listener.onRetry();
        }
    }

    private void handleMenu() {
        if (listener != null) {
            listener.onMenu();
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void onRetry();

        void onMenu();
    }
}