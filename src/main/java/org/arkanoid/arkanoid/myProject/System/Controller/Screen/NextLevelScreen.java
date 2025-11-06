package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.io.IOException;

/**
 * Màn hình chuyển level với hiệu ứng kéo xuống + fade
 * Dùng trong GameManager để hiển thị giữa các level
 */
public class NextLevelScreen {

    private final NextLevelScreenGraphicController controller;
    private final StackPane overlay;
    private final Pane gamePane;

    public NextLevelScreen(Pane gamePane) {
        this.gamePane = gamePane;

        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/arkanoid/arkanoid/FXML/NextLevelScreen.fxml")
            );
            
            // Load the overlay
            overlay = loader.load();
            
            // Get the controller
            controller = loader.getController();
            
            // Position the overlay in the center of the game pane
            overlay.setLayoutX(0);
            overlay.setLayoutY((double) Render.GAME_HEIGHT / 4);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load NextLevelScreen.fxml", e);
        }
    }

    /**
     * Hiển thị màn hình "LEVEL X"
     * @param text số level (1, 2, 3...)
     * @param onComplete callback khi xong (bắt đầu level mới)
     */
    public void show(String text, Runnable onComplete) {
        // Add overlay to game pane if not already added
        if (!gamePane.getChildren().contains(overlay)) {
            gamePane.getChildren().add(overlay);
        }
        
        gamePane.setDisable(true);
        
        // Trigger animation via controller
        controller.show(text, () -> {
            gamePane.getChildren().remove(overlay);
            gamePane.setDisable(false);
            if (onComplete != null) onComplete.run();
        });
    }
}
