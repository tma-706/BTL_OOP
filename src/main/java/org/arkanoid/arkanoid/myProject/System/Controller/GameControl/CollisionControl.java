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

        // === Tường trái/phải ===
        if (gm.getBall().getX() <= 0) {
            gm.getBall().setX(0);
            gm.getBall().bounceX();
        }
        else if (gm.getBall().getX() + gm.getBall().getWidth() >= Render.GAME_WIDTH) {
            gm.getBall().setX(Render.GAME_WIDTH - gm.getBall().getWidth());
            gm.getBall().bounceX();
        }

        // === Trần ===
        if (gm.getBall().getY() <= 0) {
            gm.getBall().setY(0);
            gm.getBall().bounceY();
        }

        // === Paddle ===
        if (gm.getBall().checkCollision(gm.getPaddle())) {
            gm.getBall().bounceOff(gm.getPaddle());
        }

        // === Bricks - bóng va chạm ===
        for (int i = 0; i < gm.getBricks().size(); i++) {
            Brick brick = gm.getBricks().get(i);

            if (gm.getBall().checkCollision(brick)) {
                brick.takeHit();
                gm.getBall().bounceOff(brick);

                if (!(brick instanceof UnbreakableBrick)) {

                    if (brick.isDestroyed()) {
                        gm.getBricks().remove(i);

                        if (gm.getRenderer() != null) {
                            gm.getRenderer().remove(brick);
                        }

                        // Âm thanh nổ
                        new GameplayControl(gm).playExplodeSfx();

                        // Hiệu ứng nổ
                        new GameplayControl(gm).applyExploisonEffect(brick);

                        gm.setScore(gm.getScore() + 100);

                        // Spawn random xác suất 0.5
                        if (Math.random() < 0.5) {
                            PowerUp pu = null;
                            double r = Math.random();

                            if (r < 0.33) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("FastBallPowerUp");
                            }
                            else if (r < 0.66) {
                                pu = (PowerUp) GameObjectFactory.createGameObject("ExpandPaddlePowerUp");
                            }
                            else {
                                pu = (PowerUp) GameObjectFactory.createGameObject("LaserPowerUp");
                            }

                            pu.setX(brick.getX());
                            pu.setY(brick.getY());
                            gm.getPowerUps().add(pu);
                        }
                    }
                }
                break;
            }
        }

        // === Bullet - Brick collision ===
        for (Bullet bullet : new ArrayList<>(gm.getBullets())) {
            bullet.update();

            boolean hitBrick = false;

            for (Brick brick : new ArrayList<>(gm.getBricks())) {
                if (bullet.checkCollision(brick)) {
                    brick.takeHit();
                    gm.getBullets().remove(bullet);
                    if (gm.getRenderer() != null) {
                        gm.getRenderer().remove(bullet);
                    }
                    hitBrick = true;

                    if (brick instanceof UnbreakableBrick) {
                        if (gm.getRenderer() != null) {
                            gm.getRenderer().applyEffectOn(brick, "unbreakable_effect.png", 64, 45, 6);
                        }
                    }

                    if (!(brick instanceof UnbreakableBrick) && brick.isDestroyed()) {
                        new GameplayControl(gm).playExplodeSfx();
                        new GameplayControl(gm).applyExploisonEffect(brick);
                        if (gm.getRenderer() != null) {
                            gm.getRenderer().remove(brick);
                        }
                        gm.getBricks().remove(brick);
                        gm.setScore(gm.getScore() + 100);
                    }
                    break;
                }
            }

            if (!hitBrick && bullet.isOutOfScreen()) {
                gm.getBullets().remove(bullet);
                if (gm.getRenderer() != null) {
                    gm.getRenderer().remove(bullet);
                }
            }
        }

        // === Ball out of bottom ===
        if (gm.getBall().getY() > Render.GAME_HEIGHT) {
            MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/ball_out.mp3", 1);
            gm.setLives(gm.getLives() - 1);

            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (PowerUp pu : new ArrayList<>(gm.getActivePowerUps())) {
                pu.deactivate();
                if (gm.getStatusBar() != null) {
                    gm.getStatusBar().onPowerUpDeactivated(pu);
                }
            }

            gm.getActivePowerUps().clear();
            gm.getPowerUps().clear();
            gm.getBullets().clear();
            if (gm.getRenderer() != null) {
                gm.getRenderer().clearImages();
            }
            if (gm.getLives() > 0) {
                new InitControl(gm).positionBallOnPaddle();
                CurrentState.setGameState(GameState.READY);
            } else {
                gm.gameOver();
            }
        }

        // === Kiểm tra toàn UnbreakableBrick ===
        boolean hasBreakable = false;

        for (Brick b : gm.getBricks()) {
            if (!(b instanceof UnbreakableBrick)) {
                hasBreakable = true;
                break;
            }
        }

        if (!hasBreakable) {
            for (Brick b : gm.getBricks()) {
                if (gm.getRenderer() != null) {
                    gm.getRenderer().remove(b);
                }
            }
            gm.getBullets().clear();

            // HỦY TẤT CẢ POWER-UP ĐANG ACTIVE
            for (PowerUp pu : new ArrayList<>(gm.getActivePowerUps())) {
                pu.deactivate();
                if (gm.getStatusBar() != null) {
                    gm.getStatusBar().onPowerUpDeactivated(pu);
                }
            }
            gm.getActivePowerUps().clear();
            gm.getPowerUps().clear();
            if (gm.getRenderer() != null) {
                gm.getRenderer().clearImages();
            }

            gm.nextMap();
        }
    }
}
