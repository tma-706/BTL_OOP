package org.arkanoid.arkanoid.myProject.System.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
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
        gm.setPaddle(new Paddle(350, 650, 100, 20));
    }

    private void initBall() {
        gm.setBall(new Ball(400, 600, 20, 20));
    }

    private void initRenderer() {
        gm.setRenderer(new Render());
    }

    public void init() {
        // Clear TOÀN BỘ lists game objects (quan trọng nhất!)
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();

        initPaddle();
        initBall();

        if (gm.getRenderer() == null) {
            initRenderer();
        } else {
            gm.getRenderer().clearImages();
            gm.getRenderer().removeStatusText();
        }

        gm.getRenderer().initializeUI(gm);

        gm.setScore(0);
        gm.setLives(3);
        gm.setSelectedLevelIdx(-1);
        gm.setCurrentMap(0);

        gm.setNextLevelScreen(new NextLevelScreen(gm.getRenderer().gamePane));

        initBricks(gm.getMaps()[gm.getCurrentMap()]);
        positionBallOnPaddle();
        CurrentState.setGameState(GameState.READY);
    }

    public void initBricks(String mapFile) {
        gm.getBricks().clear();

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
                            brick = new NormalBrick(
                                    startX + col * (brickWidth + gapX),
                                    startY + row * (brickHeight + gapY),
                                    brickWidth, brickHeight
                            );
                            brick.setHitPoints(1);
                        }
                        case '2' -> {
                            brick = new StrongBrick(
                                    startX + col * (brickWidth + gapX),
                                    startY + row * (brickHeight + gapY),
                                    brickWidth, brickHeight
                            );
                            brick.setHitPoints(2);
                        }
                        case 'x' -> brick = new UnbreakableBrick(
                                startX + col * (brickWidth + gapX),
                                startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight
                        );
                        case '4' -> brick = new SuperStrongBrick(
                                startX + col * (brickWidth + gapX),
                                startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight
                        );
                    }

                    if (brick != null) {
                        gm.getBricks().add(brick);
                    }
                }
                row++;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void positionBallOnPaddle() {
        int ballX = gm.getPaddle().getX() +
                (gm.getPaddle().getWidth() - gm.getBall().getWidth()) / 2;

        int ballY = gm.getPaddle().getY() -
                gm.getBall().getHeight() - GameManager.BALL_PADDLE_GAP;

        gm.getBall().setX(ballX);
        gm.getBall().setY(ballY);
        gm.getBall().setVelocityX(0);
        gm.getBall().setVelocityY(0);
        gm.setReadyRollDir(1);
    }

    public void animateBallOnPaddle() {
        gm.getBall().setY(
                gm.getPaddle().getY() -
                        gm.getBall().getHeight() -
                        GameManager.BALL_PADDLE_GAP
        );

        int leftBound = gm.getPaddle().getX();
        int rightBound = gm.getPaddle().getX() + gm.getPaddle().getWidth() - gm.getBall().getWidth();

        int nextX = gm.getBall().getX() + gm.getReadyRollDir() * gm.getReadyRollSpeed();

        if (nextX <= leftBound) {
            nextX = leftBound;
            gm.setReadyRollDir(1); // đảo hướng sang phải
        } else if (nextX >= rightBound) {
            nextX = rightBound;
            gm.setReadyRollDir(-1); // đảo hướng sang trái
        }

        gm.getBall().setX(nextX);
    }
}
