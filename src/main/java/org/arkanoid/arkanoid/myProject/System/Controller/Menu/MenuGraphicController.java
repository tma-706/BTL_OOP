package org.arkanoid.arkanoid.myProject.System.Controller.Menu;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.util.Callback;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class MenuGraphicController {
    @FXML
    private Label statusLabel;

    @FXML
    private ListView<String> menuList;

    // Map tên item -> hành vi
    private final Map<String, Runnable> actions = new LinkedHashMap<>();

    // Callback được inject từ MenuManager/GameWorldManager
    private Runnable onOpenSettings;
    private Runnable onStartNewGame;
    private Runnable onContinueGame;
    private Runnable onOpenHighscore;
    private Runnable onOpenHelp;

    public MenuGraphicController() {
    }

    @FXML
    private void initialize() {
        // Khai báo các mục menu theo thứ tự hiển thị
        actions.put("START GAME", this::handleStartGame);
        actions.put("CONTINUE", this::handleContinue);
        actions.put("SELECT LEVEL", this::handleSelectLevel);
        actions.put("SETTINGS", this::handleSettings);
        actions.put("HELP", this::handleHelp);
        actions.put("HIGHSCORE", this::handleHighscore);
        actions.put("EXIT", this::handleExit);

        // Đẩy item vào ListView
        menuList.setItems(FXCollections.observableArrayList(actions.keySet()));

        // Mỗi ô là 1 Button
        menuList.setCellFactory(new Callback<>() {
            @Override
            public ListCell<String> call(ListView<String> lv) {
                return new ListCell<>() {
                    private final Button btn = new Button();

                    {
                        btn.setMaxWidth(Double.MAX_VALUE);
                        btn.setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: #ffffff; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 10;");
                        btn.setOnAction(e -> {
                            String key = getItem();
                            Runnable r = actions.get(key);
                            if (r != null) r.run();
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setGraphic(null);
                        } else {
                            btn.setText(item);
                            setGraphic(btn);
                        }
                    }
                };
            }
        });

        // Khóa chiều cao để chỉ hiển thị đúng 4 hàng, phần còn lại scroll
        double cell = 56; // chiều cao ước lượng cho 1 nút
        menuList.setFixedCellSize(cell);
        menuList.setPrefHeight(cell * 4 + 2); // 4 hàng
        menuList.setFocusTraversable(false);

        // Lăn chuột: mặc định ListView đã hỗ trợ, không cần code thêm
    }

    // ========== Hành vi các mục ==========
    private void handleStartGame() {
        // Hỏi xác nhận trước khi reset toàn bộ
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Start New Game");
        confirm.setHeaderText("Start New Game");
        confirm.setContentText("Would you like to start a new game? All unsaved progress will be lost.");
        Optional<ButtonType> rs = confirm.showAndWait();
        if (rs.isPresent() && rs.get() == ButtonType.OK) {
            if (onStartNewGame != null) {
                onStartNewGame.run();
            } else {
                statusLabelSet("Starting...");
                CurrentState.setGameState(GameState.READY);
            }
        } else {
            // No/Cancel -> về lại menu như cũ (không làm gì)
            statusLabelSet("Cancelled.");
        }
    }

    private void handleContinue() {
        if (onContinueGame != null) {
            onContinueGame.run();
        } else {
            statusLabelSet("Continue (todo)!");
            // sau này: CurrentState.setGameState(GameState.RUNNING);
        }
    }

    private void handleSelectLevel() {
        statusLabelSet("Select Level");
        CurrentState.setGameState(GameState.LEVEL_SELECT);
    }

    private void handleSettings() {
        if (onOpenSettings != null) {
            onOpenSettings.run();
        } else {
            statusLabelSet("Settings (todo)!");
        }
    }

    private void handleHelp() {
        if (onOpenHelp != null) { // NEW
            onOpenHelp.run();
        } else {
            statusLabelSet("Help (todo)!");
        }
    }

    private void handleHighscore() {
        if (onOpenHighscore != null) {
            onOpenHighscore.run();
        } else {
            statusLabelSet("Highscore (todo)!");
        }
    }

    private void handleExit() {
        statusLabelSet("Exiting...");
        javafx.application.Platform.exit();
    }

    private void statusLabelSet(String text) {
        if (statusLabel != null) statusLabel.setText(text);
    }

    // Cho phép MenuManager inject callback mở Setting
    public void setOnOpenSettings(Runnable onOpenSettings) {
        this.onOpenSettings = onOpenSettings;
    }

    public void setOnStartNewGame(Runnable onStartNewGame) {
        this.onStartNewGame = onStartNewGame;
    }

    public void setOnContinueGame(Runnable onContinueGame) {
        this.onContinueGame = onContinueGame;
    }

    public void setOnOpenHighscore(Runnable onOpenHighscore) {
        this.onOpenHighscore = onOpenHighscore;
    }

    public void setOnOpenHelp(Runnable onOpenHelp) { // NEW
        this.onOpenHelp = onOpenHelp;
    }

    // Giữ lại mấy handler cũ nếu FXML còn tham chiếu, nhưng không dùng nữa
    @FXML
    private void handleButtonClick() {
        handleStartGame();
    }

    @FXML
    private void handleInstructions() {
        handleContinue();
    }

    @FXML
    private void handleExitLegacy() { // nếu FXML cũ còn gọi #handleExit
        handleExit();
    }
}