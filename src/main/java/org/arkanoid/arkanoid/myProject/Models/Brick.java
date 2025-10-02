package org.arkanoid.arkanoid.myProject.Models;

public class Brick extends GameObject {
    protected int hitPoints;
    protected String type;

    public int getHitPoints() {
        return hitPoints;
    }

    public void setHitPoints(int hitPoints) {
        this.hitPoints = hitPoints;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Brick() {
        this(0, 0, 0, 0);
    }

    public Brick(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void takeHit() {
        this.hitPoints--;
    }

    public boolean isDestroyed() {
        return this.hitPoints <= 0;
    }

    @Override
    public void update() {

    }

    @Override
    public void render() {

    }
}
