package org.arkanoid.arkanoid.myProject.View;

import javafx.scene.layout.*;
import java.util.List;
import javafx.scene.image.WritableImage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.arkanoid.arkanoid.myProject.System.States.GameplayManager;
import org.arkanoid.arkanoid.myProject.Models.*;

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/View/GameplayRenderer.java
public class GameplayRenderer {
    public Pane gamePane = new Pane();
    public static final int WINDOW_WIDTH = 700;
    public static final int WINDOW_HEIGHT = 700;
=======
public class Render {
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/View/Render.java

    public static final int GAME_WIDTH = 720;
    public static final int GAME_HEIGHT = 700;
    public static final int STATUS_WIDTH = 130;

    Image bgImage = loadImage("bg2.jpg");

    private static final Image PADDLE_IMG = loadImage("dogf.png");
    private static final Image BALL_IMG = loadImage("ball.png");
    private static final Image BRICKS_IMG = loadImage("bricks.png");
//    private static final Image POWER_UPS_IMG = loadImage("powerUps.png");

    private static final Image EXPAND_POWER_UP_IMAGE = loadImage("Card_Expand_Paddle.png");
    private static final Image BALL_POWER_UP_IMG = loadImage("Card_Ball_Speed.jpg");

    private static final Image STRONG_BRICK  = cropImage(BRICKS_IMG, 0, 30, 80, 30);
    private static final Image SUPER_BRICK4 = cropImage(BRICKS_IMG, 0, 90, 80, 30);
    private static final Image NORMAL_BRICK = cropImage(BRICKS_IMG, 0, 150, 80, 30);
    private static final Image SUPER_BRICK3 = cropImage(BRICKS_IMG, 0, 0, 80, 30);
    private static final Image UNBREAKABLE_BRICK = cropImage(BRICKS_IMG, 0, 120, 80, 30);

    public HBox root = new HBox();
    private StackPane gameLayer = new StackPane();
    private Pane gamePane = new Pane();
//    private VBox statusBar = new VBox();
    private UI ui ;


    private static final java.util.HashMap<GameObject, ImageView> imageBox = new java.util.HashMap<>();

    private final Text statusText = new Text("Click to start");

    private GameplayManager gameplayManager;

<<<<<<< HEAD:src/main/java/org/arkanoid/arkanoid/myProject/View/GameplayRenderer.java
    public GameplayRenderer() {
        gamePane.setStyle("-fx-background-color: black;");
        statusText.setX((double) WINDOW_WIDTH / 2 - 100);
        statusText.setY((double) WINDOW_HEIGHT / 2);
=======
    public Render() {
        BackgroundImage bg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                        BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true
                )
        );


        setupGameLayer();
        gameLayer.setBackground(new Background(bg));

        root.getChildren().addAll(gameLayer, new VBox());
    }

    private void setupGameLayer() {
        gameLayer.setPrefSize(720, 700);

        statusText.setX((double) GAME_WIDTH / 2 - 100);
        statusText.setY((double) GAME_HEIGHT / 2);
>>>>>>> main:src/main/java/org/arkanoid/arkanoid/myProject/View/Render.java
        statusText.setFill(Color.WHITE);
        gamePane.getChildren().add(statusText);

        gameLayer.getChildren().add(gamePane);
    }

    public void drawImage(GameObject obj) {
        ImageView img = imageBox.get(obj);
        boolean isNewImage = false;

        // Create new ImageView if it doesn't exist
        if (img == null) {
            img = new ImageView();
            imageBox.put(obj, img);
            gamePane.getChildren().add(img);
            isNewImage = true;
        }

        // Update image only if new or if hit points require a change
        if (obj instanceof Paddle) {
            if (isNewImage) img.setImage(PADDLE_IMG);
            img.setFitWidth(obj.getWidth());
            img.setFitHeight(obj.getHeight());
            img.setPreserveRatio(false);
        } else if (obj instanceof Ball) {
            if (isNewImage) img.setImage(BALL_IMG);
        } else if (obj instanceof NormalBrick) {
            if (isNewImage) img.setImage(NORMAL_BRICK);
        } else if (obj instanceof StrongBrick) {
            StrongBrick brick = (StrongBrick) obj;

            Image targetImage = (brick.getHitPoints() == 1) ? NORMAL_BRICK : STRONG_BRICK;
            if (isNewImage || img.getImage() != targetImage) {
                img.setImage(targetImage);
            }
        } else if (obj instanceof SuperStrongBrick) {
            SuperStrongBrick brick = (SuperStrongBrick) obj;

            Image targetImage;
            if (brick.getHitPoints() == 1) {
                targetImage = NORMAL_BRICK;
            } else if (brick.getHitPoints() == 2) {
                targetImage = STRONG_BRICK;
            } else if (brick.getHitPoints() == 3) {
                targetImage = SUPER_BRICK3;
            } else {
                targetImage = SUPER_BRICK4;
            }
            if (isNewImage || img.getImage() != targetImage) {
                img.setImage(targetImage);
            }
        } else if (obj instanceof UnbreakableBrick) {
            if (isNewImage) img.setImage(UNBREAKABLE_BRICK);
        } else if (obj instanceof ExpandPaddlePowerUp) {
            if (isNewImage) img.setImage(EXPAND_POWER_UP_IMAGE);
        } else if (obj instanceof FastBallPowerUp) {
            if (isNewImage) img.setImage(BALL_POWER_UP_IMG);
        }

        img.setX(obj.getX());
        img.setY(obj.getY());
    }

    private static Image loadImage(String name) {
        return new Image(Render.class.getResourceAsStream("/org/arkanoid/arkanoid/image/"+ name));
    }

    private static Image cropImage(Image sheet, int x, int y, int w, int h) {
        WritableImage cropped = new WritableImage(sheet.getPixelReader(), x, y, w, h);
        return cropped;
    }

    public void clearImages() {
        for (ImageView img : imageBox.values()) {
            gamePane.getChildren().remove(img);
        }
        imageBox.clear();
    }

    public void remove(GameObject obj) {
        if (imageBox.containsKey(obj)) {
            gamePane.getChildren().remove(imageBox.get(obj));
            imageBox.remove(obj);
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

    public void initializeUI(GameManager gameManager) {
        this.ui = new UI(gameManager);
        gameManager.setUI(this.ui);
        root.getChildren().set(1, this.ui.getStatusBar()); // thay thế placeholder
    }

}
