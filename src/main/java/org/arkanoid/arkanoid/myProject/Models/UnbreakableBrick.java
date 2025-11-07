package org.arkanoid.arkanoid.myProject.Models;

public class UnbreakableBrick extends Brick {
    public UnbreakableBrick(int x, int y, int width, int height) {
        super(x, y, width, height);
        setHitPoints(Integer.MAX_VALUE); // coi như vô hạn
        this.type = "Unbreakable";
    }

    @Override
    public void takeHit() {
    }

    @Override
    public boolean isDestroyed() {
        return false; // luôn không vỡ
    }
}
