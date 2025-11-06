package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.ImageLoader;

import java.net.URL;
import java.util.function.Consumer;

/**
 * Màn hình cài đặt trong game Arkanoid.
 * <p>
 * Cho phép người chơi bật/tắt nhạc nền (Music) và hiệu ứng âm thanh (Sound),
 * đồng thời quay lại màn hình trước đó thông qua nút "BACK".
 */
public class SettingScreen {
    private final int width;
    private final int height;
    private final Scene scene;
    private Runnable onBack;
    private Consumer<Boolean> onMusicToggle;
    private Consumer<Boolean> onSfxToggle;
    private final ToggleButton musicToggle;
    private final ToggleButton sfxToggle;

    /**
     * Khởi tạo màn hình cài đặt với kích thước cho trước.
     *
     * @param width  chiều rộng của màn hình
     * @param height chiều cao của màn hình
     */
    public SettingScreen(int width, int height) {
        this.width = width;
        this.height = height;

        // === ẢNH NỀN ===
        Image bgImage = ImageLoader.getInstance().loadFromFileName("setting_scr.png");
        ImageView bgView = new ImageView(bgImage);
        bgView.setFitWidth(width);
        bgView.setFitHeight(height);
        bgView.setPreserveRatio(false);

        StackPane rootPane = new StackPane();
        rootPane.getChildren().add(bgView);

        BorderPane root = new BorderPane();
        rootPane.getChildren().add(root);

        // === MUSIC ROW ===
        Label musicLabel = new Label("Music");
        musicLabel.getStyleClass().add("glow-text");

        musicToggle = new ToggleButton("OFF");
        musicToggle.getStyleClass().add("toggle-button");
        musicToggle.setPrefSize(160, 60);
        musicToggle.setFocusTraversable(false);
        musicToggle.setOnAction(e -> {
            boolean on = musicToggle.isSelected();
            musicToggle.setText(on ? "ON" : "OFF");
            if (onMusicToggle != null) onMusicToggle.accept(on);
        });

        HBox musicRow = new HBox(20, musicLabel, musicToggle);
        musicRow.setAlignment(Pos.CENTER);

        // === SOUND ROW ===
        Label sfxLabel = new Label("Sound");
        sfxLabel.getStyleClass().add("glow-text");

        sfxToggle = new ToggleButton("ON");
        sfxToggle.getStyleClass().add("toggle-button");
        sfxToggle.setPrefSize(160, 60);
        sfxToggle.setFocusTraversable(false);
        sfxToggle.setOnAction(e -> {
            boolean on = sfxToggle.isSelected();
            sfxToggle.setText(on ? "ON" : "OFF");
            if (onSfxToggle != null) onSfxToggle.accept(on);
        });

        HBox sfxRow = new HBox(20, sfxLabel, sfxToggle);
        sfxRow.setAlignment(Pos.CENTER);

        // === BODY ===
        VBox body = new VBox(30, musicRow, sfxRow);
        body.setPadding(new Insets(30));
        body.setMaxWidth(500);
        body.setAlignment(Pos.CENTER);
        VBox.setMargin(body, new Insets(150, 0, 0, 0));
        body.setStyle("-fx-background-color: rgba(30, 30, 40, 0.7); -fx-background-radius: 15;");

        VBox centerBox = new VBox(40, body);
        centerBox.setAlignment(Pos.CENTER);
        root.setCenter(centerBox);

        // === FOOTER ===
        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("purple-button");
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        HBox footer = new HBox(backBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(0, 0, 60, 0));
        root.setBottom(footer);
        StackPane.setAlignment(footer, Pos.BOTTOM_CENTER);

        // === SCENE ===
        this.scene = new Scene(rootPane, width, height);
        this.scene.setFill(Color.BLACK);

        // === CSS ===
        URL css = getClass().getResource("/org/arkanoid/arkanoid/style2.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        // === TRẠNG THÁI MẶC ĐỊNH ===
        setMusicState(false);
        setSfxState(true);
    }

    /** @return Scene đại diện cho màn hình cài đặt. */
    public Scene getScene() {
        return scene;
    }

    /** Thiết lập hành động khi nhấn nút BACK. */
    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    /** Đăng ký callback khi bật/tắt nhạc. */
    public void setOnMusicToggle(Consumer<Boolean> c) {
        this.onMusicToggle = c;
    }

    /** Đăng ký callback khi bật/tắt âm thanh. */
    public void setOnSfxToggle(Consumer<Boolean> c) {
        this.onSfxToggle = c;
    }

    /** Cập nhật trạng thái nút nhạc. */
    public void setMusicState(boolean on) {
        musicToggle.setSelected(on);
        musicToggle.setText(on ? "ON" : "OFF");
    }

    /** Cập nhật trạng thái nút âm thanh. */
    public void setSfxState(boolean on) {
        sfxToggle.setSelected(on);
        sfxToggle.setText(on ? "ON" : "OFF");
    }

    /** @return true nếu nhạc đang bật. */
    public boolean isMusicOn() {
        return musicToggle.isSelected();
    }

    /** @return true nếu âm thanh đang bật. */
    public boolean isSfxOn() {
        return sfxToggle.isSelected();
    }
}
