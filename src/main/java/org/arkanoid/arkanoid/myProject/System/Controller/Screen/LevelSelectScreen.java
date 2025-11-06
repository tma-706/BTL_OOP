package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelConfig;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;

import java.util.List;

public class LevelSelectScreen {

    public interface Listener {
        void onBack();
        void onPlay(LevelConfig selected);
    }

    private final Scene scene;
    private final LevelSelectScreenGraphicController controller;
    private Listener listener;

    public LevelSelectScreen(int width, int height, List<LevelConfig> levels, LevelProgress progress) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/arkanoid/arkanoid/FXML/LevelSelect.fxml")
            );
            Parent root = loader.load();
            
            // Get controller from FXML
            controller = loader.getController();
            
            // Initialize levels in the controller
            controller.initLevels(levels, progress, width, height);
            
            // Set up callbacks
            controller.setOnBack(() -> {
                if (listener != null) {
                    listener.onBack();
                }
            });
            
            controller.setOnPlay(selectedConfig -> {
                if (listener != null) {
                    listener.onPlay(selectedConfig);
                }
            });
            
            scene = new Scene(root, width, height, Color.BLACK);
            
        } catch (Exception e) {
            System.err.println("Error loading LevelSelect.fxml: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to load LevelSelect.fxml", e);
        }
    }

    public Scene getScene() {
        return scene;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}