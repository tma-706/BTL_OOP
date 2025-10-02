package org.arkanoid.arkanoid.myProject.Models;

public class FastBallPowerUp extends PowerUp {
    public FastBallPowerUp() {
        this.type = "FastBall";
        this.duration = 10;
    }

    @Override
    public void applyEffect(Paddle paddle) {
    }

    @Override
    public void removeEffect(Paddle paddle) {
    }
}
