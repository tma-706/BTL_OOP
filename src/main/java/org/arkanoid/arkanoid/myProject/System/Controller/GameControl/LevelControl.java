package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.Level.LevelProgress;
import org.arkanoid.arkanoid.myProject.System.Controller.Screen.NextLevelScreen;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.View.Render;

import java.util.ArrayList;

public class LevelControl {

    private final GameManager gm;

    public LevelControl(GameManager gm) {
        this.gm = gm;
    }

    // ==============================================================
    // BẮT ĐẦU LEVEL (GỌI TỪ MENU SELECT LEVEL)
    // ==============================================================
    public void startLevel(String mapFile, double ballSpeedMul, double paddleWidthMul, double brickHpMul) {
        // reset toàn bộ state cũ để tránh chồng map
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();
        gm.isTransitioning = false;

        if (gm.renderer != null) {
            gm.renderer.clearImages();
            gm.renderer.removeStatusText();
        }

        // Ghi lại index level đang chọn (nếu nằm trong danh sách)
        for (int i = 0; i < gm.maps.length; i++) {
            if (gm.maps[i].equals(mapFile)) {
                gm.selectedLevelIdx = i;
                break;
            }
        }

        // load bricks mới
        new InitControl(gm).initBricks(mapFile);

        // setup paddle
        int newWidth = (int) Math.max(40, Math.round(gm.paddle.getWidth() * paddleWidthMul));
        gm.paddle.setWidth(newWidth);

        // setup ball
        gm.ball.setSpeed((int) Math.max(1, Math.round(gm.ball.getSpeed() * ballSpeedMul)));

        // scale HP bricks
        for (Brick b : new ArrayList<>(gm.bricks)) {
            int hp = Math.max(1, (int) Math.round(b.getHitPoints() * brickHpMul));
            b.setHitPoints(hp);
        }

        // đặt bóng lên paddle
        new InitControl(gm).positionBallOnPaddle();

        // vẽ toàn bộ
        new GameplayControl(gm).drawAll();

        CurrentState.setGameState(GameState.READY);
    }

    // ==============================================================
    // NEXT MAP – GỌI SAU KHI PHÁ HẾT GẠCH (CẢ CHƠI THƯỜNG VÀ CHỌN MAP)
    // ==============================================================
    public void nextMap() {
        gm.bricks.clear();
        gm.bullets.clear();
        gm.powerUps.clear();
        gm.activePowerUps.clear();
        if (gm.isTransitioning) return;

        gm.isTransitioning = true;

        int currentIdx = (gm.selectedLevelIdx >= 0) ? gm.selectedLevelIdx : gm.currentMap;
        new LevelProgress().onLevelCleared(currentIdx, 3);

        int nextIdx = currentIdx + 1;
        if (nextIdx >= gm.maps.length) {
            showCompleteScreen();
            return;
        }

        gm.currentMap = nextIdx;
        gm.selectedLevelIdx = nextIdx;

        // DỌN MÀN HÌNH
        if (gm.renderer != null) {
            gm.renderer.clearImages();
            gm.renderer.removeStatusText();
        }

        // TẢI MAP MỚI
        new InitControl(gm).initBricks(gm.maps[nextIdx]);
        new InitControl(gm).positionBallOnPaddle();

        // VẼ LẠI
        new GameplayControl(gm).drawAll();

        CurrentState.setGameState(GameState.READY);
        showNextLevelScreen(); // → hiện "LEVEL 2", load đúng map[1]
    }
    // ==============================================================
    // HIỆN MÀN COMPLETE (KHI HẾT MAP)
    // ==============================================================
    public void showCompleteScreen() {
        new GameplayControl(gm).playLevelCompletedSfx();

        if (gm.nextLevelScreen == null && gm.renderer != null) {
            gm.nextLevelScreen = new NextLevelScreen(gm.renderer.gamePane);
        }

        gm.nextLevelScreen.show("COMPLETE!", new Runnable() {
            @Override
            public void run() {
                if (gm.renderer != null) {
                    gm.renderer.showGameWin();
                }
                gm.isTransitioning = false;
            }
        });
    }

    // ==============================================================
    // HIỆN “LEVEL X” KHI LOAD MỚI MAP TIẾP THEO
    // ==============================================================
    public void showNextLevelScreen() {
        new GameplayControl(gm).playLevelCompletedSfx();
        gm.isTransitioning = true;

        gm.ball.setVelocityX(0);
        gm.ball.setVelocityY(0);
        gm.ball.setX(-9999);
        gm.ball.setY(-9999);

        if (gm.nextLevelScreen == null && gm.renderer != null) {
            gm.nextLevelScreen = new NextLevelScreen(gm.renderer.gamePane);
        }

        int nextLevelNum = getCurrentLevelNumber();
        gm.nextLevelScreen.show("LEVEL " + nextLevelNum, () -> {
            int mapIndex = nextLevelNum - 1;  // 2-1 = 1 → đúng map level 2

            gm.bricks.clear();
            if (gm.renderer != null) gm.renderer.clearImages();

            new InitControl(gm).initBricks(gm.maps[mapIndex]);
            new InitControl(gm).positionBallOnPaddle();
            new GameplayControl(gm).drawAll();

            gm.currentMap = mapIndex;
            gm.selectedLevelIdx = mapIndex;

            CurrentState.setGameState(GameState.READY);
            gm.isTransitioning = false;
        });
    }

    // ==============================================================
    // LẤY SỐ LEVEL HIỆN TẠI
    // ==============================================================
    public int getCurrentLevelNumber() {
        if (gm.selectedLevelIdx >= 0) {
            return gm.selectedLevelIdx + 1;
        } else {
            return gm.currentMap + 1;
        }
    }
}
