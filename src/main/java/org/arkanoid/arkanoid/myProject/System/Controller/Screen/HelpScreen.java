package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.ImageLoader;

import java.net.URL;

public class HelpScreen {
    private final Scene scene;
    private Runnable onBack = () -> {
    };

    public HelpScreen(int width, int height) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        var bg = ImageLoader.getInstance().loadFromFileName("help_screen.png");
        var bgView = new javafx.scene.image.ImageView(bg);
        bgView.setFitWidth(width);
        bgView.setFitHeight(height);

        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("purple-button");
        backBtn.setOnAction(e -> onBack.run());

        StackPane.setAlignment(backBtn, Pos.BOTTOM_CENTER);
        StackPane.setMargin(backBtn, new javafx.geometry.Insets(0, 0, 60, 0));

        root.getChildren().addAll(bgView, backBtn);
        scene = new Scene(root, width, height, Color.BLACK);

        URL css = HelpScreen.class.getResource("/org/arkanoid/arkanoid/stylesheets/style2.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        // Phím tắt: ESC hoặc F2
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.F2) {
                onBack.run();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = (onBack != null) ? onBack : () -> {
        };
    }
}
