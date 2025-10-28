package org.arkanoid.arkanoid.myProject.System;

import javafx.application.Platform;
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelConfig;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelSelectScreen;
import org.arkanoid.arkanoid.myProject.System.Controller.Menu.MenuManager;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.GameOverScreen;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.PausedScreen;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.NameEntryScreen;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.Arrays;
import java.util.List;

public class GameWorldManager {
    private GameManager gameManager;
    private MenuManager menu;
    private Scene scene;
    private GameState currentState;
    private Scene gameplayScene;
    private Scene menuScene;
    private GameOverScreen gameOverScreen;
    // Vùng nút "Pause" ở góc phải trên
    private static final int PAUSE_BTN_SIZE = 40;
    private static final int PAUSE_BTN_MARGIN = 10;
    // Latch chống toggle liên tục khi giữ phím/chuột
    private boolean pauseToggleLatch = false;
    private PausedScreen pauseScreen;
    private LevelSelectScreen levelSelectScreen;
    private LevelProgress levelProgress = new LevelProgress();
    private List<LevelConfig> levelList = Arrays.asList(
            new LevelConfig(0, "NEON ROSE", "brick_1", 1.00, 1.00, 1.00),
            new LevelConfig(1, "CORAL BAY", "brick_2", 1.10, 0.95, 1.10),
            new LevelConfig(2, "ANCIENT RUINS", "brick_3", 1.20, 0.90, 1.20),
            new LevelConfig(3, "SKY TEMPLE", "brick_4", 1.30, 0.85, 1.30),
            new LevelConfig(4, "LAVA CAVES", "brick_5", 1.45, 0.80, 1.40),
            new LevelConfig(5, "CRYSTAL PEAK", "brick_6", 1.60, 0.75, 1.55)
    );
    private NameEntryScreen nameEntryScreen;
    private final HighScoreService highScoreService = new HighScoreService("https://charlottedev.me/");

    private enum PostNameAction { RETRY, MENU }
    private PostNameAction pendingPostNameAction = PostNameAction.MENU;

