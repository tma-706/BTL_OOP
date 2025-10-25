package org.arkanoid.arkanoid.myProject.Models;

import org.arkanoid.arkanoid.myProject.View.GameplayRenderer;

public class Paddle extends MovableObject {
    private int moveSpeed;
    private String currentPowerUp;

    public int getSpeed() {
        return moveSpeed;
    }

    public void setSpeed(int moveSpeed) {
        this.moveSpeed = moveSpeed;
    }

    public String getCurrentPowerUp() {
        return currentPowerUp;
    }

    public void setCurrentPowerUp(String currentPowerUp) {
        this.currentPowerUp = currentPowerUp;
    }

    public Paddle() {
        super();
    }

    public Paddle(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void moveLeft() {
        setVelocityX(-moveSpeed);
    }

    public void moveRight() {
        setVelocityX(moveSpeed);
    }

    public void applyPowerUp() {
    }

    public void moveTo(int newX) {
        // Giữ giữa chuột
        int targetX = newX - (getWidth() / 2);
        // Kẹp trong biên trái/phải của cửa sổ
<<<<<<< HEAD
        int maxX = GameplayRenderer.WINDOW_WIDTH - getWidth();
=======
        int maxX = Render.GAME_WIDTH - getWidth();
>>>>>>> main
        if (targetX < 0) targetX = 0;
        if (targetX > maxX) targetX = maxX;
        setX(targetX);
    }

    @Override
    public void move() {

    }

    @Override
    public void update() {
        super.update();
        // Kẹp một lần nữa để an toàn nếu dùng velocity di chuyển
<<<<<<< HEAD
        int maxX = GameplayRenderer.WINDOW_WIDTH - getWidth();
=======
        int maxX = Render.GAME_WIDTH - getWidth();
>>>>>>> main
        if (getX() < 0) setX(0);
        if (getX() > maxX) setX(maxX);
        setVelocityX(0);
    }

    @Override
    public void render() {

    }
}
