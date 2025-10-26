package org.arkanoid.arkanoid.myProject.System;
import javafx.scene.Scene;
import org.arkanoid.arkanoid.myProject.System.Controller.CurrentState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameState;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.Controller.Menu.MenuManager;


public class GameWorldManager  {
    public GameManager gameManager;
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
    if (gameManager == null) {
      gameManager = new GameManager();
      gameManager.init();
      gameplayScene = new Scene(gameManager.getRenderer().gamePane, 700, 700);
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
          gameManager.handleInput();
          gameManager.drawAll();
          gameManager.animateBallOnPaddle();
          break;
          case RUNNING:
              gameManager.handleInput();
              gameManager.update();
              gameManager.drawAll();
              break;
          case MENU:
              break;
    }
    }


}
