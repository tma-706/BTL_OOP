package org.arkanoid.arkanoid.myProject.Models;

import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;

import java.util.ArrayList;
import java.util.List;

public class LaserPowerUp extends PowerUp {
    private static final long SHOOT_INTERVAL = 1000; //  mỗi lần bắn
    private final List<Bullet> bullets = new ArrayList<>();
    private long lastShotTime;

    public LaserPowerUp(int x, int y) {
        super(x, y, 50, 50);
        this.type = "LaserPowerUp";
        this.duration = 600;
    }

    @Override
    public void applyEffect(Object target) {
        if (target instanceof Paddle paddle) {
            lastShotTime = System.currentTimeMillis();
            active = true;
            bullets.clear(); // xóa đạn cũ nếu có
        }
    }

    @Override
    public void removeEffect(Object target) {
        active = false;
    }

    @Override
    public void tick(Object target) {
        if (!active) return;

        duration--;
        if (duration <= 0) {
            removeEffect(target);
            return;
        }

        if (target instanceof Paddle paddle) {
            long now = System.currentTimeMillis();
            if (now - lastShotTime >= SHOOT_INTERVAL) {
                MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/laser.mp3", 1);
                shoot(paddle);
                lastShotTime = now;
            }
        }
    }

    private void shoot(Paddle paddle) {
        int bulletWidth = 24;
        int bulletHeight = 30;
        int leftX = paddle.getX() + 10;
        int rightX = paddle.getX() + paddle.getWidth() - bulletWidth - 10;
        int y = paddle.getY() - bulletHeight;

        bullets.add(new Bullet(leftX, y, bulletWidth, bulletHeight));
        bullets.add(new Bullet(rightX, y, bulletWidth, bulletHeight));
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    // Dành cho GameManager gọi sau khi addAll
    public void clearBullets() {
        bullets.clear();
    }
}
