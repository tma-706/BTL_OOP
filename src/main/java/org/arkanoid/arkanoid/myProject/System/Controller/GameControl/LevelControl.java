package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;

import java.util.ArrayList;

public class LevelControl {

    private final GameManager gm;

    public LevelControl(GameManager gm) {
        this.gm = gm;
    }

    // ==============================================================
    // BẮT ĐẦU LEVEL (GỌI TỪ MENU SELECT LEVEL HOẶC START GAME)
    // ==============================================================
    public void startLevel(String mapFile, double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        // Reset toàn bộ state cũ
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();
        gm.isTransitioning = false;

        if (gm.renderer != null) {
            gm.renderer.clearImages();
            gm.renderer.removeStatusText();
        }

        // Xác định index của map
        for (int i = 0; i < gm.maps.length; i++) {
            if (gm.maps[i].equals(mapFile)) {
                gm.selectedLevelIdx = i;
                break;
            }
        }

        // Load bricks mới
        new InitControl(gm).initBricks(mapFile);

        // Setup paddle
        int newWidth = (int) Math.max(40, Math.round(gm.paddle.getWidth() * paddleWidthMul));
        gm.paddle.setWidth(newWidth);

        // Setup ball speed
        gm.ball.setSpeed((int) Math.max(1, Math.round(gm.ball.getSpeed() * ballSpeedMul)));

        // Scale máu của bricks
        for (Brick b : new ArrayList<>(gm.bricks)) {
            int hp = Math.max(1, (int) Math.round(b.getHitPoints() * brickHpMul));
            b.setHitPoints(hp);
        }

        // Đặt bóng lên paddle (đứng yên)
        new InitControl(gm).positionBallOnPaddle();

        // Vẽ frame đầu tiên
        new GameplayControl(gm).drawAll();

        // ✅ Hiện popup LEVEL X khi bắt đầu chơi
        showLevelPopup(getCurrentLevelNumber());

        // Đặt trạng thái READY
        CurrentState.setGameState(GameState.READY);
    }

    // ==============================================================
    // SAU KHI PHÁ HẾT GẠCH – CHUYỂN LEVEL TIẾP THEO
    // ==============================================================
    public void nextMap() {
        if (gm.isTransitioning) return;
        gm.isTransitioning = true;

        // Xác định level hiện tại
        int currentIdx = (gm.selectedLevelIdx >= 0) ? gm.selectedLevelIdx : gm.currentMap;
        int nextIdx = currentIdx + 1;

        // Ghi nhận hoàn thành level
        new LevelProgress().onLevelCleared(currentIdx, 3);

        // Nếu là level cuối -> hiện complete và win
        if (nextIdx >= gm.maps.length) {
            showCompletePopup(currentIdx + 1, true);
            return;
        }

        // Cập nhật index map kế tiếp
        gm.currentMap = nextIdx;
        gm.selectedLevelIdx = nextIdx;

        // Hiện complete + level kế
        showCompletePopup(currentIdx + 1, false);
    }

    // ==============================================================
    // POPUP "LEVEL X" (KHI BẮT ĐẦU LEVEL)
    // ==============================================================
    public void showLevelPopup(int levelNum) {
        new GameplayControl(gm).playLevelCompletedSfx();
        gm.isTransitioning = true;

        if (gm.nextLevelScreen == null && gm.renderer != null) {
            gm.nextLevelScreen = new NextLevelScreen(gm.renderer.gamePane);
        }

        gm.nextLevelScreen.show("LEVEL " + levelNum, () -> {
            gm.isTransitioning = false;
            // Sau popup -> đảm bảo bóng nằm đúng vị trí, không update
            new InitControl(gm).positionBallOnPaddle();
            CurrentState.setGameState(GameState.READY);
        });
    }

    // ==============================================================
    // POPUP "COMPLETE LEVEL X" (KHI HOÀN THÀNH 1 MÀN)
    // ==============================================================
    private void showCompletePopup(int completedLevel, boolean isFinal) {
        new GameplayControl(gm).playLevelCompletedSfx();
        gm.isTransitioning = true;

        if (gm.nextLevelScreen == null && gm.renderer != null) {
            gm.nextLevelScreen = new NextLevelScreen(gm.renderer.gamePane);
        }

        gm.nextLevelScreen.show("COMPLETE LEVEL " + completedLevel, () -> {
            if (isFinal) {
                // Nếu là level cuối -> WIN
                if (gm.renderer != null) gm.renderer.showGameWin();
                gm.isTransitioning = false;
                return;
            }

            // Nếu chưa phải level cuối -> load level kế
            prepareNextLevel();
        });
    }

    // ==============================================================
    // LOAD MAP TIẾP THEO SAU KHI POPUP "COMPLETE" KẾT THÚC
    // ==============================================================
    private void prepareNextLevel() {
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();

        if (gm.renderer != null) {
            gm.renderer.clearImages();
            gm.renderer.removeStatusText();
        }

        int idx = (gm.selectedLevelIdx >= 0) ? gm.selectedLevelIdx : gm.currentMap;
        if (idx < 0 || idx >= gm.maps.length) return;

        new InitControl(gm).initBricks(gm.maps[idx]);
        new InitControl(gm).positionBallOnPaddle();
        new GameplayControl(gm).drawAll();

        gm.isTransitioning = false;
        CurrentState.setGameState(GameState.READY);

        // ✅ Sau khi load xong, hiện popup LEVEL kế tiếp
        showLevelPopup(idx + 1);
    }

    // ==============================================================
    // LẤY SỐ LEVEL HIỆN TẠI
    // ==============================================================
    public int getCurrentLevelNumber() {
        if (gm.selectedLevelIdx >= 0) return gm.selectedLevelIdx + 1;
        return gm.currentMap + 1;
    }
}
