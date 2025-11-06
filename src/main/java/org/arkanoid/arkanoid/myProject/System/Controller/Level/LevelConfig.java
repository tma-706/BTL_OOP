package org.arkanoid.arkanoid.myProject.System.Controller.Level;

public record LevelConfig(int id, String name, String mapFile, double ballSpeedMul, double paddleWidthMul,
                          double brickHpMul) {
}