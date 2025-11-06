package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelConfig;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;

// ... existing code ...
public class LevelSelectScreen {

    public interface Listener {
        void onBack();
        void onPlay(LevelConfig selected);
    }

    private final Scene scene;
    private final List<LevelConfig> levels;
    private final LevelProgress progress;
    private final Label nameLabel = new Label();
    private final HBox starsBox = new HBox(4);
    private int selected = 0;
    private Listener listener;

    // Marker level (shape tạm) để highlight/chọn
    private final List<StackPane> levelMarkers = new ArrayList<>();

    public LevelSelectScreen(int width, int height, List<LevelConfig> levels, LevelProgress progress) {
        this.levels = levels;
        this.progress = progress;

        // Nền tạm: Pane màu trơn (khỏi cần ảnh)
        Pane mapPane = new Pane();
        mapPane.setPrefSize(width, height - 80);
        mapPane.setStyle("-fx-background-color: linear-gradient(to bottom, #00111a, #002233);");

        // Vẽ các marker level tạm (hình tròn + số)
        // Layout demo theo grid 5 cột x N dòng, spacing nhẹ nhàng
        int cols = 5;
        double originX = 80;
        double originY = 80;
        double cellW = (width - 2 * originX) / cols;
        double cellH = (height - 160) / Math.max(1, (int) Math.ceil(levels.size() / (double) cols));

        for (int i = 0; i < levels.size(); i++) {
            int r = i / cols;
            int c = i % cols;

            double cx = originX + c * cellW + cellW / 2;
            double cy = originY + r * cellH + cellH / 2;

            Circle dot = new Circle(22);
            dot.setStrokeWidth(2);

            Label idxLabel = new Label(String.valueOf(i + 1));
            idxLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;-fx-font-family: Minecraft");

            StackPane marker = new StackPane(dot, idxLabel);
            marker.setLayoutX(cx - 22);
            marker.setLayoutY(cy - 22);
            marker.setCursor(javafx.scene.Cursor.HAND);

            final int idx = i;
            marker.setOnMouseClicked(e -> {
                if (progress.isUnlocked(idx)) {
                    selected = idx;
                    updateInfo();
                }
            });

            levelMarkers.add(marker);
            mapPane.getChildren().add(marker);
        }

        // Thanh info phía dưới: tên level + sao + nút
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        starsBox.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = new Button("MAIN MENU");
        Button playBtn = new Button("CONTINUE");
        Button leftBtn = new Button("<");
        Button rightBtn = new Button(">");

        leftBtn.setOnAction(e -> selectPrev());
        rightBtn.setOnAction(e -> selectNext());
        backBtn.setOnAction(e -> { if (listener != null) listener.onBack(); });
        playBtn.setOnAction(e -> {
            if (listener != null && progress.isUnlocked(selected)) {
                listener.onPlay(levels.get(selected));
            }
        });

        HBox nav = new HBox(12, leftBtn, nameLabel, starsBox, rightBtn, playBtn, backBtn);
        nav.setAlignment(Pos.CENTER);
        nav.setStyle("-fx-background-color: rgba(0,30,50,0.9); -fx-padding: 10 16;");

        VBox root = new VBox(mapPane, nav);
        root.setStyle("-fx-background-color: black;");
        scene = new Scene(root, width, height, Color.BLACK);
        // Cập nhật thông tin + màu sắc marker
        updateInfo();
    }

    public Scene getScene() {
        return scene;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private void selectPrev() {
        if (selected > 0) selected--;
        updateInfo();
    }

    private void selectNext() {
        if (selected < levels.size() - 1 && progress.isUnlocked(selected + 1)) {
            selected++;
        }
        updateInfo();
    }

    private void updateInfo() {
        LevelConfig cfg = levels.get(selected);
        nameLabel.setText(cfg.name);
        // Vẽ sao theo progress
        int stars = progress.getStars(selected);
        starsBox.getChildren().clear();
        for (int i = 0; i < 5; i++) {
            Label s = new Label(i < stars ? "★" : "☆");
            s.setTextFill(i < stars ? Color.YELLOW : Color.DARKGRAY);
            s.setStyle("-fx-font-size: 18px;");
            starsBox.getChildren().add(s);
        }
        // Nếu level bị khoá -> tô xám tên
        nameLabel.setOpacity(progress.isUnlocked(selected) ? 1.0 : 0.4);

        // Update visual cho từng marker: unlocked/locked/selected
        for (int i = 0; i < levelMarkers.size(); i++) {
            StackPane marker = levelMarkers.get(i);
            Circle dot = (Circle) marker.getChildren().get(0);

            boolean unlocked = progress.isUnlocked(i);
            boolean isSelected = (i == selected);

            if (!unlocked) {
                dot.setFill(Color.web("#555a", 0.6));
                dot.setStroke(Color.DARKGRAY);
                marker.setOpacity(0.5);
            } else if (isSelected) {
                dot.setFill(Color.web("#00d4ff"));
                dot.setStroke(Color.web("#ffffff"));
                marker.setOpacity(1.0);
            } else {
                dot.setFill(Color.web("#2ecc71"));
                dot.setStroke(Color.web("#0b3d2e"));
                marker.setOpacity(0.95);
            }
        }
    }
}
// ... existing code ...