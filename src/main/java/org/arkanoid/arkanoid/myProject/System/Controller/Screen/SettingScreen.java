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

    /**
     * Khởi tạo màn hình cài đặt với kích thước cho trước.
     *
     * @param width  chiều rộng của màn hình
     * @param height chiều cao của màn hình
     */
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

        HBox sfxRow = new HBox(20, sfxLabel, sfxToggle);
        sfxRow.setAlignment(Pos.CENTER);

        // === BODY ===
        VBox body = new VBox(30, musicRow, sfxRow);
        body.setPadding(new Insets(30));
        body.setMaxWidth(500);
        body.setAlignment(Pos.CENTER);
        VBox.setMargin(body, new Insets(150, 0, 0, 0));
        body.setStyle("-fx-background-color: rgba(30, 30, 40, 0.7); -fx-background-radius: 15;");

        VBox centerBox = new VBox(20, header, body);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(10, 10, 10, 10));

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
        updateToggleText(on);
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
