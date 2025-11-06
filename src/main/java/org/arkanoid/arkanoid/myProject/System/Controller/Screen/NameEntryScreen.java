// NameEntryScreen.java
package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

public class NameEntryScreen {

    public interface Listener {
        void onSubmit(String name);

        void onSkip();
    }

    private final Scene scene;
    private Listener listener;
    private final Label scoreLabel = new Label("Score: 0");
    private final TextField nameField = new TextField();
    private final Label status = new Label();
    private final HighScoreService service;  // Thêm service để submit

    public NameEntryScreen(int width, int height, HighScoreService service) {
        this.service = service;  // Inject service

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setPrefSize(width, height);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.85);");

        Label title = new Label("SAVE YOUR SCORE");
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        scoreLabel.setTextFill(Color.web("#ddddff"));
        scoreLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label prompt = new Label("Enter your name:");
        prompt.setTextFill(Color.WHITE);
        prompt.setStyle("-fx-font-size: 16px;");

        nameField.setPromptText("Your name");
        nameField.setMaxWidth(260);

        Button saveBtn = new Button("SAVE");
        Button skipBtn = new Button("SKIP");
        styleBtn(saveBtn);
        styleBtn(skipBtn);

        HBox actions = new HBox(10, saveBtn, skipBtn);
        actions.setAlignment(Pos.CENTER);

        status.setTextFill(Color.ORANGE);

        saveBtn.setOnAction(e -> {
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
                    if (listener != null) listener.onSubmit(name);  // Gọi listener sau submit
                });
            }).exceptionally(ex -> {
                Platform.runLater(() -> setStatus("Error: " + ex.getMessage(), Color.RED));
                return null;
            });
        });

        skipBtn.setOnAction(e -> {
            if (listener != null) listener.onSkip();
        });

        VBox panel = new VBox(14, title, scoreLabel, prompt, nameField, actions, status);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(24));
        panel.setStyle(
                "-fx-background-color: linear-gradient(#4b33a5, #3b2a86);" +
                        "-fx-border-color: #9a86ff;" +
                        "-fx-border-width: 3;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        box.getChildren().add(panel);
        scene = new Scene(box, width, height, Color.BLACK);
    }

    private void styleBtn(Button b) {
        b.setStyle("-fx-background-color: #6a4bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #7c5dff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: #6a4bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6;"));
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setScore(int score) {
        scoreLabel.setText("Score: " + score);
    }

    public void setStatus(String msg, Color color) {
        status.setTextFill(color);
        status.setText(msg);
    }

    public Scene getScene() {
        return scene;
    }
}
