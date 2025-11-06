// NameEntryScreen.java
package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

import java.io.IOException;

public class NameEntryScreen {

    public interface Listener {
        void onSubmit(String name);
        void onSkip();
    }

    private final Scene scene;
    private final NameEntryGraphicController controller;
    private final HighScoreService service;

    public NameEntryScreen(int width, int height, HighScoreService service) {
        this.service = service;

        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/arkanoid/arkanoid/FXML/NameEntryScreen.fxml")
            );
            
            // Load the root node
            Parent root = loader.load();
            
            // Get the controller
            controller = loader.getController();
            
            // Initialize the controller with service and initial score
            controller.initScreen(service, 0);
            
            // Create scene
            scene = new Scene(root, width, height);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load NameEntryScreen.fxml", e);
        }
    }

    public void setListener(Listener listener) {
        // Adapt the listener interface
        controller.setListener(new NameEntryGraphicController.Listener() {
            @Override
            public void onSubmit(String name) {
                listener.onSubmit(name);
            }

            @Override
            public void onSkip() {
                listener.onSkip();
            }
        });
    }

    public void setScore(int score) {
        controller.setScore(score);
    }

    public void setStatus(String msg, Color color) {
        controller.setStatus(msg, color);
    }

    public Scene getScene() {
        return scene;
    }
}
