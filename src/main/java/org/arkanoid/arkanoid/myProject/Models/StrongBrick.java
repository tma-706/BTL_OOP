package org.arkanoid.arkanoid.myProject.Models;

public class StrongBrick extends Brick{
    public StrongBrick(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.hitPoints = 2;
        this.type = "Strong";
    }
//    @Override
//    public void takeHit() {
//        super.takeHit();
//    }
}
