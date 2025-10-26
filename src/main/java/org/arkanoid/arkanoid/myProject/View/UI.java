package org.arkanoid.arkanoid.myProject.View;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.HashMap;
import java.util.Map;

public class UI {

    private final VBox statusBar;
    private final Label scoreLabel;
    private final Label livesLabel;
    private final Label levelLabel;
    private final VBox powerUpContainer;
    private final GameManager gameManager;

    // Icons
    private static final Image ICONS = loadIcon("ui.png");

    private static final Image ICON_COIN = cropImage(ICONS, 0, 43, 37, 19);
    private static final Image ICON_HEART = cropImage(ICONS, 0, 0, 28, 24);
    private static final Image ICON_TROPHY = cropImage(ICONS, 0, 28, 37, 19);
    private static final Image ICON_CLOCK = cropImage(ICONS, 0, 62, 31, 29);

    // Power-up tracking
    private final Map<PowerUp, HBox> powerUpRows = new HashMap<>();
    private final Map<PowerUp, Timeline> powerUpTimers = new HashMap<>();
    private final Map<PowerUp, Label> timeLabels = new HashMap<>();

    public UI(GameManager gameManager) {
        this.gameManager = gameManager;

        statusBar = new VBox(12);
        statusBar.setPrefWidth(Render.STATUS_WIDTH);
        statusBar.setStyle("-fx-background-color: #1a1a1a; -fx-padding: 15; -fx-border-color: #333; -fx-border-width: 0 0 0 2;");
        statusBar.setAlignment(Pos.TOP_CENTER);

        // === TITLE ===
        Text title = new Text("ARKANOID");
        title.setFill(Color.CYAN);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Arial Black';");

        // === SCORE ROW ===
        HBox scoreRow = createIconRow(ICON_COIN, "Score: 0");
        scoreLabel = (Label) scoreRow.getChildren().get(1);

        // === LIVES ROW ===
        HBox livesRow = createIconRow(ICON_HEART, "Lives: 3");
        livesLabel = (Label) livesRow.getChildren().get(1);

        // === LEVEL ROW ===
        HBox levelRow = createIconRow(ICON_TROPHY, "Level: 1");
        levelLabel = (Label) levelRow.getChildren().get(1);

        // === POWER-UP CONTAINER ===
        Text powerUpTitle = new Text("POWER-UPS");
        powerUpTitle.setFill(Color.GOLD);
        powerUpTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        powerUpContainer = new VBox(6);
        powerUpContainer.setAlignment(Pos.CENTER);

        VBox powerUpSection = new VBox(8, powerUpTitle, powerUpContainer);
        powerUpSection.setAlignment(Pos.CENTER);

        // Add all
        statusBar.getChildren().addAll(
                title,
                new SeparatorLine(),
                scoreRow,
                livesRow,
                levelRow,
                new SeparatorLine(),
                powerUpSection
        );

        // Start UI update loop
        startUIUpdateLoop();
    }

    // Helper: Tạo dòng có icon + label
    private HBox createIconRow(Image icon, String text) {
        ImageView iv = new ImageView(icon);
        iv.setFitWidth(24);
        iv.setFitHeight(24);
        iv.setPreserveRatio(true);

        Label label = new Label(text);
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-size: 14px; -fx-font-family: 'Consolas';");

        HBox row = new HBox(10, iv, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Dòng phân cách mỏng
    private static class SeparatorLine extends Region {
        public SeparatorLine() {
            setPrefHeight(1);
            setStyle("-fx-background-color: #444;");
            setPadding(new Insets(4, 0, 4, 0));
        }
    }

    // Load icon từ resources
    private static Image loadIcon(String name) {
        try {
            return new Image(UI.class.getResourceAsStream("/org/arkanoid/arkanoid/image/" + name));
        } catch (Exception e) {
            System.err.println("Icon not found: " + name);
            return new Image(UI.class.getResourceAsStream("/org/arkanoid/arkanoid/image/icon_missing.png"));
        }
    }

    // Cập nhật UI mỗi 100ms
    private void startUIUpdateLoop() {
        Timeline uiUpdate = new Timeline(new KeyFrame(Duration.millis(100), e -> updateUI()));
        uiUpdate.setCycleCount(Timeline.INDEFINITE);
        uiUpdate.play();
    }

    private void updateUI() {
        scoreLabel.setText("Score: " + gameManager.getScore());
        livesLabel.setText("Lives: " + gameManager.getLives());
        levelLabel.setText("Level: " + (gameManager.getCurrentMap() + 1));
    }

    // Gọi khi power-up được kích hoạt
    public void onPowerUpActivated(PowerUp powerUp) {
        if (powerUpRows.containsKey(powerUp)) return;

        String name = powerUp instanceof ExpandPaddlePowerUp ? "Expand Paddle" :
                powerUp instanceof FastBallPowerUp ? "Fast Ball" : "Unknown";

        ImageView clockIv = new ImageView(ICON_CLOCK);
        clockIv.setFitWidth(20);
        clockIv.setFitHeight(20);

        Label timeLabel = new Label("10");
        timeLabel.setTextFill(Color.YELLOW);
        timeLabel.setStyle("-fx-font-weight: bold;");

        Label nameLabel = new Label(name);
        nameLabel.setTextFill(Color.LIGHTGREEN);
        nameLabel.setStyle("-fx-font-size: 12px;");

        HBox row = new HBox(8, clockIv, timeLabel, nameLabel);
        row.setAlignment(Pos.CENTER_LEFT);

        powerUpContainer.getChildren().add(row);
        powerUpRows.put(powerUp, row);
        timeLabels.put(powerUp, timeLabel);

        final int[] timeLeft = {10};

        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeLeft[0]--;
            timeLabel.setText(String.valueOf(timeLeft[0]));

            if (timeLeft[0] <= 3) {
                blink(timeLabel);
                timeLabel.setTextFill(Color.RED);
            }

            if (timeLeft[0] <= 0) {
                timeLabel.setText("0");
                nameLabel.setTextFill(Color.GRAY);
                ((Timeline) e.getSource()).stop(); // AN TOÀN HƠN
                fadeOutAndRemove(row, powerUp);
            }
        }));
        timer.setCycleCount(10);
        timer.play();

        powerUpTimers.put(powerUp, timer);
    }

    // Hiệu ứng nhấp nháy
    private void blink(Label label) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), label);
        ft.setFromValue(1.0);
        ft.setToValue(0.3);
        ft.setCycleCount(2);
        ft.setAutoReverse(true);
        ft.play();
    }

    // Xóa power-up với hiệu ứng fade
    private void fadeOutAndRemove(HBox row, PowerUp powerUp) {
        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), row);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> {
            powerUpContainer.getChildren().remove(row);
            powerUpRows.remove(powerUp);
            timeLabels.remove(powerUp);
            powerUpTimers.remove(powerUp);
        });
        fade.play();
    }

    // Gọi khi power-up hết (nếu cần chủ động)
    public void onPowerUpDeactivated(PowerUp powerUp) {
        HBox row = powerUpRows.get(powerUp);
        if (row != null) {
            fadeOutAndRemove(row, powerUp);
        }
    }

    public VBox getStatusBar() {
        return statusBar;
    }

    private static Image loadImage(String name) {
        return new Image(Render.class.getResourceAsStream("/org/arkanoid/arkanoid/image/"+ name));
    }

    private static Image cropImage(Image sheet, int x, int y, int w, int h) {
        WritableImage cropped = new WritableImage(sheet.getPixelReader(), x, y, w, h);
        return cropped;
    }
}
