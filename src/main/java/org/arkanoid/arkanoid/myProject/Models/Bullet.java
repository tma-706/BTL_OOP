package org.arkanoid.arkanoid.myProject.Models;

public class Bullet extends GameObject {
    private final int speedY = -6;

    public Bullet(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Override
    public void update() {
        setY(getY() + speedY);
    }

    public boolean isOutOfScreen() {
        return getY() + getHeight() < 0;
    }

    @Override
    public void render() {
    }
}
