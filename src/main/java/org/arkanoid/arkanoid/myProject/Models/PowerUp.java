package org.arkanoid.arkanoid.myProject.Models;

public class PowerUp extends GameObject{
    protected String type;
    protected int duration;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public PowerUp(int x, int y, int width, int height) {
        super(x, y, width, height);
    }
    public PowerUp(){
        this(0,0,0,0);
    }
    public void applyEffect(Paddle paddle){}

    public void removeEffect(Paddle paddle){}

    @Override
    public void update() {

    }

    @Override
    public void render() {

    }
}
