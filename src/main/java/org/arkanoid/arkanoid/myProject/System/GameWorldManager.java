package org.arkanoid.arkanoid.myProject.System;

import javafx.application.Platform;
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelConfig;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.LevelSelectScreen;
import org.arkanoid.arkanoid.myProject.System.Controller.Menu.MenuManager;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.*;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NameEntryScreen;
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
    // Setting screen + nhạc
    private SettingScreen settingScreen;
    private double volumeBeforeMute = 0.7;
    private double volumeBeforeSfxMute = 0.8;
    // Highscore screen
    private HighScoreScreen highScoreScreen;
    // Help screen
    private HelpScreen helpScreen;
    private boolean helpToggleLatch = false;
    private Scene prevSceneForHelp = null;
    private GameState prevStateForHelp = null;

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
        nameEntryScreen = new NameEntryScreen(Render.GAME_WIDTH, Render.GAME_HEIGHT, highScoreService);  // Inject service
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
            // Inject các action cho menu
            menu.setOnOpenSettings(this::switchToSettings);
            menu.setOnStartNewGame(this::startNewGameFromMenu);
            menu.setOnContinueGame(this::continueGameFromMenu);
            menu.setOnOpenHighscore(this::switchToHighscore);
            menu.setOnOpenHelp(this::switchToHelp);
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

    // Tạo mới game hoàn toàn và về trạng thái READY (đang chờ launch bóng)
    private void startNewGameFromMenu() {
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
        gameManager.showLevelPopup();
        CurrentState.setGameState(GameState.READY);
        currentState = GameState.READY;
        gameManager.drawAll();
    }

    // Tiếp tục game đang dở, set RUNNING và quay lại gameplayScene
    private void continueGameFromMenu() {
        ensureGameplayInitialized();
        applyActiveScene(gameplayScene);
        CurrentState.setGameState(GameState.RUNNING);
        currentState = GameState.RUNNING;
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
            pauseScreen = new PausedScreen();
            pauseScreen.initPauseScene(w,h);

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

    // Khởi tạo HighScoreScreen và gắn back
    private void ensureHighscoreInitialized() {
        if (highScoreScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            highScoreScreen = new HighScoreScreen(w, h, highScoreService);
            highScoreScreen.setOnBack(this::switchToMenu);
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
                    gameManager.showLevelPopup();
                    CurrentState.setGameState(GameState.READY);
                    currentState = GameState.READY;
                }
            });
        }
    }

    // Help
    private void ensureHelpInitialized() {
        if (helpScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            helpScreen = new HelpScreen(w, h);
            helpScreen.setOnBack(this::returnFromHelp);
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

    // Java
    private void ensureNameEntryInitialized() {
        int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
        int h = Render.GAME_HEIGHT;

        if (nameEntryScreen == null) {
            nameEntryScreen = new NameEntryScreen(w, h, highScoreService);
        }

        // Always (re)set the listener so SAVE/SKIP triggers navigation
        nameEntryScreen.setListener(new NameEntryScreen.Listener() {
            @Override
            public void onSubmit(String name) {
                int score = (gameManager != null) ? gameManager.getScore() : 0;
                nameEntryScreen.setStatus("Saving...", javafx.scene.paint.Color.ORANGE);
                highScoreService.submitScore(name, score).thenAccept(ok -> Platform.runLater(() -> {
                    if (ok) {
                        nameEntryScreen.setStatus("Saved successfully!", javafx.scene.paint.Color.GREEN);
                    } else {
                        nameEntryScreen.setStatus("Saved locally (offline). Will sync later.", javafx.scene.paint.Color.ORANGE);
                    }
                    executePendingAction(); // Go to Menu/Retry
                })).exceptionally(ex -> {
                    Platform.runLater(() -> nameEntryScreen.setStatus("Save failed: " + ex.getMessage() + ". Try again or Skip.", javafx.scene.paint.Color.RED));
                    return null;
                });
            }

            @Override
            public void onSkip() {
                executePendingAction(); // Go to Menu/Retry
            }
        });

        // Update score/status every time opening the screen
        int score = (gameManager != null) ? gameManager.getScore() : 0;
        nameEntryScreen.setScore(score);
        nameEntryScreen.setStatus("", javafx.scene.paint.Color.ORANGE);
    }


    // Khởi tạo SettingScreen và gắn callback
    private void ensureSettingInitialized() {
        if (settingScreen == null) {
            int w = Render.GAME_WIDTH + Render.STATUS_WIDTH;
            int h = Render.GAME_HEIGHT;
            settingScreen = new SettingScreen(w, h);

            MusicService svc = MusicService.getInstance();

            // Lấy trạng thái thật từ MusicService
            boolean musicOn = svc.isBgmEnabled();
            boolean sfxOn = svc.isSfxEnabled();

            // Đồng bộ giao diện
            settingScreen.setMusicState(musicOn);
            settingScreen.setSfxState(sfxOn);

            // Gắn nút Back
            settingScreen.setOnBack(this::switchToMenu);

            // NÚT MUSIC – lưu volume trước khi tắt
            settingScreen.setOnMusicToggle(on -> {
                if (!on && svc.getBgmVolume() > 0.001) {
                    volumeBeforeMute = svc.getBgmVolume(); // LƯU VOLUME CŨ
                }
                svc.setBgmEnabled(on);
                if (on) {
                    double v = volumeBeforeMute > 0.001 ? volumeBeforeMute : 0.7;
                    svc.setBgmVolume(v);
                }
            });

            // NÚT SFX – giống hệt
            settingScreen.setOnSfxToggle(on -> {
                if (!on && svc.getSfxVolume() > 0.001) {
                    volumeBeforeSfxMute = svc.getSfxVolume(); // LƯU VOLUME CŨ
                }
                svc.setSfxEnabled(on);
                if (on) {
                    double v = volumeBeforeSfxMute > 0.001 ? volumeBeforeSfxMute : 0.8;
                    svc.setSfxVolume(v);
                }
            });
        }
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

    // Public: mở màn Setting (không đổi GameState để tránh ảnh hưởng update loop)
    public void switchToSettings() {
        ensureSettingInitialized();
        applyActiveScene(settingScreen.getScene());
        // Giữ CurrentState ở MENU hoặc trạng thái hiện tại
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

    private void switchToHelp() {
        ensureHelpInitialized();
        // Lưu state + scene trước khi mở help để quay lại đúng chỗ
        prevSceneForHelp = this.scene;
        prevStateForHelp = CurrentState.getGameState();

        // Nếu đang chơi (READY/RUNNING) thì đóng băng về PAUSED
        if (prevStateForHelp == GameState.RUNNING || prevStateForHelp == GameState.READY) {
            CurrentState.setGameState(GameState.PAUSED);
            currentState = GameState.PAUSED;
        }

        applyActiveScene(helpScreen.getScene());
        // KHÔNG đổi currentState nếu đang ở MENU/LEVEL_SELECT/GAME_OVER
    }

    private void returnFromHelp() {
        // Quay lại scene trước
        if (prevSceneForHelp != null) {
            applyActiveScene(prevSceneForHelp);
        }
        // Khôi phục GameState trước đó (nếu có)
        if (prevStateForHelp != null) {
            CurrentState.setGameState(prevStateForHelp);
            currentState = prevStateForHelp;
        }
        // reset latch để tránh bật lại liền tay
        helpToggleLatch = true;
        // clear tham chiếu
        prevSceneForHelp = null;
        prevStateForHelp = null;
    }


    // Mở Highscore (kéo dữ liệu top 10 mỗi lần mở)
    private void switchToHighscore() {
        ensureHighscoreInitialized();
        highScoreScreen.loadTop10();
        applyActiveScene(highScoreScreen.getScene());
        // Giữ GameState = MENU để loop không can thiệp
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
