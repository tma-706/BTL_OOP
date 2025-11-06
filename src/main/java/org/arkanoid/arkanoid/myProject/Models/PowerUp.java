package org.arkanoid.arkanoid.myProject.Models;

public class PowerUp extends GameObject {
    protected String type;
    protected int duration;
    protected boolean active = false;
    protected Object target;

    public PowerUp(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public PowerUp() {
        this(0, 0, 0, 0);
    }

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

    public boolean isActive() {
        return active;
    }

    public void activate(Object target) {
        if (!active) {
            this.target = target;
            applyEffect(target);
            active = true;
        }
    }

    public void deactivate() {
        if (target != null) {
            removeEffect(target);
            target = null; // xóa tham chiếu
        }
        active = false;
    }

    public void tick(Object target) {
        if (active) {
            duration--;
            if (duration <= 0) {
                removeEffect(target);
                active = false;
            }
        }
    }

    public void applyEffect(Object target) {
    }

    public void removeEffect(Object target) {
    }

    @Override
    public void update() {
        setY(getY() + 2);
    }

    @Override
    public void render() {

    }
}
