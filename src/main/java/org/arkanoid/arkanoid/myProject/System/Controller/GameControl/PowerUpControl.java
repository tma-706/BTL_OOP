package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.ExpandPaddlePowerUp;
import org.arkanoid.arkanoid.myProject.Models.FastBallPowerUp;
import org.arkanoid.arkanoid.myProject.Models.LaserPowerUp;
import org.arkanoid.arkanoid.myProject.Models.PowerUp;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;

public class PowerUpControl {

    private final GameManager gm;

    public PowerUpControl(GameManager gm) {
        this.gm = gm;
    }

    // Update các power-up rơi và xử lý khi paddle bắt được
    public void updateFallingPowerUps() {
        for (int i = 0; i < gm.getPowerUps().size(); i++) {
            PowerUp pu = gm.getPowerUps().get(i);
            pu.update(); // Cho rơi xuống tốc độ 2px/frame

            // Kiểm tra va chạm với paddle
            if (gm.getPaddle().checkCollision(pu)) {
                gm.playTickPowerUpSfx();
                gm.applyPowerUpEffect(gm.getPaddle());

                // Áp dụng hiệu ứng tương ứng với loại power-up
                if (pu instanceof ExpandPaddlePowerUp) {
                    boolean expandAlreadyActive = gm.getActivePowerUps()
                            .stream()
                            .anyMatch(p -> p instanceof ExpandPaddlePowerUp);

                    if (expandAlreadyActive) {
                        gm.getPowerUps().remove(i);

                        if (gm.getRenderer() != null) {
                            gm.getRenderer().remove(pu);
                        }

                        i--;
                        continue;
                    } else {
                        pu.activate(gm.getPaddle());
                    }
                } else if (pu instanceof FastBallPowerUp) {
                    pu.activate(gm.getBall());
                } else if (pu instanceof LaserPowerUp) {
                    pu.activate(gm.getPaddle());
                }

                // Thêm vào danh sách power-up đang active
                gm.getActivePowerUps().add(pu);

                // Xoá khỏi danh sách đang rơi
                gm.getPowerUps().remove(i);

                if (gm.getRenderer() != null) {
                    gm.getRenderer().remove(pu);
                }

                i--; // tránh skip phần tử

                if (gm.getStatusBar() != null) {
                    gm.getStatusBar().onPowerUpActivated(pu);
                }
            }
        }
    }

    // Tick các power-up đang active (áp dụng hiệu ứng mỗi frame)
    public void tickActivePowerUps() {
        for (int i = 0; i < gm.getActivePowerUps().size(); i++) {
            PowerUp pu = gm.getActivePowerUps().get(i);

            if (pu instanceof ExpandPaddlePowerUp) {
                pu.tick(gm.getPaddle());
            } else if (pu instanceof FastBallPowerUp) {
                pu.tick(gm.getBall());
            } else if (pu instanceof LaserPowerUp laser) {
                pu.tick(gm.getPaddle());

                // Thu thập đạn laser và thêm vào danh sách global
                gm.getBullets().addAll(laser.getBullets());
                laser.clearBullets();
            }

            // Nếu power-up hết hiệu lực
            if (!pu.isActive()) {
                if (gm.getStatusBar() != null) {
                    gm.getStatusBar().onPowerUpDeactivated(pu);
                }

                gm.getActivePowerUps().remove(i);
                i--;
            }
        }
    }
}
