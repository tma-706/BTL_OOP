package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

public class NameEntryGraphicController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label scoreLabel;
    @FXML
    private TextField nameField;
    @FXML
    private Button saveBtn;
    @FXML
    private Button skipBtn;
    @FXML
    private Label statusLabel;

    private HighScoreService service;
    private Listener listener;

    @FXML
    public void initialize() {
        // Wire up button actions
        saveBtn.setOnAction(e -> handleSave());
        skipBtn.setOnAction(e -> handleSkip());

        // Add enter key support for text field
        nameField.setOnAction(e -> handleSave());
    }

    /**
     * Must be called after FXML is loaded to inject dependencies
     */
    public void initScreen(HighScoreService service, int score) {
        this.service = service;
        setScore(score);
    }

    private void handleSave() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            setStatus("Name cannot be empty.", Color.RED);
            return;
        }
        setStatus("Saving...", Color.ORANGE);

        // Submit async
        int currentScore = Integer.parseInt(scoreLabel.getText().replace("Score: ", "").trim());
        service.submitScore(name, currentScore).thenAccept(success -> {
            Platform.runLater(() -> {
                if (success) {
                    setStatus("Saved to server!", Color.GREEN);
                } else {
                    setStatus("Saved locally (offline mode). Will sync later.", Color.ORANGE);
                }
                if (listener != null) {
                    listener.onSubmit(name);
                }
            });
        }).exceptionally(ex -> {
            Platform.runLater(() -> setStatus("Error: " + ex.getMessage(), Color.RED));
            return null;
        });
    }

    private void handleSkip() {
        if (listener != null) {
            listener.onSkip();
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setScore(int score) {
        scoreLabel.setText("Score: " + score);
    }

    public void setStatus(String msg, Color color) {
        statusLabel.setTextFill(color);
        statusLabel.setText(msg);
    }

    public interface Listener {
        void onSubmit(String name);

        void onSkip();
    }
}
