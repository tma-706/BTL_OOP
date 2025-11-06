package org.arkanoid.arkanoid.myProject.System.Controller;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameControl.*;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;
import org.arkanoid.arkanoid.myProject.System.StatesManager;
import org.arkanoid.arkanoid.myProject.View.Render;
import org.arkanoid.arkanoid.myProject.View.StatusBar;

import java.util.ArrayList;
import java.util.List;

public class GameManager extends StatesManager {

    public Paddle paddle = (Paddle) GameObjectFactory.createGameObject("Paddle");
    public Ball ball = (Ball) GameObjectFactory.createGameObject("Ball");
    public final List<Brick> bricks = new ArrayList<>();
    public final List<Bullet> bullets = new ArrayList<>();
    public final List<PowerUp> powerUps = new ArrayList<>();
    public final List<PowerUp> activePowerUps = new ArrayList<>();

    public Render renderer;
    public StatusBar statusBar;
    public final String[] maps = {"brick_1","brick_2", "brick_3","brick_4","brick_5",
                                    "brick_6","brick_7","brick_8","brick_9","brick_10"};
    public int currentMap = 0;
    public int selectedLevelIdx = -1;

    public NextLevelScreen nextLevelScreen;
    public boolean isTransitioning = false;
    public int score = 0;
    public int lives = 3;

    public static final int BALL_PADDLE_GAP = -1;
    public int readyRollDir = 1;
    public int readyRollSpeed = 1;
    public static final int KEYBOARD_MOVE_SPEED = 8;

    // Khởi tạo các module phụ
    private final InitControl initControl = new InitControl(this);
    private final InputControl inputControl = new InputControl(this);
    private final GameplayControl gameplayControl = new GameplayControl(this);
    private final CollisionControl collisionControl = new CollisionControl(this);
    private final PowerUpControl powerUpControl = new PowerUpControl(this);
    private final LevelControl levelControl = new LevelControl(this);

    @Override
    public final void init() {
        initControl.init();
    }

    @Override
    public void handleInput() {
        inputControl.handleInput();
    }

    public void startGameplay() {
        gameplayControl.startGameplay();
    }

    @Override
    public void update() {
        gameplayControl.update();
    }

    public void checkCollisions() {
        collisionControl.checkCollisions();
    }

    public void nextMap() {
        levelControl.nextMap();
    }

    public void gameOver() {
        gameplayControl.gameOver();
    }

    public void drawAll() {
        gameplayControl.drawAll();
    }

    public void playExplodeSfx() {
        gameplayControl.playExplodeSfx();
    }

    public void playLevelCompletedSfx() {
        gameplayControl.playLevelCompletedSfx();
    }

    public void playTickPowerUpSfx() {
        gameplayControl.playTickPowerUpSfx();
    }

    public void applyExploisonEffect(Brick brick) {
        gameplayControl.applyExploisonEffect(brick);
    }

    public void applyPowerUpEffect(Paddle paddle) {
        gameplayControl.applyPowerUpEffect(paddle);
    }

    public void playGameOverSfx() {
        gameplayControl.playGameOverSfx();
    }

    // ✅ thêm lại hàm getRenderer() gốc
    public Render getRenderer() {
        return renderer;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public int getCurrentLevelNumber() {
        return levelControl.getCurrentLevelNumber();
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public void setUI(StatusBar statusBar) {
        this.statusBar = statusBar;
    }

    @Override
    public void dispose() {
    }

    public void animateBallOnPaddle() {
        initControl.animateBallOnPaddle();
    }

    public void startLevel(String mapFile, double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        levelControl.startLevel(mapFile, ballSpeedMul, paddleWidthMul, brickHpMul);
    }

    public void showLevelPopup() {
        levelControl.showLevelPopup(getCurrentLevelNumber());
    }
}
