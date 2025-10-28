package org.arkanoid.arkanoid.myProject.Models;

public class FastBallPowerUp extends PowerUp {
    private int oldVelocityX;
    private int oldVelocityY;

    public FastBallPowerUp(int x, int y) {
        super(x, y, 50, 61);
        this.type = "FastBall";
        this.duration = 600;
    }

    @Override
    public void applyEffect(Object target) {
        if (target instanceof Ball ball) {
            // lưu lại tốc độ hiện tại của ball tại thời điểm ăn power-up
            oldVelocityX = ball.getVelocityX();
            oldVelocityY = ball.getVelocityY();

            // tăng tốc
            ball.setVelocityX(ball.getVelocityX() * 2);
            ball.setVelocityY(ball.getVelocityY() * 2);
        }
    }

    @Override
    public void removeEffect(Object target) {
        if (target instanceof Ball ball) {
            // khôi phục lại tốc độ cũ
            ball.setVelocityX(oldVelocityX);
            ball.setVelocityY(oldVelocityY);
        }
    }
}
