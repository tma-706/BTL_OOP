package org.arkanoid.arkanoid.myProject.Models;

public class NormalBrick extends Brick {
    public NormalBrick(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.hitPoints = 1;
        this.type = "Normal";
    }
}
