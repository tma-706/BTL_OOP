package org.arkanoid.arkanoid.myProject.Models;

public class SuperStrongBrick extends Brick {
    public SuperStrongBrick(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.hitPoints = 4;   // cần 4 lần đập
        this.type = "SuperStrong";
    }
}
