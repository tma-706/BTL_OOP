package org.arkanoid.arkanoid.myProject.System.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class InitControl {

    private final GameManager gm;

    public InitControl(GameManager gm) {
        this.gm = gm;
    }

    private void initPaddle() {
        gm.paddle = new Paddle(350, 650, 100, 20);
    }

    private void initBall() {
        gm.ball = new Ball(400, 600, 20, 20);
    }

    private void initRenderer() {
        gm.renderer = new Render();
    }

    public void init() {
        // Clear TOÀN BỘ lists game objects (quan trọng nhất!)
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();

        initPaddle();
        initBall();

        if (gm.renderer == null) {
            initRenderer();
        } else {
            gm.renderer.clearImages();
            gm.renderer.removeStatusText();
        }
        gm.renderer.initializeUI(gm);

        gm.score = 0;
        gm.lives = 3;
        gm.selectedLevelIdx = -1;
        gm.currentMap = 0;

        gm.nextLevelScreen = new NextLevelScreen(gm.renderer.gamePane);

        initBricks(gm.maps[gm.currentMap]);
        positionBallOnPaddle();
        CurrentState.setGameState(GameState.READY);
    }

    public void initBricks(String mapFile) {
        gm.bricks.clear();

        int brickWidth = 80;
        int brickHeight = 30;
        int startX = 50;
        int startY = 50;
        int gapX = 10;
        int gapY = 5;

        try (InputStream is = getClass().getResourceAsStream("/org/arkanoid/arkanoid/map/" + mapFile);
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            String line;
            int row = 0;
            while ((line = br.readLine()) != null) {
                for (int col = 0; col < line.length(); col++) {
                    char c = line.charAt(col);
                    Brick brick = null;

                    switch (c) {
                        case '1' -> {
                            brick = new NormalBrick(startX + col * (brickWidth + gapX),
                                    startY + row * (brickHeight + gapY),
                                    brickWidth, brickHeight);
                            brick.setHitPoints(1);
                        }
                        case '2' -> {
                            brick = new StrongBrick(startX + col * (brickWidth + gapX),
                                    startY + row * (brickHeight + gapY),
                                    brickWidth, brickHeight);
                            brick.setHitPoints(2);
                        }
                        case 'x' -> brick = new UnbreakableBrick(startX + col * (brickWidth + gapX),
                                startY + row * (brickHeight + gapY), brickWidth, brickHeight);
                        case '4' -> brick = new SuperStrongBrick(startX + col * (brickWidth + gapX),
                                startY + row * (brickHeight + gapY), brickWidth, brickHeight);
                    }

                    if (brick != null) gm.bricks.add(brick);
                }
                row++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void positionBallOnPaddle() {
        int ballX = gm.paddle.getX() + (gm.paddle.getWidth() - gm.ball.getWidth()) / 2;
        int ballY = gm.paddle.getY() - gm.ball.getHeight() - gm.BALL_PADDLE_GAP;
        gm.ball.setX(ballX);
        gm.ball.setY(ballY);
        gm.ball.setVelocityX(0);
        gm.ball.setVelocityY(0);
        gm.readyRollDir = 1;
    }

    // ✅ Thêm lại hàm animateBallOnPaddle() gốc
    public void animateBallOnPaddle() {
        // Giữ Y ngay trên paddle
        gm.ball.setY(gm.paddle.getY() - gm.ball.getHeight() - gm.BALL_PADDLE_GAP);

        // Tính biên trái/phải mà tâm trái của bóng được phép nằm
        int leftBound = gm.paddle.getX();
        int rightBound = gm.paddle.getX() + gm.paddle.getWidth() - gm.ball.getWidth();

        // Nếu paddle bị kéo mà bóng đang vượt biên, kẹp lại
        int nextX = gm.ball.getX() + gm.readyRollDir * gm.readyRollSpeed;
        if (nextX <= leftBound) {
            nextX = leftBound;
            gm.readyRollDir = 1; // đảo hướng sang phải
        } else if (nextX >= rightBound) {
            nextX = rightBound;
            gm.readyRollDir = -1; // đảo hướng sang trái
        }
        gm.ball.setX(nextX);
    }
}
