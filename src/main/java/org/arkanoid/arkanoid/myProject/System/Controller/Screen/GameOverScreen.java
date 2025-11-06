package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;

import java.io.IOException;

/**
 * Màn hình Game Over đơn giản: hiển thị text + 2 nút: YES (Retry) / NO (Menu)
 */
public class GameOverScreen {

    public interface Listener {
        void onRetry();
        void onMenu();
    }

    private final Scene scene;
    private final GameOverScreenGraphicController controller;

    public GameOverScreen(int width, int height) {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/arkanoid/arkanoid/FXML/GameOverScreen.fxml")
            );

            // Load the root node
            Parent root = loader.load();

            // Get the controller
            controller = loader.getController();

            // Create scene
            scene = new Scene(root, width, height, Color.BLACK);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load GameOverScreen.fxml", e);
        }
    }

    public Scene getScene() {
        return scene;
    }

    public void setListener(Listener listener) {
        // Adapt the listener interface
        controller.setListener(new GameOverScreenGraphicController.Listener() {
            @Override
            public void onRetry() {
                listener.onRetry();
            }

            @Override
            public void onMenu() {
                listener.onMenu();
            }
        });
    }
}