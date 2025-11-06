package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class NextLevelScreenGraphicController {

    @FXML
    private StackPane overlay;
    @FXML
    private Label levelLabel;

    private boolean isShowing = false;

    @FXML
    public void initialize() {
        // Initial setup is done via FXML
    }

    /**
     * Show the level transition screen with animation
     *
     * @param text       The text to display (e.g., "LEVEL 1", "COMPLETE!")
     * @param onComplete Callback when animation finishes
     */
    public void show(String text, Runnable onComplete) {
        if (isShowing) return;
        isShowing = true;
        levelLabel.setText(text);

        // Reset animation state
        overlay.setOpacity(0);
        overlay.setVisible(true);
        levelLabel.setTranslateY(-250);

        // Create animations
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
            overlay.setVisible(false);
            isShowing = false;
            if (onComplete != null) onComplete.run();
        }));

        sequence.play();
    }

    public StackPane getOverlay() {
        return overlay;
    }
}
