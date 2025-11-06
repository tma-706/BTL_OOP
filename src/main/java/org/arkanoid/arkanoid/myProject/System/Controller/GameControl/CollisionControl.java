package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.ArrayList;

public class CollisionControl {

    private final GameManager gm;

    public CollisionControl(GameManager gm) {
        this.gm = gm;
    }

    public void checkCollisions() {
        // Tường trái/phải
        if (gm.ball.getX() <= 0) {
            gm.ball.setX(0);
            gm.ball.bounceX();
        } else if (gm.ball.getX() + gm.ball.getWidth() >= Render.GAME_WIDTH) {
            gm.ball.setX(Render.GAME_WIDTH - gm.ball.getWidth());
            gm.ball.bounceX();
        }
        // Trần
        if (gm.ball.getY() <= 0) {
            gm.ball.setY(0);
            gm.ball.bounceY();
        }

        // Paddle
        if (gm.ball.checkCollision(gm.paddle)) {
            gm.ball.bounceOff(gm.paddle);
        }

        // Bricks - bóng va chạm
        for (int i = 0; i < gm.bricks.size(); i++) {
            Brick brick = gm.bricks.get(i);
            if (gm.ball.checkCollision(brick)) {
                brick.takeHit();
                gm.ball.bounceOff(brick);

                if (!(brick instanceof UnbreakableBrick)) {
                    if (brick.isDestroyed()) {
                        gm.bricks.remove(i);
                        if (gm.renderer != null) gm.renderer.remove(brick);
                        // sound nổ
                        new GameplayControl(gm).playExplodeSfx();
                        // hiệu ứng nổ
                        new GameplayControl(gm).applyExploisonEffect(brick);
                        gm.score += 100;
                        // spawn random xác suất 0.1 (gốc có 0.5; giữ 0.5 vì file gốc)
                        if (Math.random() < 0.5) {
                            PowerUp pu = null;
                            double r = Math.random();
                            if (r < 0.33) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("FastBallPowerUp");
                            } else if (r < 0.66) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("ExpandPaddlePowerUp");
                            } else {
                                pu = (PowerUp) GameObjectFactory.createGameObject("LaserPowerUp");
                            }
                            pu.setX(brick.getX());
                            pu.setY(brick.getY());
                            gm.powerUps.add(pu);
                        }
                    }
                }
                break;
            }
        }

        // Bullet - Brick collision
        for (Bullet bullet : new ArrayList<>(gm.bullets)) {
            bullet.update();

            boolean hitBrick = false;
            for (Brick brick : new ArrayList<>(gm.bricks)) {
                if (bullet.checkCollision(brick)) {
                    brick.takeHit();
                    gm.bullets.remove(bullet);
                    if (gm.renderer != null) gm.renderer.remove(bullet);
                    hitBrick = true;
                    if (brick instanceof UnbreakableBrick) {
                        if (gm.renderer != null)
                            gm.renderer.applyEffectOn(brick, "unbreakable_effect.png", 64, 45, 6);
                    }
                    if (!(brick instanceof UnbreakableBrick) && brick.isDestroyed()) {
                        new GameplayControl(gm).playExplodeSfx();
                        new GameplayControl(gm).applyExploisonEffect(brick);

                        if (gm.renderer != null) gm.renderer.remove(brick);
                        gm.bricks.remove(brick);
                        gm.score += 100;
                    }
                    break;
                }
            }

            if (!hitBrick && bullet.isOutOfScreen()) {
                gm.bullets.remove(bullet);
                if (gm.renderer != null) gm.renderer.remove(bullet);
            }
        }

        // Ball out of bottom
        if (gm.ball.getY() > Render.GAME_HEIGHT) {
            MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/ball_out.mp3", 1);
            gm.lives--;
            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (int i = 0; i < gm.activePowerUps.size(); i++) {
                PowerUp pu = gm.activePowerUps.get(i);
                pu.deactivate(); // gọi deactivate để reset hiệu ứng
                if (gm.statusBar != null) {
                    gm.statusBar.onPowerUpDeactivated(pu);
                }
            }
            gm.activePowerUps.clear();
            gm.powerUps.clear();
            // XÓA HẾT ĐẠN LASER
            gm.bullets.clear();
            if (gm.renderer != null) {
                gm.renderer.clearImages();
            }
            if (gm.lives > 0) {
                // reset bóng + paddle
                new InitControl(gm).positionBallOnPaddle();
                CurrentState.setGameState(GameState.READY);
            } else {
                gm.gameOver();
            }
        }

        // Kiểm tra còn lại toàn UnbreakableBrick
        boolean hasBreakable = false;
        for (Brick b : gm.bricks) {
            if (!(b instanceof UnbreakableBrick)) {
                hasBreakable = true;
                break;
            }
        }
        if (!hasBreakable) {
            for (Brick b : gm.bricks) {
                if (gm.renderer != null) {
                    gm.renderer.remove(b);
                }
            }
            gm.bullets.clear();
            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (int i = 0; i < gm.activePowerUps.size(); i++) {
                PowerUp pu = gm.activePowerUps.get(i);
                pu.deactivate();
                if (gm.statusBar != null) {
                    gm.statusBar.onPowerUpDeactivated(pu);
                }
            }
            gm.activePowerUps.clear();
            gm.powerUps.clear();
            if (gm.renderer != null) {
                gm.renderer.clearImages();
            }
            // next map
            gm.nextMap();
        }
    }
}
