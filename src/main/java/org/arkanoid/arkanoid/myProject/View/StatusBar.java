package org.arkanoid.arkanoid.myProject.View;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.arkanoid.arkanoid.myProject.Models.ExpandPaddlePowerUp;
import org.arkanoid.arkanoid.myProject.Models.FastBallPowerUp;
import org.arkanoid.arkanoid.myProject.Models.LaserPowerUp;
import org.arkanoid.arkanoid.myProject.Models.PowerUp;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.ImageLoader;

import java.util.HashMap;
import java.util.Map;

/**
 * Thanh trạng thái (StatusBar) hiển thị điểm, mạng, level và các Power-Up đang hoạt động.
 */
public class StatusBar {

    private final GameManager gameManager;
    private final VBox statusBar;                 // Toàn bộ thanh bên phải
    private final Label scoreLabel, livesLabel, levelLabel;
    private final VBox powerUpContainer;          // Khu vực liệt kê power-up

    private final ImageLoader loader = ImageLoader.getInstance();

    // ==== ICONS ====
    private final Image ICON_SHEET = loader.loadFromFileName("icon.png");
    private final Image ICON_SCORE = loader.getTile(ICON_SHEET, 0, 3, 20, 20);
    private final Image ICON_HEART = loader.getTile(ICON_SHEET, 0, 1, 20, 20);
    private final Image ICON_LEVEL = loader.getTile(ICON_SHEET, 0, 2, 20, 20);
    private final Image ICON_CLOCK = loader.getTile(ICON_SHEET, 0, 0, 20, 20);

    // Quản lý power-up hiển thị và timer
    private final Map<PowerUp, HBox> powerUpRows = new HashMap<>();
    private final Map<PowerUp, Timeline> powerUpTimers = new HashMap<>();

    // ===== CONSTRUCTOR =====
    public StatusBar(GameManager gameManager) {
        this.gameManager = gameManager;

        // Khởi tạo thanh chính
        statusBar = new VBox(12);
        statusBar.setPrefWidth(Render.STATUS_WIDTH);
        statusBar.setAlignment(Pos.TOP_CENTER);
        statusBar.setStyle("""
                    -fx-background-color: #1a1a1a;
                    -fx-border-color: #333;
                    -fx-border-width: 0 0 0 2;
                    -fx-padding: 0;
                """);

        // === HEADER ===
        Text title = new Text("ARKANOID");
        title.setFill(Color.CYAN);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Arial Black';");

        // === INFO ROWS ===
        scoreLabel = createValueRow(ICON_SCORE, "Score: 0");
        livesLabel = createValueRow(ICON_HEART, "Lives: 3");
        levelLabel = createValueRow(ICON_LEVEL, "Level: 1");

        // === POWER-UP SECTION ===
        Text powerUpTitle = new Text("POWER-UPS");
        powerUpTitle.setFill(Color.GOLD);
        powerUpTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        powerUpContainer = new VBox(6);
        powerUpContainer.setAlignment(Pos.CENTER);

        VBox powerUpSection = new VBox(8, powerUpTitle, powerUpContainer);
        powerUpSection.setAlignment(Pos.CENTER);

        // Thêm vào layout
        statusBar.getChildren().addAll(
                title,
                new SeparatorLine(),
                createIconRow(ICON_SCORE, scoreLabel),
                createIconRow(ICON_HEART, livesLabel),
                createIconRow(ICON_LEVEL, levelLabel),
                new SeparatorLine(),
                powerUpSection
        );

        // Bắt đầu cập nhật UI định kỳ
        startUIUpdateLoop();
    }

    // ====== UI BUILD HELPERS ======

