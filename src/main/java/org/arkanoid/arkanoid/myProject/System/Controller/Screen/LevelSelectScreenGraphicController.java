package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelConfig;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;

import java.util.ArrayList;
import java.util.List;

public class LevelSelectScreenGraphicController {

    @FXML private Pane mapPane;
    @FXML private HBox navBar;
    @FXML private Button leftBtn;
    @FXML private Button rightBtn;
    @FXML private Button playBtn;
    @FXML private Button backBtn;
    @FXML private Label nameLabel;
    @FXML private HBox starsBox;
    
    private List<LevelConfig> levels;
    private LevelProgress progress;
    private int selected = 0;
    private List<StackPane> levelMarkers = new ArrayList<>();
    
    // Callbacks
    private Runnable onBack;
    private OnPlayCallback onPlay;
    
    @FunctionalInterface
    public interface OnPlayCallback {
        void accept(LevelConfig config);
    }
    
    @FXML
    public void initialize() {
        // Wire up button actions
        leftBtn.setOnAction(e -> selectPrev());
        rightBtn.setOnAction(e -> selectNext());
        backBtn.setOnAction(e -> handleBack());
        playBtn.setOnAction(e -> handlePlay());
    }
    
    /**
     * Initialize the level markers and data.
     * Must be called after FXML is loaded.
     */
    public void initLevels(List<LevelConfig> levels, LevelProgress progress, double width, double height) {
        this.levels = levels;
        this.progress = progress;
        
        // Clear existing markers
        mapPane.getChildren().clear();
        levelMarkers.clear();
        
        // Set map pane size
        mapPane.setPrefSize(width, height - 80);
        
        // Create level markers in a grid layout
        int cols = 5;
        double originX = 80;
        double originY = 80;
        double cellW = (width - 2 * originX) / cols;
        double cellH = (height - 160) / Math.max(1, (int) Math.ceil(levels.size() / (double) cols));
        
        for (int i = 0; i < levels.size(); i++) {
            int row = i / cols;
            int col = i % cols;
            
            double cx = originX + col * cellW + cellW / 2;
            double cy = originY + row * cellH + cellH / 2;
            
            Circle dot = new Circle(22);
            dot.setStrokeWidth(2);
            
            Label idxLabel = new Label(String.valueOf(i + 1));
            idxLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-family: Minecraft;");
            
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
        
        // Initial update
        updateInfo();
    }
    
    private void selectPrev() {
        if (selected > 0) {
            selected--;
            updateInfo();
        }
    }
    
    private void selectNext() {
        if (selected < levels.size() - 1 && progress.isUnlocked(selected + 1)) {
            selected++;
            updateInfo();
        }
    }
    
    private void handleBack() {
        if (onBack != null) {
            onBack.run();
        }
    }
    
    private void handlePlay() {
        if (onPlay != null && progress.isUnlocked(selected)) {
            onPlay.accept(levels.get(selected));
        }
    }
    
    private void updateInfo() {
        if (levels == null || levels.isEmpty()) return;
        
        LevelConfig cfg = levels.get(selected);
        nameLabel.setText(cfg.name);
        
        // Draw stars based on progress
        int stars = progress.getStars(selected);
        starsBox.getChildren().clear();
        for (int i = 0; i < 5; i++) {
            Label s = new Label(i < stars ? "★" : "☆");
            s.setTextFill(i < stars ? Color.YELLOW : Color.DARKGRAY);
            s.setStyle("-fx-font-size: 18px;");
            starsBox.getChildren().add(s);
        }
        
        // Dim name if level is locked
        nameLabel.setOpacity(progress.isUnlocked(selected) ? 1.0 : 0.4);
        
        // Update visual for each marker: unlocked/locked/selected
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
    
    // Setters for callbacks
    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }
    
    public void setOnPlay(OnPlayCallback onPlay) {
        this.onPlay = onPlay;
    }
}
