package org.arkanoid.arkanoid.myProject.System.Controller.Level;

public class LevelConfig {
    public final int id;
    public final String name;
    public final String mapFile;
    public final double ballSpeedMul;
    public final double paddleWidthMul;
    public final double brickHpMul;

    public LevelConfig(int id, String name, String mapFile,
                       double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        this.id = id;
        this.name = name;
        this.mapFile = mapFile;
        this.ballSpeedMul = ballSpeedMul;
        this.paddleWidthMul = paddleWidthMul;
        this.brickHpMul = brickHpMul;
    }
}