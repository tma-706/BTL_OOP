package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;

import java.util.ArrayList;

public class PowerUpControl {

    private final GameManager gm;

    public PowerUpControl(GameManager gm) {
        this.gm = gm;
    }

    // Update các power-up rơi và xử lý khi paddle bắt được
    public void updateFallingPowerUps() {
        for (int i = 0; i < gm.powerUps.size(); i++) {
            PowerUp pu = gm.powerUps.get(i);
            pu.update(); // cho rơi xuống tốc độ 2px/frame

            // check va chạm với paddle
            if (gm.paddle.checkCollision(pu)) {
                // sound and activation
                gm.playTickPowerUpSfx();
                gm.applyPowerUpEffect(gm.paddle);
                // apply power up effect depending on type
                if (pu instanceof ExpandPaddlePowerUp) {
                    boolean expandAlreadyActive = gm.activePowerUps.stream()
                            .anyMatch(p -> p instanceof ExpandPaddlePowerUp);
                    if (expandAlreadyActive) {
                        gm.powerUps.remove(i);
                        if (gm.renderer != null) gm.renderer.remove(pu);
                        i--;
                        continue;
                    } else {
                        pu.activate(gm.paddle);
                    }
                } else if (pu instanceof FastBallPowerUp) {
                    pu.activate(gm.ball);
                } else if (pu instanceof LaserPowerUp) {
                    pu.activate(gm.paddle);
                }

                // thêm vào danh sách đang active
                gm.activePowerUps.add(pu);

                gm.powerUps.remove(i);
                if (gm.renderer != null) gm.renderer.remove(pu);
                i--; // tránh skip phần tử

                if (gm.statusBar != null) {
                    gm.statusBar.onPowerUpActivated(pu);
                }
            }
        }
    }

    // Tick các powerUp active (áp dụng hiệu ứng mỗi frame)
    public void tickActivePowerUps() {
        for (int i = 0; i < gm.activePowerUps.size(); i++) {
            PowerUp pu = gm.activePowerUps.get(i);
            if (pu instanceof ExpandPaddlePowerUp) {
                pu.tick(gm.paddle);
            } else if (pu instanceof FastBallPowerUp) {
                pu.tick(gm.ball);
            } else if (pu instanceof LaserPowerUp laser) {
                pu.tick(gm.paddle);
                // collect bullets -> add to global bullets list then clear in laser
                gm.bullets.addAll(laser.getBullets());
                laser.clearBullets();
            }
            if (!pu.isActive()) {
                if (gm.statusBar != null) {
                    gm.statusBar.onPowerUpDeactivated(pu);
                }
                gm.activePowerUps.remove(i);
                i--;
            }
        }
    }
}
