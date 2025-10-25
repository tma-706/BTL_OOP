package org.arkanoid.arkanoid.myProject.System;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.arkanoid.arkanoid.myProject.System.States.CurrentState;
import org.arkanoid.arkanoid.myProject.System.States.GameState;
import org.arkanoid.arkanoid.myProject.System.States.GameplayManager;
import org.arkanoid.arkanoid.myProject.System.States.Menu.MenuManager;

import java.util.Stack;


public class GameWorldManager  {
    public GameplayManager gameplayManager;
    private MenuManager menu;
    private Scene scene;
    private GameState currentState;
    private Scene gameplayScene;
    private Scene menuScene;

    public GameWorldManager() {}

    public void SetPrimaryInputHandling(Scene scene) {
        InputHandler.getInstance().setScene(scene);
    }

    public void setActiveScene(Scene scene) {
        this.scene = scene;
    }

    public void initMenuManager() {
        if (menu == null) {
            menu = new MenuManager();
            menuScene = menu.initMenuScene();
        }
    }


    public void initGameplayManager () {
    if (gameplayManager == null) {
      gameplayManager = new GameplayManager();
      gameplayManager.init();
      gameplayScene = new Scene(gameplayManager.getRenderer().gamePane, 700, 700);
      gameplayScene.setFill(javafx.scene.paint.Color.BLACK);
        }
        // Start the GameplayManager's own game loop
    }

    public void switchToMenu() {
        if (menuScene == null) {
            initMenuManager();
        }
        SetPrimaryInputHandling(menuScene);
        setActiveScene(menuScene);
        CurrentState.setGameState(GameState.MENU);
        currentState = GameState.MENU;
    }

    public void switchToGameplay() {
        if (gameplayScene == null) {
            initGameplayManager();
        }
        SetPrimaryInputHandling(gameplayScene);
        setActiveScene(gameplayScene);
        CurrentState.setGameState(GameState.READY);
        currentState = GameState.READY;
    }

    public Scene getActiveScene (){
        return scene;
    }

    public void updateGameWorld() {
        GameState state = CurrentState.getGameState();
    if (state != currentState) {
      switch (state) {
        case READY:
          switchToGameplay();
          break;
        case MENU:
          switchToMenu();
          break;
      }
        }
    switch (state) {
        case READY:
          gameplayManager.handleInput();
          gameplayManager.render();
          gameplayManager.animateBallOnPaddle();
          break;
          case RUNNING:
              gameplayManager.handleInput();
              gameplayManager.update();
              gameplayManager.render();
              break;
          case MENU:
              break;
    }
    }


}
