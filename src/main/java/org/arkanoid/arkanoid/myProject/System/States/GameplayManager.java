package org.arkanoid.arkanoid.myProject.System.States;

import javafx.animation.AnimationTimer;
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
import org.arkanoid.arkanoid.myProject.GameRunner.Main;
import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.InputHandler;
import org.arkanoid.arkanoid.myProject.System.StatesManager;
import org.arkanoid.arkanoid.myProject.View.GameplayRenderer;

import java.io.*;
import org.arkanoid.arkanoid.myProject.Models.Ball;
import org.arkanoid.arkanoid.myProject.Models.Brick;
import org.arkanoid.arkanoid.myProject.Models.NormalBrick;
import org.arkanoid.arkanoid.myProject.Models.Paddle;
import org.arkanoid.arkanoid.myProject.Models.PowerUp;
import org.arkanoid.arkanoid.myProject.Models.StrongBrick;

=======
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.View.Render;
import org.arkanoid.arkanoid.myProject.View.UI;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
import java.util.ArrayList;
import java.util.List;

public class GameplayManager extends StatesManager {

    private Paddle paddle;
    private Ball ball;
    private final List<Brick> bricks = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<PowerUp> activePowerUps = new ArrayList<>(); // danh sách powerup đang hiệu lực
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
    private GameplayRenderer renderer;
=======
    private final Render renderer;
    private  UI ui;
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
    private final String[] maps = {"brick_1", "brick_2", "brick_3", "brick_4", "brick_5", "brick_6", "brick_7", "brick_8", "brick_9", "brick_10"};
    private int currentMap = 0;

    private int score = 0;
    private int lives = 3;

    // Khoảng cách giữa đáy bóng và mặt trên của paddle
    private static final int BALL_PADDLE_GAP = -1;

    // Tham số lăn bóng khi READY
    private int readyRollDir = 1;      // 1: sang phải, -1: sang trái
    private int readyRollSpeed = 1;    // px/frame (có thể chỉnh)

    private void initPaddle () {
        this.paddle = new Paddle(350, 650, 100, 20);
    }

    private final void initBall () {
        this.ball = new Ball(400, 600, 20, 20);
    }

    private void initRenderer () {
        this.renderer = new GameplayRenderer();
    }

    public GameplayRenderer getRenderer(){
        return renderer;
    }

    @Override
    public final void init() {
        initPaddle();
        initBall();
        initRenderer();

        initBricks(maps[currentMap]); // load map đầu tiên
        positionBallOnPaddle();
        animateBallOnPaddle();
        renderer.draw(paddle);
    }

