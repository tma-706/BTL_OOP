package org.arkanoid.arkanoid.myProject.System.Controller;

public class CurrentState {
  private static GameState gameState = GameState.MENU;

  public static GameState getGameState() {
    return gameState;
  }
  ;
  public static synchronized void setGameState(GameState gameState) {
    CurrentState.gameState = gameState;
  }
  protected CurrentState() {}
  ;
}
