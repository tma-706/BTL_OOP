package org.arkanoid.arkanoid.myProject.View;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.arkanoid.arkanoid.myProject.System.States.GameplayManager;
import org.arkanoid.arkanoid.myProject.Models.*;

public class GameplayRenderer {
    public Pane gamePane = new Pane();
    public static final int WINDOW_WIDTH = 700;
    public static final int WINDOW_HEIGHT = 700;

    private static final java.util.HashMap<GameObject, javafx.scene.shape.Shape> shapes = new java.util.HashMap<>();

    private final Text statusText = new Text("Click to start");

    private GameplayManager gameplayManager;

    public GameplayRenderer() {
        gamePane.setStyle("-fx-background-color: black;");
        statusText.setX((double) WINDOW_WIDTH / 2 - 100);
        statusText.setY((double) WINDOW_HEIGHT / 2);
        statusText.setFill(Color.WHITE);
        gamePane.getChildren().add(statusText);
    }

    public void draw(GameObject obj) {
        javafx.scene.shape.Shape shape;
        if (!shapes.containsKey(obj)) {
            switch (obj) {
                case Paddle paddle -> {
                    shape = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
                    shape.setFill(Color.BLUE);
                }
                case Ball ball -> {
                    shape = new Circle(obj.getX() + (double) obj.getWidth() / 2, obj.getY() + (double) obj.getHeight() / 2, (double) obj.getWidth() / 2);
                    shape.setFill(Color.RED);
                }
                case Brick brick -> {
                    shape = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
                    if (obj instanceof UnbreakableBrick) {
                        shape.setFill(Color.RED);
                    } else if (obj instanceof SuperStrongBrick) {
                        shape.setFill(Color.DEEPSKYBLUE); // xanh biển
                    } else if (obj instanceof StrongBrick) {
                        shape.setFill(Color.ORANGE);
                    } else {
                        shape.setFill(Color.GREEN); // NormalBrick
                    }
                }
                case PowerUp pu -> {
                    javafx.scene.shape.Rectangle r = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
                    if (pu instanceof ExpandPaddlePowerUp) {
                        r.setFill(Color.YELLOW);
                    } else if (pu instanceof FastBallPowerUp) {
                        r.setFill(Color.CYAN);
                    } else {
                        r.setFill(Color.WHITE);
                    }
                    shape = r;
                }
                default -> {
                    shape = new Rectangle(obj.getX(), obj.getY(), obj.getWidth(), obj.getHeight());
                    shape.setFill(Color.GRAY);
                }
            }
            shapes.put(obj, shape);
            gamePane.getChildren().add(shape);
        } else {
            shape = shapes.get(obj);
        }

        if (shape instanceof Rectangle rect) {
            rect.setX(obj.getX());
            rect.setY(obj.getY());
            rect.setWidth(obj.getWidth());
            rect.setHeight(obj.getHeight());
        } else if (shape instanceof Circle circle) {
            circle.setRadius((double) obj.getWidth() / 2);
            circle.setCenterX(obj.getX() + (double) obj.getWidth() / 2);
            circle.setCenterY(obj.getY() + (double) obj.getHeight() / 2);
        }
    }

    public javafx.scene.shape.Shape getShape(GameObject obj) {
        return shapes.get(obj);
    }

    public void remove(GameObject obj) {
        if (shapes.containsKey(obj)) {
            gamePane.getChildren().remove(shapes.get(obj));
            shapes.remove(obj);
        }
    }

    public void showGameOver() {
        statusText.setText("Game Over");
        gamePane.getChildren().add(statusText);
    }

    public void showGameWin() {
        statusText.setText("You Win");
        gamePane.getChildren().add(statusText);
    }

    public void removeStatusText() {
        gamePane.getChildren().remove(statusText);
    }

    public void setGameManager(GameplayManager gameplayManager) {
        this.gameplayManager = gameplayManager;
    }
}