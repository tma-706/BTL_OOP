package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

import java.io.IOException;

public class HighScoreScreen {

    private final Scene scene;
    private final HighScoreScreenGraphicController controller;
    private final HighScoreService service;

    public HighScoreScreen(int width, int height, HighScoreService service) {
        this.service = service;

        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/org/arkanoid/arkanoid/FXML/HighScoreScreen.fxml")
            );
            
            // Load the root node
            Parent root = loader.load();
            
            // Get the controller
            controller = loader.getController();
            
            // Initialize the controller with service
            controller.initScreen(service);
            
            // Create scene
            scene = new Scene(root, width, height);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load HighScoreScreen.fxml", e);
        }
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnBack(Runnable onBack) {
        controller.setOnBack(onBack);
    }

    public void loadTop10() {
        controller.loadTop10();
    }
}