    /**
     * Tạo dòng hiển thị icon + text
     */
    private HBox createIconRow(Image icon, Label label) {
        ImageView iv = new ImageView(icon);
        iv.setFitWidth(24);
        iv.setFitHeight(24);
        iv.setPreserveRatio(true);
        HBox row = new HBox(10, iv, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Tạo label hiển thị giá trị (ví dụ Score, Lives, Level)
     */
    private Label createValueRow(Image icon, String text) {
        Label label = new Label(text);
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-size: 14px; -fx-font-family: 'Consolas';");
        return label;
    }

    /**
     * Cập nhật điểm / mạng / level mỗi 100ms
     */
    private void startUIUpdateLoop() {
        Timeline loop = new Timeline(new KeyFrame(Duration.millis(100), e -> updateUI()));
        loop.setCycleCount(Animation.INDEFINITE);
        loop.play();
    }

    // ====== UI UPDATE LOOP ======

    private void updateUI() {
        scoreLabel.setText("Score: " + gameManager.getScore());
        livesLabel.setText("Lives: " + gameManager.getLives());
        levelLabel.setText("Level: " + gameManager.getCurrentLevelNumber());
    }

    /**
     * Khi power-up được kích hoạt → thêm vào danh sách hiển thị
     */
    public void onPowerUpActivated(PowerUp p) {
        if (powerUpRows.containsKey(p)) return;

        String name = switch (p) {
            case ExpandPaddlePowerUp ignored -> "Expand Paddle";
            case FastBallPowerUp ignored -> "Fast Ball";
            case LaserPowerUp ignored -> "Laser";
            default -> "Power-Up";
        };

        // Dòng hiển thị 1 power-up
        Label timeLabel = new Label("10");
        timeLabel.setTextFill(Color.YELLOW);
        timeLabel.setStyle("-fx-font-weight: bold;");

        Label nameLabel = new Label(name);
        nameLabel.setTextFill(Color.LIGHTGREEN);
        nameLabel.setStyle("-fx-font-size: 12px;");

        HBox row = new HBox(8,
                new ImageView(ICON_CLOCK) {{
                    setFitWidth(20);
                    setFitHeight(20);
                }},
                timeLabel,
                nameLabel
        );
        row.setAlignment(Pos.CENTER_LEFT);

        powerUpContainer.getChildren().add(row);
        powerUpRows.put(p, row);

        // Timer đếm ngược thời gian còn lại
        startPowerUpTimer(p, row, timeLabel, nameLabel);
    }

    // ====== POWER-UP DISPLAY ======

    /**
     * Khởi tạo timer đếm ngược cho power-up
     */
    private void startPowerUpTimer(PowerUp powerUp, HBox row, Label timeLabel, Label nameLabel) {
        // Tạo đồng hồ đếm ngược thời gian cho Power-Up
        Timeline timer = new Timeline();
        KeyFrame frame = new KeyFrame(Duration.seconds(1), e -> {
            int time = Integer.parseInt(timeLabel.getText()) - 1;
            timeLabel.setText(String.valueOf(time));

            // Hiệu ứng cảnh báo khi gần hết
            if (time <= 3) {
                blink(timeLabel);
                timeLabel.setTextFill(Color.RED);
            }

            // Khi hết thời gian → xóa Power-Up
            if (time <= 0) {
                nameLabel.setTextFill(Color.GRAY);
                timer.stop();
                fadeOutAndRemove(row, powerUp);
            }
        });

        timer.getKeyFrames().add(frame);
        timer.setCycleCount(10);
        timer.play();

        powerUpTimers.put(powerUp, timer);
    }

    /**
     * Hiệu ứng nhấp nháy khi sắp hết thời gian
     */
    private void blink(Label label) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), label);
        ft.setFromValue(1);
        ft.setToValue(0.3);
        ft.setCycleCount(2);
        ft.setAutoReverse(true);
        ft.play();
    }

    /**
     * Xóa dòng power-up với hiệu ứng mờ dần
     */
    private void fadeOutAndRemove(HBox row, PowerUp powerUp) {
        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), row);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> {
            powerUpContainer.getChildren().remove(row);
            powerUpRows.remove(powerUp);
            powerUpTimers.remove(powerUp);
        });
        fade.play();
    }

    /**
     * Khi power-up kết thúc sớm (do game logic)
     */
    public void onPowerUpDeactivated(PowerUp p) {
        HBox row = powerUpRows.get(p);
        if (row != null) fadeOutAndRemove(row, p);
    }

    public VBox getStatusBar() {
        return statusBar;
    }

    /**
     * Đường phân cách giữa các phần
     */
    private static class SeparatorLine extends Region {
        public SeparatorLine() {
            setPrefHeight(1);
            setPadding(new Insets(4, 0, 4, 0));
            setStyle("-fx-background-color: #444;");
        }
    }
}
