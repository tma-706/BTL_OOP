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

    // === Fields ===
    private Paddle paddle = (Paddle) GameObjectFactory.createGameObject("Paddle");
    private Ball ball = (Ball) GameObjectFactory.createGameObject("Ball");
    private final List<Brick> bricks = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<PowerUp> activePowerUps = new ArrayList<>();

    private Render renderer;
    private StatusBar statusBar;

    private final String[] maps = {
            "brick_1", "brick_2", "brick_3", "brick_4", "brick_5",
            "brick_6", "brick_7", "brick_8", "brick_9", "brick_10"
    };

    private int currentMap = 0;
    private int selectedLevelIdx = -1;
    private NextLevelScreen nextLevelScreen;
    private boolean isTransitioning = false;
    private int score = 0;
    private int lives = 3;

    public static final int BALL_PADDLE_GAP = -1;
    private int readyRollDir = 1;
    private int readyRollSpeed = 1;
    public static final int KEYBOARD_MOVE_SPEED = 8;

    // === Submodules ===
    private final InitControl initControl = new InitControl(this);
    private final InputControl inputControl = new InputControl(this);
    private final GameplayControl gameplayControl = new GameplayControl(this);
    private final CollisionControl collisionControl = new CollisionControl(this);
    private final PowerUpControl powerUpControl = new PowerUpControl(this);
    private final LevelControl levelControl = new LevelControl(this);

    // === Core Methods ===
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

    @Override
    public void dispose() {
        // nothing yet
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

    // === Getters & Setters ===
    public Paddle getPaddle() {
        return paddle;
    }

    public void setPaddle(Paddle paddle) {
        this.paddle = paddle;
    }

    public Ball getBall() {
        return ball;
    }

    public void setBall(Ball ball) {
        this.ball = ball;
    }

    public List<Brick> getBricks() {
        return bricks;
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public List<PowerUp> getActivePowerUps() {
        return activePowerUps;
    }

    public Render getRenderer() {
        return renderer;
    }

    public void setRenderer(Render renderer) {
        this.renderer = renderer;
    }

    public StatusBar getStatusBar() {
        return statusBar;
    }

    public void setStatusBar(StatusBar statusBar) {
        this.statusBar = statusBar;
    }

    public String[] getMaps() {
        return maps;
    }

    public int getCurrentMap() {
        return currentMap;
    }

    public void setCurrentMap(int currentMap) {
        this.currentMap = currentMap;
    }

    public int getSelectedLevelIdx() {
        return selectedLevelIdx;
    }

    public void setSelectedLevelIdx(int selectedLevelIdx) {
        this.selectedLevelIdx = selectedLevelIdx;
    }

    public NextLevelScreen getNextLevelScreen() {
        return nextLevelScreen;
    }

    public void setNextLevelScreen(NextLevelScreen nextLevelScreen) {
        this.nextLevelScreen = nextLevelScreen;
    }

    public boolean isTransitioning() {
        return isTransitioning;
    }

    public void setTransitioning(boolean transitioning) {
        isTransitioning = transitioning;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getReadyRollDir() {
        return readyRollDir;
    }

    public void setReadyRollDir(int readyRollDir) {
        this.readyRollDir = readyRollDir;
    }

    public int getReadyRollSpeed() {
        return readyRollSpeed;
    }

    public void setReadyRollSpeed(int readyRollSpeed) {
        this.readyRollSpeed = readyRollSpeed;
    }

    public int getCurrentLevelNumber() {
        return levelControl.getCurrentLevelNumber();
    }

    public InitControl getInitControl() {
        return initControl;
    }

    public InputControl getInputControl() {
        return inputControl;
    }

    public GameplayControl getGameplayControl() {
        return gameplayControl;
    }

    public CollisionControl getCollisionControl() {
        return collisionControl;
    }

    public PowerUpControl getPowerUpControl() {
        return powerUpControl;
    }

    public LevelControl getLevelControl() {
        return levelControl;
    }

    public void setUI(StatusBar statusBar) {
        this.statusBar = statusBar;
    }
}
