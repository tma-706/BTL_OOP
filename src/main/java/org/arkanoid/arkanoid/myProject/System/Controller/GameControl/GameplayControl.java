package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.ArrayList;

public class GameplayControl {

    private final GameManager gm;

    public GameplayControl(GameManager gm) {
        this.gm = gm;
    }

    public void startGameplay() {
        if (CurrentState.getGameState() != GameState.READY) return;
        CurrentState.setGameState(GameState.RUNNING);
        gm.ball.setSpeed(5);
        gm.ball.setVelocityX(gm.ball.getSpeed());
        gm.ball.setVelocityY(-2);
        if (gm.renderer != null) {
            gm.renderer.removeStatusText();
        }
    }

    public void update() {
        if (CurrentState.getGameState() != GameState.RUNNING|| gm.isTransitioning) {
            return;
        }

        // update ball
        gm.ball.update();

        // update powerups rơi xuống & xử lý khi paddle bắt
        PowerUpControl puc = new PowerUpControl(gm);
        // Note: create local instance to reuse the existing logic in PowerUpControl
        puc.updateFallingPowerUps();

        // tick các powerUp đang active
        puc.tickActivePowerUps();

        // Kiểm tra va chạm (sẽ gọi CollisionControl thông qua gm.checkCollisions())
        gm.checkCollisions();
    }

    public void gameOver() {
        playGameOverSfx();
        CurrentState.setGameState(GameState.GAME_OVER);
        if (gm.renderer != null) {
            gm.renderer.showGameOver();
        }
    }

    public void drawAll() {
        if (gm.isTransitioning) {
            return;
        }
        if (gm.renderer == null) return;
        gm.renderer.drawImage(gm.paddle);
        gm.renderer.drawImage(gm.ball);
        for (Brick brick : gm.bricks) {
            gm.renderer.drawImage(brick);
        }
        for (PowerUp pu : gm.powerUps) {
            gm.renderer.drawImage(pu);
        }
        for (Bullet bl : gm.bullets) {
            gm.renderer.drawImage(bl);
        }
    }

    public void playExplodeSfx() {
        MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/boom.wav", 0.5);
    }

    public void playLevelCompletedSfx() {
        MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/level_complete.mp3", 1);
    }

    public void playTickPowerUpSfx() {
        MusicService.getInstance().playSfx("org/arkanoid/arkanoid/Sound/tick_powerUp.mp3", 1);
    }

    public void applyExploisonEffect(Brick brick) {
        if (gm.renderer != null) {
            gm.renderer.applyEffectOn(brick, "boom.png", 64, 64, 6);
        }
    }

    public void applyPowerUpEffect(Paddle paddle) {
        if (gm.renderer != null) {
            gm.renderer.applyEffectOn(paddle, "PowerUpEffect.png", 64, 64, 5);
        }
    }

    public void playGameOverSfx() {
        MusicService.getInstance().playSfx("/org/arkanoid/arkanoid/Sound/gameOver.mp3", 1);
    }
}