    private void initBricks(String mapFile) {
        bricks.clear();

        int brickWidth = 80;
        int brickHeight = 30;
        int startX = 50;
        int startY = 50;

        int gapX = 10;  // khoảng cách ngang giữa các brick
        int gapY = 5;   // khoảng cách dọc giữa các brick

        try (InputStream is = getClass().getResourceAsStream("/org/arkanoid/arkanoid/map/" + mapFile);
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            String line;
            int row = 0;
            while ((line = br.readLine()) != null) {
                for (int col = 0; col < line.length(); col++) {
                    char c = line.charAt(col);
                    Brick brick = null;

                    if (c == '1') {
                        brick = new NormalBrick(startX + col * (brickWidth + gapX), startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight);
                        brick.setHitPoints(1);
                    }
                    if (c == '2') {
                        brick = new StrongBrick(startX + col * (brickWidth + gapX), startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight);
                        brick.setHitPoints(2);
                    }
                    else if (c == 'x') {
                        brick = new UnbreakableBrick(startX + col * (brickWidth + gapX), startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight);
                    }
                    else if (c == '4') {
                        brick = new SuperStrongBrick(startX + col * (brickWidth + gapX), startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight);
                    }
                    if (brick != null) {
                        bricks.add(brick);
                    }
                }
                row++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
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
//        renderer.draw(ball);
        // Bắt đầu lăn sang phải từ giữa
        readyRollDir = 1;
    }

    // Cập nhật lăn bóng trên paddle khi READY
    public void animateBallOnPaddle() {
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

//        renderer.draw(paddle);
//        renderer.draw(ball);
    }


<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java

    @Override
    public void handleInput () {
        switch (CurrentState.getGameState()) {

            //check and handle mouse move
            case RUNNING :
                if (InputHandler.getInstance().isMouseMoved() && CurrentState.getGameState() == GameState.RUNNING) {
                  paddle.moveTo((int) InputHandler.getInstance().getMouseX());
                  renderer.draw(paddle);
        }
                //check if there are any key pressed
                else if (InputHandler.getInstance().isAnyKeyPressed() && CurrentState.getGameState() == GameState.RUNNING) {
          switch (InputHandler.getInstance().getLastPressedKey()) {
            case ESCAPE:
              CurrentState.setGameState(GameState.MENU);
          }
                }
                break;
            case READY :

                //check and handle mouse move
                if (InputHandler.getInstance().isMouseMoved() && CurrentState.getGameState() == GameState.READY) {
                    paddle.moveTo((int) InputHandler.getInstance().getMouseX());
                    renderer.draw(paddle);
                }

                //check and handle mouse click
                else if (InputHandler.getInstance().isMousePressed() && CurrentState.getGameState() == GameState.READY){
                    startGameplay();
                }

                //check if there are any key pressed
                else if (InputHandler.getInstance().isAnyKeyPressed() && CurrentState.getGameState() == GameState.READY) {
          switch (InputHandler.getInstance().getLastPressedKey()) {
            case ESCAPE:
              CurrentState.setGameState(GameState.MENU);
          }
        }
                break;
=======
    // Phương thức theo thiết kế: xử lý input vào
    public void handleInput(String type, double x, double y) {
        if ("mouseMove".equals(type)) {
            if (gameState == GameState.RUNNING) {
                paddle.moveTo((int) x);
//                renderer.draw(paddle);
            } else if (gameState == GameState.READY) {
                // Khi READY: paddle di chuyển, bóng dính theo paddle
                paddle.moveTo((int) x);
//                renderer.draw(paddle);
                //positionBallOnPaddle();
            }
        } else if ("mouseClick".equals(type)) {
            if (gameState == GameState.READY) {
                startGame();
            }
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
        }
    }

    // Phương thức theo thiết kế: bắt đầu game
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
    public void startGameplay() {
        if (CurrentState.getGameState() != GameState.READY) return;
        CurrentState.setGameState(GameState.RUNNING);
        ball.setSpeed(2);
=======
    public void startGame() {
        if (gameState != GameState.READY) return;
        gameState = GameState.RUNNING;
        ball.setSpeed(4);
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
        ball.setVelocityX(ball.getSpeed());
        ball.setVelocityY(-4);
        renderer.removeStatusText();
    }

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
=======
    // Bắt đầu vòng lặp game trong GameManager
    public void startGameLoop() {
        if (gameLoop != null) return;
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Trong trạng thái READY: giữ bóng dính paddle mỗi frame (không chờ mouse move)
                if (gameState == GameState.READY) {
                    animateBallOnPaddle();
//                    renderer.draw(paddle);
                    return;
                }
                updateGame();
                drawAll();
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
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java

    // Phương thức theo thiết kế: cập nhật mỗi frame
    @Override
    public void update() {
        if (CurrentState.getGameState() != GameState.RUNNING) return;
        ball.update();

        // updateGameWorld powerups rơi xuống
        for (int i = 0; i < powerUps.size(); i++) {
            PowerUp pu = powerUps.get(i);
            pu.update(); // cho rơi xuống tốc độ 2px/frame
//            renderer.draw(pu);

            // check va chạm với paddle
            if (paddle.checkCollision(pu)) {
                if (pu instanceof ExpandPaddlePowerUp) {
                    pu.activate(paddle); // áp hiệu ứng lên paddle
                }
                else if (pu instanceof FastBallPowerUp) {
                    pu.activate(ball);     // tác động lên Ball
                }
                // thêm vào danh sách đang active
                activePowerUps.add(pu);

                powerUps.remove(i);
                renderer.remove(pu);
                i--; // tránh skip phần tử

                if (ui != null) {
                    ui.onPowerUpActivated(pu);
                }
            }
        }

        // tick các powerUp đang active
        for (int i = 0; i < activePowerUps.size(); i++) {
            PowerUp pu = activePowerUps.get(i);
            if (pu instanceof ExpandPaddlePowerUp) {
                pu.tick(paddle);
            } else if (pu instanceof FastBallPowerUp) {
                pu.tick(ball);
            }
            if (!pu.isActive()) {
                if (ui != null) {
                    ui.onPowerUpDeactivated(pu);
                }
                activePowerUps.remove(i);
                i--;
            }
        }

        // Kiểm tra va chạm
        checkCollisions();
        // Vẽ
//        renderer.draw(ball);
    }

    // Phương thức theo thiết kế: kiểm tra và xử lý va chạm
    public void checkCollisions() {
        // Tường trái/phải
        if (ball.getX() <= 0) {
            ball.setX(0);
            ball.bounceX();
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
        } else if (ball.getX() + ball.getWidth() >= GameplayRenderer.WINDOW_WIDTH) {
            ball.setX(GameplayRenderer.WINDOW_WIDTH - ball.getWidth());
=======
        } else if (ball.getX() + ball.getWidth() >= Render.GAME_WIDTH) {
            ball.setX(Render.GAME_WIDTH - ball.getWidth());
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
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

                //(dùng nếu ko tìm thấy asset gạch vỡ, cái này đổi object) nếu ko dùng thì xóa nhé
                // Đập lần đầu: chuyển StrongBrick thành NormalBrick
//                if (brick instanceof StrongBrick && brick.getHitPoints() == 1) {
//                    Brick normal = new NormalBrick(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
//                    normal.setHitPoints(1);
//
//                    // Thay trong list bricks
//                    bricks.set(i, normal);
//
//                    renderer.remove(brick);   // xoá hình cũ
//                    renderer.draw(normal);    // vẽ hình mới
//                }

                // chỉ remove nếu brick có thể vỡ
                if (!(brick instanceof UnbreakableBrick)) {
                    if (brick.isDestroyed()) {
                        bricks.remove(i);
                        renderer.remove(brick);
                        score += 100;
                        //spawn random xác suất 0.1 cho power up nếu gạch vỡ
                        if (Math.random() < 0.1) {
                            PowerUp pu;
                            if (Math.random() < 0.5) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("FastBallPowerUp");
                            } else {
                                pu = (PowerUp) GameObjectFactory.createGameObject("ExpandPaddlePowerUp");
                            }
                            pu.setX(brick.getX());
                            pu.setY(brick.getY());
                            powerUps.add(pu);
//                            renderer.draw(pu); //vẽ powerup
                        }
                    } //chỗ duới là nếu tìm được asset gạch vỡ thì dùng vì đây là đổi màu gạch th, ko đổi object
//                    else {
//                        javafx.scene.shape.Shape shape = renderer.getShape(brick);
//                        if (brick instanceof StrongBrick strong && strong.getHitPoints() == 1) {
//                            // StrongBrick còn 1 máu -> xanh lá
//                            if (shape != null) shape.setFill(javafx.scene.paint.Color.GREEN);
//                        }
//                        else if (brick instanceof SuperStrongBrick superB) {
//                            if (superB.getHitPoints() == 3) {
//                                // còn 3 máu vẫn xanh biển (tím)
//                                if (shape != null) shape.setFill(javafx.scene.paint.Color.PURPLE);
//                            }
//                            else if (superB.getHitPoints() == 2) {
//                                // còn 2 máu -> cam/vàng như StrongBrick
//                                if (shape != null) shape.setFill(javafx.scene.paint.Color.ORANGE);
//                            }
//                            else if (superB.getHitPoints() == 1) {
//                                // còn 1 máu -> xanh lá như NormalBrick
//                                if (shape != null) shape.setFill(javafx.scene.paint.Color.GREEN);
//                            }
//                        }
//                    }
                }
                break;
            }
        }

        // Rơi khỏi đáy
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
        if (ball.getY() > GameplayRenderer.WINDOW_HEIGHT) {
=======
        if (ball.getY() > Render.GAME_HEIGHT) {
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
            lives--;
            if (lives > 0) {
                // reset bóng + paddle
                positionBallOnPaddle();
                CurrentState.setGameState(GameState.READY);
            } else {
                gameOver();
            }
        }

        // Kiểm tra còn lại toàn UnbreakableBrick
        boolean hasBreakable = false;
        for (Brick b : bricks) {
            if (!(b instanceof UnbreakableBrick)) {
                hasBreakable = true;
                break;
            }
        }
        if (!hasBreakable) {
            for(Brick b : bricks) {
                    renderer.remove(b);
            }
            nextMap();
        }
    }

    private void nextMap() {
        currentMap++;
        // cho quay ngược lại ván 1 nếu chạy hết 10 map ở dưới
        // currentMap = (currentMap + 1) % 10 + 1;
        if (currentMap >= maps.length) {
            // Hết map -> game win
            renderer.showGameWin();
            return;
        }
        // load map tiếp theo
        initBricks(maps[currentMap]);
        positionBallOnPaddle();
<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
        render();
        CurrentState.setGameState(GameState.READY);
=======
//        drawAll();
        gameState = GameState.READY;
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
    }

    // Phương thức theo thiết kế: kết thúc game
    public void gameOver() {
        CurrentState.setGameState(GameState.GAME_OVER);
        renderer.showGameOver();
    }

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
    public void render() {
        renderer.draw(paddle);
        renderer.draw(ball);
        for (Brick brick : bricks) {
            renderer.draw(brick);
        }
        // Nếu có PowerUp thì renderer.draw cho từng cái ở đây
=======
    public void drawAll() {
        // DRAW IMAGES
        renderer.clearImages();
        renderer.drawImage(paddle);
        renderer.drawImage(ball);
        for (Brick brick : bricks) renderer.drawImage(brick);
        for (PowerUp pu : powerUps) renderer.drawImage(pu);

        // DRAW UI
    //        scoreText.setText("Score: " + score);
    //        livesText.setText("Lives: " + lives);
    //        messageText.setText(state.equals("READY") ? "Click to start" : "");
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
    }


    // Getter tiện dụng nếu cần hiển thị lên UI
    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
=======
    public int getCurrentMap() {
        return currentMap;
    }

    public GameState getGameState() {
        return gameState;
    }

>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/System/States/GameplayManager.java
    @Override
    public void dispose() {}
=======
    // Setter UI
    public void setUI(UI ui) {
        this.ui = ui;
    }


>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/Controller/GameManager.java
}
