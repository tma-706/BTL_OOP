package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;

/**
 * Màn hình Game Over đơn giản: hiển thị text + 2 nút: YES (Retry) / NO (Menu)
 */
public class GameOverScreen {

    public interface Listener {
        void onRetry();
        void onMenu();
    }

    private final Scene scene;
    private Listener listener;

    public GameOverScreen(int width, int height) {
        // Nền đen
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        // Panel giữa màn hình (vibe retro tím)
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setMaxWidth(Math.min(520, width - 80));
        panel.setStyle(
                "-fx-background-color: linear-gradient(#4b33a5, #3b2a86);" +
                        "-fx-border-color: #9a86ff;" +
                        "-fx-border-width: 4;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        Label title = new Label("GAME OVER");
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 4, 0, 1, 1);");

        Label ask = new Label("RETRY?");
        ask.setTextFill(Color.web("#d9d6ff"));
        ask.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Hàng nút: YES / NO
        Button yesBtn = styledButton("YES");
        Button noBtn  = styledButton("NO");

        yesBtn.setOnAction(e -> { if (listener != null) listener.onRetry(); });
        noBtn.setOnAction(e -> { if (listener != null) listener.onMenu(); });

        HBox actions = new HBox(12, yesBtn, noBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        panel.getChildren().addAll(title, ask, actions);

        StackPane.setAlignment(panel, Pos.CENTER);
        root.getChildren().add(panel);

        scene = new Scene(root, width, height, Color.BLACK);
    }

    private Button styledButton(String text) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        b.setStyle(
                "-fx-background-color: linear-gradient(#6a4bff, #4b2acc);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 18;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #c7b8ff;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 6;"
        );
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color: linear-gradient(#7c5dff, #5b38e0);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 18;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #ffffff;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 6;"
        ));
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color: linear-gradient(#6a4bff, #4b2acc);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 18;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #c7b8ff;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 6;"
        ));
        return b;
    }

    public Scene getScene() {
        return scene;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}
