package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.Brick;
import org.arkanoid.arkanoid.myProject.Models.Bullet;
import org.arkanoid.arkanoid.myProject.Models.Paddle;
import org.arkanoid.arkanoid.myProject.Models.PowerUp;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.MusicService;


public class GameplayControl {

    private final GameManager gm;

    public GameplayControl(GameManager gm) {
        this.gm = gm;
    }

    public void startGameplay() {
        if (CurrentState.getGameState() != GameState.READY) {
            return;
        }

        CurrentState.setGameState(GameState.RUNNING);

        gm.getBall().setSpeed(5);
        gm.getBall().setVelocityX(gm.getBall().getSpeed());
        gm.getBall().setVelocityY(-2);

        if (gm.getRenderer() != null) {
            gm.getRenderer().removeStatusText();
        }
    }

    public void update() {
        if (CurrentState.getGameState() != GameState.RUNNING || gm.isTransitioning()) {
            return;
        }

        // Update ball
        gm.getBall().update();

        // Update power-ups rơi xuống & xử lý khi paddle bắt
        PowerUpControl puc = new PowerUpControl(gm);
        puc.updateFallingPowerUps();

        // Tick các power-up đang active
        puc.tickActivePowerUps();

        // Kiểm tra va chạm
        gm.checkCollisions();
    }

    public void gameOver() {
        playGameOverSfx();
        CurrentState.setGameState(GameState.GAME_OVER);

        if (gm.getRenderer() != null) {
            gm.getRenderer().showGameOver();
        }
    }

    public void drawAll() {
        if (gm.isTransitioning()) {
            return;
        }

        if (gm.getRenderer() == null) {
            return;
        }

        gm.getRenderer().drawImage(gm.getPaddle());
        gm.getRenderer().drawImage(gm.getBall());

        for (Brick brick : gm.getBricks()) {
            gm.getRenderer().drawImage(brick);
        }

        for (PowerUp pu : gm.getPowerUps()) {
            gm.getRenderer().drawImage(pu);
        }

        for (Bullet bl : gm.getBullets()) {
            gm.getRenderer().drawImage(bl);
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
        if (gm.getRenderer() != null) {
            gm.getRenderer().applyEffectOn(brick, "boom.png", 64, 64, 6);
        }
    }

    public void applyPowerUpEffect(Paddle paddle) {
        if (gm.getRenderer() != null) {
            gm.getRenderer().applyEffectOn(paddle, "PowerUpEffect.png", 64, 64, 5);
        }
    }

    public void playGameOverSfx() {
        MusicService.getInstance().playSfx("/org/arkanoid/arkanoid/Sound/gameOver.mp3", 1);
    }
}
