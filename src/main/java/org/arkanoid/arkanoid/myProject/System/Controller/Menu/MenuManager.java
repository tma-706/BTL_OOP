package org.arkanoid.arkanoid.myProject.System.Controller.Menu;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;

import java.io.IOException;

public class MenuManager {

    // Keep the scene object after it's loaded
    private Scene scene = null;
    MenuGraphicController controller = new MenuGraphicController();
    GameState gameState = null;

    // A "getter" that also loads the scene if it hasn't been loaded yet (lazy loading)
    public Scene initMenuScene() {
        if (scene == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/arkanoid/arkanoid/Menu.fxml"));
                Parent root = loader.load();
                scene = new Scene(root, 700, 700);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load Menu.fxml", e);
            }
        }
        return scene;
    }

    public void switchToMenu (Stage stage) {
        stage.setScene(initMenuScene());
        stage.setTitle("Menu");
        stage.show();
    }

    public MenuManager() {}
}