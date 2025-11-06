package org.arkanoid.arkanoid.myProject.Models;

public abstract class MovableObject extends GameObject implements Publisher {
    private int velocityX, velocityY;

    public int getVelocityX() {
        return velocityX;
    }

    public void setVelocityX(int velocityX) {
        this.velocityX = velocityX;
    }

    public int getVelocityY() {
        return velocityY;
    }

    public void setVelocityY(int velocityY) {
        this.velocityY = velocityY;
    }

    @Override
    public void update() {
        setX(getX() + velocityX);
        setY(getY() + velocityY);
    }

    public abstract void move();

    public MovableObject() {
        super(0, 0, 0, 0);
        this.velocityX = 0;
        this.velocityY = 0;
    }

    public MovableObject(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.velocityX = 0;
        this.velocityY = 0;
    }
}
