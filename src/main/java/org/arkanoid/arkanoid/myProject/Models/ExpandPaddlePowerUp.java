package org.arkanoid.arkanoid.myProject.Models;

public class ExpandPaddlePowerUp extends PowerUp {
    private int oldWidth;

    public ExpandPaddlePowerUp(int x, int y) {
        super(x, y, 50, 61);
        this.type = "ExpandPaddle";
        this.duration = 600;
    }

    @Override
    public void applyEffect(Object target) {
        if (target instanceof Paddle paddle) {
            oldWidth = paddle.getWidth();
            paddle.setWidth(paddle.getWidth() * 2);
        }
    }

    @Override
    public void removeEffect(Object target) {
        if (target instanceof Paddle paddle) {
            paddle.setWidth(oldWidth);
        }
    }
}
