package org.arkanoid.arkanoid.myProject.Models;

import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;

public class Ball extends MovableObject {
    private int speed;
    private int directionX, directionY;

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getDirectionX() {
        return directionX;
    }

    public void setDirectionX(int directionX) {
        this.directionX = directionX;
    }

    public int getDirectionY() {
        return directionY;
    }

    public void setDirectionY(int directionY) {
        this.directionY = directionY;
    }

    public Ball() {
        this(0, 0, 0, 0);
    }

    public Ball(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.speed = 1;
        this.directionX = 1;
        this.directionY = 1;
    }

    public void bounceOff(GameObject other) {
        int ballLeft = getX();
        int ballRight = getX() + getWidth();
        int ballTop = getY();
        int ballBottom = getY() + getHeight();

        int otherLeft = other.getX();
        int otherRight = other.getX() + other.getWidth();
        int otherTop = other.getY();
        int otherBottom = other.getY() + other.getHeight();

        int overlapLeft = ballRight - otherLeft;
        int overlapRight = otherRight - ballLeft;
        int overlapTop = ballBottom - otherTop;
        int overlapBottom = otherBottom - ballTop;

        if (overlapLeft <= 0 || overlapRight <= 0 || overlapTop <= 0 || overlapBottom <= 0) {
            return;
        }

        int minOverlapX = Math.min(overlapLeft, overlapRight);
        int minOverlapY = Math.min(overlapTop, overlapBottom);

        if (minOverlapX < minOverlapY) {
            // Va chạm trục X
            if (overlapLeft < overlapRight) {
                setX(otherLeft - getWidth());
            } else {
                setX(otherRight);
            }
            // Không ép vận tốc tối thiểu, chỉ đảo hướng
            bounceX();
        } else {
            // Va chạm trục Y
            boolean hitFromTop = overlapTop < overlapBottom;
            if (hitFromTop) {
                setY(otherTop - getHeight());
            } else {
                setY(otherBottom);
            }
            // Không ép vận tốc tối thiểu, chỉ đảo hướng
            bounceY();

            // Nếu là paddle và va từ phía trên -> điều chỉnh góc nhưng GIỮ tốc độ hiện tại
            if (other instanceof Paddle && hitFromTop) {
                Paddle paddle = (Paddle) other;
                double ballCenter = getX() + getWidth() / 2.0;
                double paddleCenter = paddle.getX() + paddle.getWidth() / 2.0;
                double halfWidth = Math.max(1.0, paddle.getWidth() / 2.0);

                double ratio = (ballCenter - paddleCenter) / halfWidth; // [-1..1]
                if (ratio < -1) ratio = -1;
                if (ratio > 1) ratio = 1;

                // BẢO TOÀN tốc độ trước va chạm
                int vxOld = getVelocityX();
                int vyOld = getVelocityY();
                double speedMag = Math.max(0.5, Math.hypot(vxOld, vyOld)); // chỉ kẹp rất nhỏ để tránh 0

                // Chọn thành phần ngang theo ratio, sau đó tính thành phần dọc để tổng = speedMag
                int newVX = (int) Math.round(speedMag * 0.8 * ratio); // 0.8 để tránh góc quá phẳng ở mép
                double remain = Math.max(0.0, speedMag * speedMag - (double) newVX * newVX);
                int newVY = -(int) Math.max(1.0, Math.round(Math.sqrt(remain))); // luôn bay lên

                setVelocityX(newVX);
                setVelocityY(newVY);
            }
        }
    }

    public void checkCollision() {
    }

    public void bounceX() {
        setVelocityX(-getVelocityX());
        playBounceSfx();
    }

    public void bounceY() {
        setVelocityY(-getVelocityY());
        playBounceSfx();
    }

    private void playBounceSfx() {
        MusicService.getInstance()
                .playSfx("org/arkanoid/arkanoid/Sound/bounce.wav", 0.6);
    }

    @Override
    public void move() {

    }

    @Override
    public void update() {
        move();
        super.update();
    }

    @Override
    public void render() {

    }

    public void notify () {

    }
}
