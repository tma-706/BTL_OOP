package org.arkanoid.arkanoid.myProject.Models;

public class ExpandPaddlePowerUp extends PowerUp {
    public ExpandPaddlePowerUp() {
        this.type = "ExpandPaddle";
        this.duration = 10;
    }

    @Override
    public void applyEffect(Paddle paddle) {
    }

    @Override
    public void removeEffect(Paddle paddle) {
    }
}
