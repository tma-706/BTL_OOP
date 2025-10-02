package org.arkanoid.arkanoid.myProject.Controller;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.Models.Ball;
import org.arkanoid.arkanoid.myProject.Models.Brick;
import org.arkanoid.arkanoid.myProject.Models.NormalBrick;
import org.arkanoid.arkanoid.myProject.Models.Paddle;
import org.arkanoid.arkanoid.myProject.Models.PowerUp;
import org.arkanoid.arkanoid.myProject.Models.StrongBrick;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.ArrayList;
import java.util.List;

public class GameManager {
    private final Paddle paddle;
    private final Ball ball;
    private final List<Brick> bricks = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final Render renderer;

    private AnimationTimer gameLoop;
    private GameState gameState = GameState.READY;
    private int score = 0;
    private int lives = 3;
    // Khoảng cách giữa đáy bóng và mặt trên của paddle
    private static final int BALL_PADDLE_GAP = -1;

    // Tham số lăn bóng khi READY
    private int readyRollDir = 1;      // 1: sang phải, -1: sang trái
    private int readyRollSpeed = 1;    // px/frame (có thể chỉnh)

    public GameManager(Paddle paddle, Ball ball, Render renderer) {
        this.paddle = paddle;
        this.ball = ball;
        this.renderer = renderer;
        initBricks();

        positionBallOnPaddle();

    }

    private void initBricks() {
        for (int i = 0; i < 5; i++) {
            Brick brick = new NormalBrick(100 + i * 100, 100, 80, 30);
            brick.setHitPoints(1);
            bricks.add(brick);
        }
        Brick strongBrick = new StrongBrick(300, 150, 80, 30);
        strongBrick.setHitPoints(2);
        bricks.add(strongBrick);
    }

    // Căn bóng ngay trên và ở giữa paddle
    private void positionBallOnPaddle() {
        int ballX = paddle.getX() + (paddle.getWidth() - ball.getWidth()) / 2;
        int ballY = paddle.getY() - ball.getHeight() - BALL_PADDLE_GAP;
        ball.setX(ballX);
        ball.setY(ballY);
        // Khi đang READY, bóng đứng yên
        ball.setVelocityX(0);
        ball.setVelocityY(0);
        renderer.draw(ball);
        // Bắt đầu lăn sang phải từ giữa
        readyRollDir = 1;

    }

    // Cập nhật lăn bóng trên paddle khi READY
    private void animateBallOnPaddle() {
        // Giữ Y ngay trên paddle
        ball.setY(paddle.getY() - ball.getHeight() - BALL_PADDLE_GAP);

        // Tính biên trái/phải mà tâm trái của bóng được phép nằm
        int leftBound = paddle.getX();
        int rightBound = paddle.getX() + paddle.getWidth() - ball.getWidth();

        // Nếu paddle bị kéo mà bóng đang vượt biên, kẹp lại
        int nextX = ball.getX() + readyRollDir * readyRollSpeed;
        if (nextX <= leftBound) {
            nextX = leftBound;
            readyRollDir = 1; // đảo hướng sang phải
        } else if (nextX >= rightBound) {
            nextX = rightBound;
            readyRollDir = -1; // đảo hướng sang trái
        }
        ball.setX(nextX);

        renderer.draw(paddle);
        renderer.draw(ball);
    }

    // Đăng ký input, ủy quyền xử lý cho handleInput()
    public void setupMouseControl(Scene scene) {
        scene.setOnMouseMoved(event -> handleInput("mouseMove", event.getX(), event.getY()));
        scene.setOnMouseClicked(event -> handleInput("mouseClick", event.getX(), event.getY()));
    }

    // Phương thức theo thiết kế: xử lý input vào
    public void handleInput(String type, double x, double y) {
        if ("mouseMove".equals(type)) {
            if (gameState == GameState.RUNNING) {
                paddle.moveTo((int) x);
                renderer.draw(paddle);
            } else if (gameState == GameState.READY) {
                // Khi READY: paddle di chuyển, bóng dính theo paddle
                paddle.moveTo((int) x);
                renderer.draw(paddle);
                //positionBallOnPaddle();
            }
        } else if ("mouseClick".equals(type)) {
            if (gameState == GameState.READY) {
                startGame();
            }
        }
    }

    // Phương thức theo thiết kế: bắt đầu game
    public void startGame() {
        if (gameState != GameState.READY) return;
        gameState = GameState.RUNNING;
        ball.setVelocityX(1);
        ball.setVelocityY(-4);
        renderer.removeStatusText();
    }

    // Bắt đầu vòng lặp game trong GameManager
    public void startGameLoop() {
        if (gameLoop != null) return;
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Trong trạng thái READY: giữ bóng dính paddle mỗi frame (không chờ mouse move)
                if (gameState == GameState.READY) {
                    animateBallOnPaddle();
                    renderer.draw(paddle);
                    return;
                }
                updateGame();
            }
        };
        gameLoop.start();
    }

    public void stopGameLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
            gameLoop = null;
        }
    }

    // Phương thức theo thiết kế: cập nhật mỗi frame
    public void updateGame() {
        if (gameState != GameState.RUNNING) return;
        ball.update();
        // Kiểm tra va chạm
        checkCollisions();
        // Vẽ
        renderer.draw(ball);
    }

    // Phương thức theo thiết kế: kiểm tra và xử lý va chạm
    public void checkCollisions() {
        // Tường trái/phải
        if (ball.getX() <= 0) {
            ball.setX(0);
            ball.bounceX();
        } else if (ball.getX() + ball.getWidth() >= Render.WINDOW_WIDTH) {
            ball.setX(Render.WINDOW_WIDTH - ball.getWidth());
            ball.bounceX();
        }
        // Trần
        if (ball.getY() <= 0) {
            ball.setY(0);
            ball.bounceY();
        }

        // Paddle
        if (ball.checkCollision(paddle)) {
            ball.bounceOff(paddle);
        }

        // Bricks
        for (int i = 0; i < bricks.size(); i++) {
            Brick brick = bricks.get(i);
            if (ball.checkCollision(brick)) {
                brick.takeHit();
                ball.bounceOff(brick);
                if (brick.isDestroyed()) {
                    bricks.remove(i);
                    renderer.remove(brick);
                    score += 100;
                }
                break;
            }
        }

        // Rơi khỏi đáy -> game over
        if (ball.getY() > Render.WINDOW_HEIGHT) {
            lives -= 1;
            gameOver();
        }
    }

    // Phương thức theo thiết kế: kết thúc game
    public void gameOver() {
        gameState = GameState.GAME_OVER;
        renderer.showGameOver();
        stopGameLoop();
    }

    public void drawAll() {
        renderer.draw(paddle);
        renderer.draw(ball);
        for (Brick brick : bricks) {
            renderer.draw(brick);
        }
        // Nếu có PowerUp thì renderer.draw cho từng cái ở đây
    }

    // Getter tiện dụng nếu cần hiển thị lên UI
    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public GameState getGameState() {
        return gameState;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }
}