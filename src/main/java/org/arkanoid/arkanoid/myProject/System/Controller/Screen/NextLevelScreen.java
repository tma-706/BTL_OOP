package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.arkanoid.arkanoid.myProject.View.Render;

/**
 * Màn hình chuyển level với hiệu ứng kéo xuống + fade
 * Dùng trong GameManager để hiển thị giữa các level
 */
public class NextLevelScreen {

    private final StackPane overlay;
    private final Label levelLabel;
    private final Pane gamePane;
    private boolean isShowing = false;

    public NextLevelScreen(Pane gamePane) {
        this.gamePane = gamePane;
        this.overlay = new StackPane();
        this.levelLabel = createLevelLabel();
        setupOverlay();
    }

    private Label createLevelLabel() {
        Label label = new Label();
        label.setTextFill(Color.web("#FF4757"));
        label.setFont(Font.font("Arial", FontWeight.BOLD, 80));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(200, 100, 100, 0.75), 15, 0.5, 0, 5);");
        return label;
    }

    private void setupOverlay() {
        // TẠO OVERLAY NHỎ GIỮA MÀN HÌNH
        overlay.setPrefSize(Render.GAME_WIDTH, 350);
        overlay.setStyle("-fx-background-color: rgba(247, 180, 200, 0.94);");
        overlay.setVisible(false);
        overlay.setMouseTransparent(true);

        // CĂN GIỮA MÀN HÌNH (QUAN TRỌNG!)
        overlay.setLayoutX(0);
        overlay.setLayoutY((double) Render.GAME_HEIGHT / 4); // chính giữa

        // CHỮ CHỈ ẨN TRONG OVERLAY
        levelLabel.setTranslateY(-250); // chỉ cần -180 (trong 350px)
        overlay.getChildren().add(levelLabel);
    }

    /**
     * Hiển thị màn hình "LEVEL X"
     * @param text số level (1, 2, 3...)
     * @param onComplete callback khi xong (bắt đầu level mới)
     */
    public void show(String text, Runnable onComplete) {
        if (isShowing) return;
        isShowing = true;
        levelLabel.setText(text);

        // Reset hiệu ứng
        overlay.setOpacity(0);
        overlay.setVisible(true);
        levelLabel.setTranslateY(-250);
        if (!gamePane.getChildren().contains(overlay)) {
            gamePane.getChildren().add(overlay);
        }
        gamePane.setDisable(true);

        // Tạo lại hiệu ứng (copy từ hàm cũ)
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.4), overlay);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        TranslateTransition slideDown = new TranslateTransition(Duration.seconds(0.8), levelLabel);
        slideDown.setFromY(-250);
        slideDown.setToY(0);
        slideDown.setInterpolator(Interpolator.EASE_OUT);

        PauseTransition hold = new PauseTransition(Duration.seconds(1.8));

        TranslateTransition slideUp = new TranslateTransition(Duration.seconds(0.6), levelLabel);
        slideUp.setFromY(0);
        slideUp.setToY(-250);
        slideUp.setInterpolator(Interpolator.EASE_IN);

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.4), overlay);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition sequence = new SequentialTransition(
                new ParallelTransition(fadeIn, slideDown),
                hold,
                new ParallelTransition(slideUp, fadeOut)
        );

        sequence.setOnFinished(e -> Platform.runLater(() -> {
            gamePane.getChildren().remove(overlay);
            gamePane.setDisable(false);
            isShowing = false;
            if (onComplete != null) onComplete.run();
        }));

        sequence.play();
    }
}
