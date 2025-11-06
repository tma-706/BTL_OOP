package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.Brick;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;

import java.util.ArrayList;

public class LevelControl {

    private final GameManager gm;

    public LevelControl(GameManager gm) {
        this.gm = gm;
    }

    // BẮT ĐẦU LEVEL (GỌI TỪ MENU SELECT LEVEL HOẶC START GAME)
    public void startLevel(String mapFile, double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        gm.getBricks().clear();
        gm.getBullets().clear();
        gm.getPowerUps().clear();
        gm.getActivePowerUps().clear();
        gm.setTransitioning(false);

        if (gm.getRenderer() != null) {
            gm.getRenderer().clearImages();
            gm.getRenderer().removeStatusText();
        }

        // Xác định index của map
        for (int i = 0; i < gm.getMaps().length; i++) {
            if (gm.getMaps()[i].equals(mapFile)) {
                gm.setSelectedLevelIdx(i);
                break;
            }
        }

        // Load bricks mới
        new InitControl(gm).initBricks(mapFile);

        // Setup paddle
        int newWidth = (int) Math.max(40, Math.round(gm.getPaddle().getWidth() * paddleWidthMul));
        gm.getPaddle().setWidth(newWidth);

        // Setup ball speed
        gm.getBall().setSpeed((int) Math.max(1, Math.round(gm.getBall().getSpeed() * ballSpeedMul)));

        // Scale máu của bricks
        for (Brick b : new ArrayList<>(gm.getBricks())) {
            int hp = Math.max(1, (int) Math.round(b.getHitPoints() * brickHpMul));
            b.setHitPoints(hp);
        }

        // Đặt bóng lên paddle (đứng yên)
        new InitControl(gm).positionBallOnPaddle();

        // Vẽ frame đầu tiên
        new GameplayControl(gm).drawAll();

        // Hiện popup LEVEL X khi bắt đầu chơi
        showLevelPopup(getCurrentLevelNumber());

        // Đặt trạng thái READY
        CurrentState.setGameState(GameState.READY);
    }

    // SAU KHI PHÁ HẾT GẠCH – CHUYỂN LEVEL TIẾP THEO
    public void nextMap() {
        if (gm.isTransitioning()) {
            return;
        }

        gm.setTransitioning(true);

        int currentIdx = (gm.getSelectedLevelIdx() >= 0)
                ? gm.getSelectedLevelIdx()
                : gm.getCurrentMap();
        int nextIdx = currentIdx + 1;

        new LevelProgress().onLevelCleared(currentIdx, 3);

        if (nextIdx >= gm.getMaps().length) {
            showCompletePopup(currentIdx + 1, true);
            return;
        }

        gm.setCurrentMap(nextIdx);
        gm.setSelectedLevelIdx(nextIdx);

        showCompletePopup(currentIdx + 1, false);
    }

    // POPUP "LEVEL X" (KHI BẮT ĐẦU LEVEL)
    public void showLevelPopup(int levelNum) {
        new GameplayControl(gm).playLevelCompletedSfx();
        gm.setTransitioning(true);

        if (gm.getNextLevelScreen() == null && gm.getRenderer() != null) {
            gm.setNextLevelScreen(new NextLevelScreen(gm.getRenderer().gamePane));
        }

        gm.getNextLevelScreen().show("LEVEL " + levelNum, () -> {
            gm.setTransitioning(false);
            new InitControl(gm).positionBallOnPaddle();
            CurrentState.setGameState(GameState.READY);
        });
    }

    // POPUP "COMPLETE LEVEL X" (KHI HOÀN THÀNH 1 MÀN)
    private void showCompletePopup(int completedLevel, boolean isFinal) {
        new GameplayControl(gm).playLevelCompletedSfx();
        gm.setTransitioning(true);

        if (gm.getNextLevelScreen() == null && gm.getRenderer() != null) {
            gm.setNextLevelScreen(new NextLevelScreen(gm.getRenderer().gamePane));
        }

        gm.getNextLevelScreen().show("COMPLETE LV " + completedLevel, () -> {
            if (isFinal) {
                if (gm.getRenderer() != null) {
                    gm.getRenderer().showGameWin();
                }
                gm.setTransitioning(false);
                return;
            }

            prepareNextLevel();
        });
    }

    // LOAD MAP TIẾP THEO SAU KHI POPUP "COMPLETE" KẾT THÚC
    private void prepareNextLevel() {
        gm.getBricks().clear();
        gm.getBullets().clear();
        gm.getPowerUps().clear();
        gm.getActivePowerUps().clear();

        if (gm.getRenderer() != null) {
            gm.getRenderer().clearImages();
            gm.getRenderer().removeStatusText();
        }

        int idx = (gm.getSelectedLevelIdx() >= 0)
                ? gm.getSelectedLevelIdx()
                : gm.getCurrentMap();

        if (idx < 0 || idx >= gm.getMaps().length) {
            return;
        }

        new InitControl(gm).initBricks(gm.getMaps()[idx]);
        new InitControl(gm).positionBallOnPaddle();
        new GameplayControl(gm).drawAll();

        gm.setTransitioning(false);
        CurrentState.setGameState(GameState.READY);

        // Hiện popup LEVEL map kế tiếp
        showLevelPopup(idx + 1);
    }

    // LẤY SỐ LEVEL HIỆN TẠI
    public int getCurrentLevelNumber() {
        if (gm.getSelectedLevelIdx() >= 0) {
            return gm.getSelectedLevelIdx() + 1;
        }
        return gm.getCurrentMap() + 1;
    }
}
