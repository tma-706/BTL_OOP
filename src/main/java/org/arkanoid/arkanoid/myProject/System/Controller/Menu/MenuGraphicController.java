package org.arkanoid.arkanoid.myProject.System.Controller.Menu;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;

public class MenuGraphicController {
    @FXML
    private Label statusLabel;

    @FXML
    private void handleButtonClick() {
        statusLabel.setText("Button was clicked!");
        CurrentState.setGameState(GameState.READY);
    }
    @FXML
    private void handleStartGame() {
        CurrentState.setGameState(GameState.READY);
    }
    @FXML
    private void handleExit() {
        statusLabel.setText("Button is exited!");
    }
    @FXML
    private void handleInstructions() {
        statusLabel.setText("Button is pressed!");
    }

    public MenuGraphicController() {};
}
