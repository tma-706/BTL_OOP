package org.arkanoid.arkanoid.myProject.Models;

public class GameObjectFactory {
    public static GameObject createGameObject(String type){
        switch (type){
            case "Ball": return new Ball();
            case "Paddle": return new Paddle();
            case "Brick": return new Brick();
            case "NormalBrick": return new NormalBrick(0,0,0,0);
            case "StrongBrick": return new StrongBrick(0,0,0,0);
            case "ExpandPaddlePowerUp": return new ExpandPaddlePowerUp();
            case "FastBall": return new FastBallPowerUp();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