    public Scene getActiveScene() {
        return scene;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public GameWorldManager() {
        this.currentState = CurrentState.getGameState();
    }

    public void setPrimaryInputHandling(Scene scene) {
        InputHandler.getInstance().setScene(scene);
    }

    public void setActiveScene(Scene scene) {
        this.scene = scene;
    }

    public void initMenuManager() {
        if (menu == null) {
            menu = new MenuManager();
            menuScene = menu.initMenuScene();
        }
    }

    public void initGameplayManager() {
        if (gameManager == null) {
            gameManager = new GameManager();
            gameManager.init();
            gameplayScene = new Scene(gameManager.getRenderer().root,
                    Render.GAME_WIDTH + Render.STATUS_WIDTH,
                    Render.GAME_HEIGHT);
            gameplayScene.setFill(javafx.scene.paint.Color.BLACK);

        }
        // Start the GameplayManager's own game loop
    }

    private void ensureMenuInitialized() {
        if (menuScene == null) {
            initMenuManager();
        }
    }

    private void ensureGameplayInitialized() {
        if (gameplayScene == null || gameManager == null) {
            initGameplayManager();
        }
    }

    private void ensurePauseInitialized() {
        if (pauseScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            pauseScreen = new PausedScreen(w, h);

            // Gắn callback cho các nút
            pauseScreen.setOnResume(() -> {
                CurrentState.setGameState(GameState.RUNNING);
                applyActiveScene(gameplayScene);
                currentState = GameState.RUNNING;
            });

            pauseScreen.setOnRestart(() -> {
                ensureGameplayInitialized();
                gameManager.init();
                gameManager.drawAll();
                CurrentState.setGameState(GameState.READY);
                applyActiveScene(gameplayScene);
                currentState = GameState.READY;
            });

            pauseScreen.setOnHelp(() -> {
                // tuỳ bro xử lý help
            });

            pauseScreen.setOnMainMenu(this::switchToMenu);

            pauseScreen.setOnExit(Platform::exit);
        }
    }

    private void ensureLevelSelectInitialized() {
        if (levelSelectScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            try {
                levelSelectScreen = new LevelSelectScreen(w, h, levelList, levelProgress);
            } catch (RuntimeException ex) {
                // Chặn vòng lặp vô hạn nếu resource lỗi khiến constructor nổ
                System.err.println("[GameWorldManager] Failed to init LevelSelectScreen: " + ex.getMessage());
                ex.printStackTrace();
                // Quay về menu (hoặc giữ nguyên scene hiện tại)
                switchToMenu();
                return;
            }
            levelSelectScreen.setListener(new LevelSelectScreen.Listener() {
                @Override
                public void onBack() {
                    switchToMenu();
                }

                @Override
                public void onPlay(LevelConfig selected) {
                    // Khởi chạy level với độ khó đã chọn
                    ensureGameplayInitialized();
                    gameManager.startLevel(selected.mapFile, selected.ballSpeedMul,
                            selected.paddleWidthMul, selected.brickHpMul);
                    applyActiveScene(gameplayScene);
                    CurrentState.setGameState(GameState.READY);
                    currentState = GameState.READY;
                }
            });
        }
    }

    private void ensureGameOverInitialized() {
        if (gameOverScreen == null) {
            int w = org.arkanoid.arkanoid.myProject.View.Render.GAME_WIDTH + org.arkanoid.arkanoid.myProject.View.Render.STATUS_WIDTH;
            int h = org.arkanoid.arkanoid.myProject.View.Render.GAME_HEIGHT;
            gameOverScreen = new GameOverScreen(w, h);
            gameOverScreen.setListener(new GameOverScreen.Listener() {
                @Override
                public void onRetry() {
                    // Trước tiên bắt nhập tên, xong mới thực hiện Retry
                    pendingPostNameAction = PostNameAction.RETRY;
                    switchToNameEntry();
                }

                @Override
                public void onMenu() {
                    // Trước tiên bắt nhập tên, xong mới về Menu
                    pendingPostNameAction = PostNameAction.MENU;
                    switchToNameEntry();
                }
            });
        }
    }

    private void ensureNameEntryInitialized() {
        if (nameEntryScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            nameEntryScreen = new NameEntryScreen(w, h);
            nameEntryScreen.setListener(new NameEntryScreen.Listener() {
                @Override
                public void onSubmit(String name) {
                    int score = (gameManager != null) ? gameManager.getScore() : 0;
                    nameEntryScreen.setStatus("Saving...", javafx.scene.paint.Color.ORANGE);
                    highScoreService.submitScore(name, score).thenAccept(ok -> Platform.runLater(() -> {
                        if (!ok) {
                            nameEntryScreen.setStatus("Save failed. Try again or Skip.", javafx.scene.paint.Color.RED);
                        } else {
                            executePendingAction();
                        }
                    }));
                }

                @Override
                public void onSkip() {
                    executePendingAction();
                }
            });
        }
        // cập nhật điểm lần nào mở cũng đúng
        int score = (gameManager != null) ? gameManager.getScore() : 0;
        nameEntryScreen.setScore(score);
        nameEntryScreen.setStatus("", javafx.scene.paint.Color.ORANGE);
    }

    private void executePendingAction() {
        if (pendingPostNameAction == PostNameAction.RETRY) {
            ensureGameplayInitialized();
            gameManager.init();

            // đảm bảo gameplayScene trỏ đúng root nếu renderer thay đổi
            javafx.scene.Parent newRoot = gameManager.getRenderer().root;
            if (gameplayScene == null || gameplayScene.getRoot() != newRoot) {
                gameplayScene = new javafx.scene.Scene(newRoot,
                        Render.GAME_WIDTH + Render.STATUS_WIDTH,
                        Render.GAME_HEIGHT);
                gameplayScene.setFill(javafx.scene.paint.Color.BLACK);
            }

            applyActiveScene(gameplayScene);
            CurrentState.setGameState(GameState.READY);
            currentState = GameState.READY;
            gameManager.drawAll();
        } else {
            switchToMenu();
        }
    }

    private void applyActiveScene(Scene targetScene) {
        setPrimaryInputHandling(targetScene);
        setActiveScene(targetScene);
    }

    private void switchToPause() {
        ensurePauseInitialized();
        applyActiveScene(pauseScreen.getScene());
        CurrentState.setGameState(GameState.PAUSED);
        currentState = GameState.PAUSED;
    }


    public void switchToMenu() {
        ensureMenuInitialized();
        applyActiveScene(menuScene);
        CurrentState.setGameState(GameState.MENU);
        currentState = GameState.MENU;
    }

    public void switchToGameplay() {
        ensureGameplayInitialized();
        applyActiveScene(gameplayScene);
        CurrentState.setGameState(GameState.READY);
        currentState = GameState.READY;
    }

    private void switchToLevelSelect() {
        ensureLevelSelectInitialized();
        applyActiveScene(levelSelectScreen.getScene());
        CurrentState.setGameState(GameState.LEVEL_SELECT);
        currentState = GameState.LEVEL_SELECT;
    }

    private void switchToNameEntry() {
        ensureNameEntryInitialized();
        applyActiveScene(nameEntryScreen.getScene());
        // Giữ nguyên GameState = GAME_OVER để update loop không override
        CurrentState.setGameState(GameState.GAME_OVER);
        currentState = GameState.GAME_OVER;
    }

    private void switchToGameOver() {
        ensureGameOverInitialized();
        applyActiveScene(gameOverScreen.getScene());
        CurrentState.setGameState(GameState.GAME_OVER);
        currentState = GameState.GAME_OVER;
    }

    // Toggle Pause/Resume
    private void togglePause() {
        GameState s = CurrentState.getGameState();
        if (s == GameState.RUNNING || s == GameState.READY) {
            // chuyển sang Pause Scene ngay lập tức
            switchToPause();
        } else if (s == GameState.PAUSED) {
            // resume về gameplay scene
            CurrentState.setGameState(GameState.RUNNING);
            applyActiveScene(gameplayScene);
            currentState = GameState.RUNNING;
        }
    }


    // Kiểm tra click trong vùng nút pause (góc phải trên của scene)
    // Kiểm tra click trong vùng nút pause (góc phải trên của scene)
    private boolean isPauseButtonClicked() {
        // Dùng peek để KHÔNG ăn click nếu không trúng nút
        if (!InputHandler.getInstance().isMousePressedPeek()) return false;
        double mx = InputHandler.getInstance().getMouseX();
        double my = InputHandler.getInstance().getMouseY();

        int sceneW = Render.GAME_WIDTH + Render.STATUS_WIDTH;
        int x0 = sceneW - PAUSE_BTN_MARGIN - PAUSE_BTN_SIZE;
        int y0 = PAUSE_BTN_MARGIN;
        int x1 = x0 + PAUSE_BTN_SIZE;
        int y1 = y0 + PAUSE_BTN_SIZE;

        boolean inside = mx >= x0 && mx <= x1 && my >= y0 && my <= y1;

        if (inside) {
            // Chỉ consume click khi đúng vào nút pause
            InputHandler.getInstance().isMousePressed();
            return true;
        }
        return false;
    }


    // Gom logic phát hiện yêu cầu toggle pause từ P/ESC hoặc click nút
    private boolean isPauseToggleRequest() {
        boolean keyPressed = InputHandler.getInstance().isAnyKeyPressed()
                && (InputHandler.getInstance().getLastPressedKey() == javafx.scene.input.KeyCode.P
                || InputHandler.getInstance().getLastPressedKey() == javafx.scene.input.KeyCode.ESCAPE);
        boolean mousePressedOnButton = isPauseButtonClicked();
        boolean anyPressed = keyPressed || mousePressedOnButton;

        // Debounce bằng latch
        if (anyPressed && !pauseToggleLatch) {
            pauseToggleLatch = true;
            return true;
        }
        if (!anyPressed) {
            pauseToggleLatch = false;
        }
        return false;
    }

    // Gọi ở cả RUNNING và PAUSED để xử lý toggle
    private boolean handlePauseToggle() {
        if (isPauseToggleRequest()) {
            togglePause();
            return true;
        }
        return false;
    }


    public void updateGameWorld() {
        GameState state = CurrentState.getGameState();
        if (state != currentState) {
            switch (state) {
                case READY:
                    switchToGameplay();
                    break;
                case MENU:
                    switchToMenu();
                    break;
                case PAUSED:
                    switchToPause();
                    break;
                case LEVEL_SELECT:
                    switchToLevelSelect();
                    break;
                case GAME_OVER:
                    // khi GameManager set GAME_OVER -> chuyển ngay sang GameOverScreen
                    switchToGameOver();
                    break;
            }
        }
        switch (state) {
            case READY:
                ensureGameplayInitialized();
                // Ưu tiên xử lý Pause trước khi chuyển input cho GameManager
                if (handlePauseToggle()) {
                    // Vừa chuyển sang PAUSED, không xử lý khung RUNNING nữa
                    break;
                }

                gameManager.handleInput();
                gameManager.drawAll();
                gameManager.animateBallOnPaddle();
                break;
            case RUNNING:
                ensureGameplayInitialized();
                if (handlePauseToggle()) break;
                gameManager.handleInput();
                gameManager.update();
                gameManager.drawAll();
                break;
            case PAUSED:
                // đứng im ở pause, logic trên scene của PauseScreen sẽ xử lý resume/restart/...
                break;
            case MENU:
                break;
            case LEVEL_SELECT:
                // screen tự xử lý input qua control JavaFX
                break;
            case GAME_OVER:
                // ở màn Game Over, UI JavaFX trong GameOverScreen xử lý nút Retry/Menu
                break;

        }
    }
}
