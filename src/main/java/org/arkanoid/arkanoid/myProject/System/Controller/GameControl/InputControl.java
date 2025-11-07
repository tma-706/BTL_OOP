package org.arkanoid.arkanoid.myProject.System.Controller.GameControl;

import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.InputHandler;
import org.arkanoid.arkanoid.myProject.View.Render;

public class InputControl {

    private final GameManager gm;

    public InputControl(GameManager gm) {
        this.gm = gm;
    }

    private void movePaddleBy(int dx) {
        int currentCenterX = gm.getPaddle().getX() + gm.getPaddle().getWidth() / 2;
        int targetCenterX = currentCenterX + dx;

        int halfW = gm.getPaddle().getWidth() / 2;
        targetCenterX = Math.max(halfW, Math.min(Render.GAME_WIDTH - halfW, targetCenterX));

        gm.getPaddle().moveTo(targetCenterX);
    }

    public void handleInput() {
        GameState state = CurrentState.getGameState();
        boolean isReady = (state == GameState.READY);
        boolean isRunning = (state == GameState.RUNNING);

        if (!(isReady || isRunning)) {
            return;
        }

        if (InputHandler.getInstance().isMouseMoved()) {
            gm.getPaddle().moveTo((int) InputHandler.getInstance().getMouseX());
        } else if (isReady && InputHandler.getInstance().isMousePressed()) {
            gm.startGameplay();
        } else if (InputHandler.getInstance().isAnyKeyPressed()) {
            switch (InputHandler.getInstance().getLastPressedKey()) {
                case LEFT, A -> movePaddleBy(-GameManager.KEYBOARD_MOVE_SPEED);
                case RIGHT, D -> movePaddleBy(GameManager.KEYBOARD_MOVE_SPEED);
                case SPACE, ENTER, W, UP -> {
                    if (isReady) {
                        gm.startGameplay();
                    }
                }
                default -> {
                    // no action
                }
            }
        }
    }
}
