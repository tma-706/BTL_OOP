package org.arkanoid.arkanoid.myProject.System.Controller;

public class CurrentState {
  private static GameState gameState = GameState.READY;

  public static GameState getGameState() {
    if (gameState == null) {
      gameState = GameState.READY;
    }
    return gameState;
  }
  ;
  public static synchronized void setGameState(GameState gameState) {
    CurrentState.gameState = gameState;
  }
  protected CurrentState() {}
  ;
}
