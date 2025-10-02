package org.arkanoid.arkanoid.myProject.View;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.arkanoid.arkanoid.myProject.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.Models.*;

public class Render {
    public Pane gamePane = new Pane();
    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 600;

    private final java.util.HashMap<GameObject, javafx.scene.shape.Shape> shapes = new java.util.HashMap<>();

    private final Text statusText = new Text("Click to start");

    private GameManager gameManager;

    public Render() {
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
                    shape.setFill(obj instanceof StrongBrick ? Color.ORANGE : Color.GREEN);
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

    public void removeStatusText() {
        gamePane.getChildren().remove(statusText);
    }

    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }
}