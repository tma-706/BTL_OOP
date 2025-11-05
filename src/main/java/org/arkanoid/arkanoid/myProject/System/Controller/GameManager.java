package org.arkanoid.arkanoid.myProject.System.Controller;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;
import org.arkanoid.arkanoid.myProject.System.InputHandler;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;
import org.arkanoid.arkanoid.myProject.System.StatesManager;
import org.arkanoid.arkanoid.myProject.View.Render;
import org.arkanoid.arkanoid.myProject.View.StatusBar;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GameManager extends StatesManager {

    private Paddle paddle;
    private Ball ball;
    private final List<Brick> bricks = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<PowerUp> activePowerUps = new ArrayList<>(); // danh sách powerup đang hiệu lực
    private Render renderer;
    private StatusBar statusBar;
    private final String[] maps = {"brick_1", "brick_2", "brick_3", "brick_4", "brick_5", "brick_6", "brick_7", "brick_8", "brick_9", "brick_10"};
    private int currentMap = 0;
    private int selectedLevelIdx = -1;

    private NextLevelScreen nextLevelScreen;
    private boolean isTransitioning = false;

    private int score = 0;
    private int lives = 3;

    // Khoảng cách giữa đáy bóng và mặt trên của paddle
    private static final int BALL_PADDLE_GAP = -1;
    // Tham số lăn bóng khi READY
    private int readyRollDir = 1;      // 1: sang phải, -1: sang trái
    private int readyRollSpeed = 1;    // px/frame (có thể chỉnh)
    // Tốc độ di chuyển paddle khi dùng bàn phím (px mỗi lần nhấn/giữ)
    private static final int KEYBOARD_MOVE_SPEED = 8;

    private void initPaddle() {
        this.paddle = new Paddle(350, 650, 100, 20);
    }

    private final void initBall() {
        this.ball = new Ball(400, 600, 20, 20);
    }

    private void initRenderer() {
        this.renderer = new Render();
    }

    public Render getRenderer() {
        return renderer;
    }

    @Override
    public final void init() {
        initPaddle();
        initBall();

        // Nếu đã có renderer (đã gắn vào gameplayScene), KHÔNG tạo mới để tránh lệch scene root
        if (renderer == null) {
            initRenderer();
        } else {
            // clear toàn bộ hình + overlay cũ
            renderer.clearImages();
            renderer.removeStatusText();
        }
        renderer.initializeUI(this);

        // Reset trạng thái gameplay khi restart/retry
        score = 0;
        lives = 3;
        selectedLevelIdx = -1;
        currentMap = 0;

        nextLevelScreen = new NextLevelScreen(renderer.gamePane);

        initBricks(maps[currentMap]); // load map đầu tiên
        positionBallOnPaddle();
        CurrentState.setGameState(GameState.READY);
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
                    } else if (c == 'x') {
                        brick = new UnbreakableBrick(startX + col * (brickWidth + gapX), startY + row * (brickHeight + gapY),
                                brickWidth, brickHeight);
                    } else if (c == '4') {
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
    }

    // Di chuyển paddle theo dx pixel (dương: phải, âm: trái)
    // moveTo() nhận "tọa độ mục tiêu" (như vị trí chuột), nên ta chuyển từ mép trái -> tâm để giữ đúng hành vi
    private void movePaddleBy(int dx) {
        int currentCenterX = paddle.getX() + paddle.getWidth() / 2;
        int targetCenterX = currentCenterX + dx;

        // Giới hạn trong biên game để tránh lọt màn hình
        int halfW = paddle.getWidth() / 2;
        targetCenterX = Math.max(halfW, Math.min(Render.GAME_WIDTH - halfW, targetCenterX));

        paddle.moveTo(targetCenterX);
    }

    @Override
    public void handleInput() {
        GameState state = CurrentState.getGameState();
        boolean isReady = (state == GameState.READY);
        boolean isRunning = (state == GameState.RUNNING);

        // Chỉ xử lý input khi READY hoặc RUNNING
        if (!(isReady || isRunning)) return;

        // 1) Chuột di chuyển: kéo paddle (ưu tiên cao nhất)
        if (InputHandler.getInstance().isMouseMoved()) {
            paddle.moveTo((int) InputHandler.getInstance().getMouseX());
        }
        // 2) (READY) Click chuột để bắt đầu
        else if (isReady && InputHandler.getInstance().isMousePressed()) {
            startGameplay();
        }
        // 3) Bàn phím: ESC, di chuyển trái/phải, (READY) phím bắn
        else if (InputHandler.getInstance().isAnyKeyPressed()) {
            switch (InputHandler.getInstance().getLastPressedKey()) {
//                case ESCAPE:
//                    CurrentState.setGameState(GameState.MENU);
//                    break;
                case LEFT:
                case A:
                    movePaddleBy(-KEYBOARD_MOVE_SPEED);
                    break;
                case RIGHT:
                case D:
                    movePaddleBy(KEYBOARD_MOVE_SPEED);
                    break;
                case SPACE:
                case ENTER:
                case W:
                case UP:
                    if (isReady) startGameplay();
                    break;
                default:
                    break;
            }
        }

    }

    // Phương thức theo thiết kế: bắt đầu game
    public void startGameplay() {
        if (CurrentState.getGameState() != GameState.READY) return;
        CurrentState.setGameState(GameState.RUNNING);
        ball.setSpeed(5);
        ball.setVelocityX(ball.getSpeed());
        ball.setVelocityY(-2);
        renderer.removeStatusText();
    }

    // Phương thức theo thiết kế: cập nhật mỗi frame
    @Override
    public void update() {
        if (CurrentState.getGameState() != GameState.RUNNING) return;
        ball.update();

        // updateGameWorld powerups rơi xuống
        for (int i = 0; i < powerUps.size(); i++) {
            PowerUp pu = powerUps.get(i);
            pu.update(); // cho rơi xuống tốc độ 2px/frame

            // check va chạm với paddle
            if (paddle.checkCollision(pu)) {
                playTickPowerUpSfx();
                applyPowerUpEffect(paddle);

                if (pu instanceof ExpandPaddlePowerUp) {
                    boolean expandAlreadyActive = activePowerUps.stream()
                            .anyMatch(p -> p instanceof ExpandPaddlePowerUp);
                    if (expandAlreadyActive) {
                        powerUps.remove(i);
                        renderer.remove(pu);
                        i--;
                        continue;
                    } else {
                        pu.activate(paddle);// áp hiệu ứng lên paddle
                    }
                } else if (pu instanceof FastBallPowerUp) {
                    pu.activate(ball);     // tác động lên Ball
                } else if (pu instanceof LaserPowerUp) {
                    pu.activate(paddle);   // tác động lên paddle để bắn
                } else if (pu instanceof FastBallPowerUp) {
                    pu.activate(ball);     // tác động lên Ball
                } else if (pu instanceof LaserPowerUp) {
                    pu.activate(paddle);   // tác động lên paddle để bắn
                }
                // thêm vào danh sách đang active
                activePowerUps.add(pu);

                powerUps.remove(i);
                renderer.remove(pu);
                i--; // tránh skip phần tử

                if (statusBar != null) {
                    statusBar.onPowerUpActivated(pu);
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
            } else if (pu instanceof LaserPowerUp laser) {
                pu.tick(paddle);
                bullets.addAll(laser.getBullets());
                laser.clearBullets();
            }
            if (!pu.isActive()) {
                if (statusBar != null) {
                    statusBar.onPowerUpDeactivated(pu);
                }
                activePowerUps.remove(i);
                i--;
            }
        }

        // Kiểm tra va chạm
        checkCollisions();
    }

    // Phương thức theo thiết kế: kiểm tra và xử lý va chạm
    public void checkCollisions() {
        // Tường trái/phải
        if (ball.getX() <= 0) {
            ball.setX(0);
            ball.bounceX();
        } else if (ball.getX() + ball.getWidth() >= Render.GAME_WIDTH) {
            ball.setX(Render.GAME_WIDTH - ball.getWidth());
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

                // chỉ remove nếu brick có thể vỡ
                if (!(brick instanceof UnbreakableBrick)) {
                    if (brick.isDestroyed()) {
                        bricks.remove(i);
                        renderer.remove(brick);
                        //sound nổ
                        playExplodeSfx();
                        // hiệu ứng nổ
                        applyExploisonEffect(brick);
                        score += 100;
                        //spawn random xác suất 0.1 cho power up nếu gạch vỡ
                        if (Math.random() < 0.5) {
                            PowerUp pu;
                            double r = Math.random();
                            if (r < 0.2) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("FastBallPowerUp");
                            } else if (r < 0.6) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("ExpandPaddlePowerUp");
                            } else {
                                pu = (PowerUp) GameObjectFactory.createGameObject("LaserPowerUp");
                            }
                            pu.setX(brick.getX());
                            pu.setY(brick.getY());
                            powerUps.add(pu);
                        }
                    }
                }
                break;
            }
        }

        // Bullet - Brick collision
        for (Bullet bullet : new ArrayList<>(bullets)) {
            bullet.update();

            boolean hitBrick = false;
            for (Brick brick : new ArrayList<>(bricks)) {
                if (bullet.checkCollision(brick)) {
                    brick.takeHit();
                    bullets.remove(bullet);
                    renderer.remove(bullet);
                    hitBrick = true;
                    if (brick instanceof UnbreakableBrick) {
                        renderer.applyEffectOn(brick, "unbreakable_effect.png", 64, 45, 6);
                    }
                    if (!(brick instanceof UnbreakableBrick) && brick.isDestroyed()) {
                        // âm thanh và hiệu ứng nổ
                        playExplodeSfx();
                        applyExploisonEffect(brick);

                        renderer.remove(brick);
                        bricks.remove(brick);
                        score += 100;
                    }
                    break;
                }
            }

            if (!hitBrick && bullet.isOutOfScreen()) {
                bullets.remove(bullet);
                renderer.remove(bullet);
            }
        }

        if (ball.getY() > Render.GAME_HEIGHT) {
            MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/ball_out.mp3", 1);
            lives--;
            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (int i = 0; i < activePowerUps.size(); i++) {
                PowerUp pu = activePowerUps.get(i);
                pu.deactivate(); // gọi deactivate để reset hiệu ứng
                if (statusBar != null) {
                    statusBar.onPowerUpDeactivated(pu); // xóa khỏi UI
                }
            }
            activePowerUps.clear(); // xóa danh sách
            powerUps.clear();
            // XÓA HẾT ĐẠN LASER
            bullets.clear();
            renderer.clearImages();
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
            for (Brick b : bricks) {
                renderer.remove(b);
            }
            bullets.clear();
            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (int i = 0; i < activePowerUps.size(); i++) {
                PowerUp pu = activePowerUps.get(i);
                pu.deactivate(); // gọi deactivate để reset hiệu ứng
                if (statusBar != null) {
                    statusBar.onPowerUpDeactivated(pu); // xóa khỏi UI
                }
            }
            activePowerUps.clear();
            powerUps.clear();
            renderer.clearImages();
            nextMap();

        }
    }

    // API: khởi chạy level từ màn chọn level với độ khó
    public void startLevel(String mapFile, double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        // nếu mapFile nằm trong danh sách mặc định, lưu idx để chấm sao/unlock
        for (int i = 0; i < maps.length; i++) {
            if (maps[i].equals(mapFile)) {
                selectedLevelIdx = i;
                break;
            }
        }
        // map
        initBricks(mapFile);

        // paddle
        int newWidth = (int) Math.max(40, Math.round(paddle.getWidth() * paddleWidthMul));
        paddle.setWidth(newWidth);

        // ball
        ball.setSpeed((int) Math.max(1, Math.round(ball.getSpeed() * ballSpeedMul)));

        // scale HP gạch
        for (Brick b : new java.util.ArrayList<>(bricks)) {
            int hp = Math.max(1, (int) Math.round(b.getHitPoints() * brickHpMul));
            b.setHitPoints(hp);
        }

        positionBallOnPaddle();
        drawAll();
        CurrentState.setGameState(GameState.READY);
    }

    private void nextMap() {
        if (isTransitioning) return;
        isTransitioning = true;

        // Nếu chơi theo chọn level, đừng auto next map. Có thể chấm sao và mở khóa rồi quay về Level Select.
        if (selectedLevelIdx >= 0) {
            // ví dụ chấm 3 sao tạm thời
            // TODO: tính sao theo điểm/số mạng
            new LevelProgress().onLevelCleared(selectedLevelIdx, 3);
            // show win overlay hoặc quay về Level Select
            showCompleteScreen();
            return;
        }

        currentMap++;
        // cho quay ngược lại ván 1 nếu chạy hết 10 map ở dưới
        // currentMap = (currentMap + 1) % 10 + 1;
        if (currentMap >= maps.length) {
            // Hết map -> game win
            showCompleteScreen();
            return;
        }
        // load map tiếp theo
        initBricks(maps[currentMap]);
        positionBallOnPaddle();
        drawAll();
        CurrentState.setGameState(GameState.READY);
        showNextLevelScreen();
    }

    // HIỆN "COMPLETE!" → YOU WIN
    private void showCompleteScreen() {
        playLevelCompletedSfx();

        nextLevelScreen.show("COMPLETE!", new Runnable() {
            @Override
            public void run() {
                renderer.showGameWin();
                isTransitioning = false;
            }
        });
    }

    // HIỆN "LEVEL X" → LOAD MAP MỚI
    private void showNextLevelScreen() {
        playLevelCompletedSfx();

        nextLevelScreen.show("LEVEL " + (currentMap + 1), () -> {
            initBricks(maps[currentMap]);
            positionBallOnPaddle();
            CurrentState.setGameState(GameState.READY);
            isTransitioning = false;
        });
    }

    // Phương thức theo thiết kế: kết thúc game
    public void gameOver() {
        playGameOverSfx();
        CurrentState.setGameState(GameState.GAME_OVER);
        renderer.showGameOver();
    }

    public void drawAll() {
        if (isTransitioning) {
            return;
        }
//        renderer.clearImages();
        renderer.drawImage(paddle);
        renderer.drawImage(ball);
        for (Brick brick : bricks) renderer.drawImage(brick);
        for (PowerUp pu : powerUps) renderer.drawImage(pu);
        for (Bullet bl : bullets) renderer.drawImage(bl);

    }

    public void playExplodeSfx() {
        MusicService.getInstance()
                .playSfx("org/arkanoid/arkanoid/Sound/boom.wav", 0.5);
    }

    public void playLevelCompletedSfx() {
        MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/level_complete.mp3", 1);
    }

    public void playTickPowerUpSfx() {
        MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/tick_powerUp.mp3", 1);
    }

    public void applyExploisonEffect(Brick brick) {
        renderer.applyEffectOn(brick, "boom.png", 64, 64, 6);
    }

    public void applyPowerUpEffect(Paddle paddle) {
        renderer.applyEffectOn(paddle, "PowerUpEffect.png", 64, 64, 5);
    }

    public void playGameOverSfx() {
        MusicService.getInstance().playSfx("/org/arkanoid/arkanoid/Sound/gameOver.mp3", 1);
    }

    // Getter tiện dụng nếu cần hiển thị lên UI
    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public int getCurrentLevelNumber() {
        if (selectedLevelIdx >= 0) {
            return selectedLevelIdx + 1; // vì mảng bắt đầu từ 0
        } else {
            return currentMap + 1;
        }
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    // Setter UI
    public void setUI(StatusBar statusBar) {
        this.statusBar = statusBar;
    }

    @Override
    public void dispose() {
    }
}
