package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Màn hình Setting cơ bản.
 * - Có toggle để bật/tắt nhạc.
 * - Có nút Back (gán callback qua setOnBack).
 *
 * Cách dùng:
 *   SettingScreen settings = new SettingScreen(width, height);
 *   settings.setOnBack(() -> { /* chuyển về menu hoặc màn trước đó */ /* });
 *   settings.setOnMusicToggle(on -> { /* áp logic bật/tắt nhạc của bạn */ /* });
 *   settings.setMusicState(true); // hoặc false, tuỳ trạng thái ban đầu
 *   Scene settingsScene = settings.getScene();
 */
public class SettingScreen {

    private final int width;
    private final int height;
    private final Scene scene;

    private Runnable onBack;
    private java.util.function.Consumer<Boolean> onMusicToggle;

    private final ToggleButton musicToggle;

    public SettingScreen(int width, int height) {
        this.width = width;
        this.height = height;

        BorderPane root = new BorderPane();
        root.setPrefSize(width, height);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0f12, #1a1a22);");

        // Header
        Label title = new Label("Settings");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", 36));

        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(30, 20, 20, 20));

        // Body
        Label musicLabel = new Label("Music");
        musicLabel.setTextFill(Color.LIGHTGRAY);
        musicLabel.setFont(Font.font("Arial", 20));

        musicToggle = new ToggleButton("Music: OFF");
        musicToggle.setPrefWidth(180);
        musicToggle.setFocusTraversable(false);
        musicToggle.setOnAction(e -> {
            boolean on = musicToggle.isSelected();
            updateToggleText(on);
            if (onMusicToggle != null) {
                onMusicToggle.accept(on);
            }
        });

        HBox musicRow = new HBox(16, musicLabel, musicToggle);
        musicRow.setAlignment(Pos.CENTER_LEFT);

        VBox body = new VBox(18, musicRow);
        body.setPadding(new Insets(10, 30, 10, 30));
        body.setMaxWidth(480);
        body.setAlignment(Pos.TOP_LEFT);
        body.setStyle("-fx-background-color: rgba(255,255,255,0.03); -fx-background-radius: 8; -fx-padding: 18;");

        VBox centerBox = new VBox(20, header, body);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(10, 10, 10, 10));

        // Footer (Back button)
        Button backBtn = new Button("Back");
        backBtn.setPrefWidth(120);
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        HBox footer = new HBox(backBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(20, 20, 30, 20));

        root.setTop(spacer(10));
        root.setCenter(centerBox);
        root.setBottom(footer);

        this.scene = new Scene(root, width, height);
        this.scene.setFill(Color.BLACK);

        // Trạng thái mặc định: OFF
        setMusicState(false);
    }

    private Region spacer(double height) {
        Region r = new Region();
        r.setPrefHeight(height);
        return r;
    }

    private void updateToggleText(boolean on) {
        musicToggle.setText(on ? "Music: ON" : "Music: OFF");
        musicToggle.setStyle(on
                ? "-fx-background-color: #2e7d32; -fx-text-fill: white;"
                : "-fx-background-color: #455a64; -fx-text-fill: white;");
    }

    // API công khai

    public Scene getScene() {
        return scene;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    /**
     * Gán callback khi toggle nhạc đổi trạng thái.
     * @param onMusicToggle consumer nhận trạng thái mới (true = ON, false = OFF)
     */
    public void setOnMusicToggle(java.util.function.Consumer<Boolean> onMusicToggle) {
        this.onMusicToggle = onMusicToggle;
    }

    /**
     * Cập nhật trạng thái toggle từ bên ngoài (ví dụ lấy từ một MusicService).
     */
    public void setMusicState(boolean on) {
        musicToggle.setSelected(on);
        updateToggleText(on);
    }

    /**
     * Lấy trạng thái hiện tại của toggle.
     */
    public boolean isMusicOn() {
        return musicToggle.isSelected();
    }
}