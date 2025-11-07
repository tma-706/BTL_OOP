package org.arkanoid.arkanoid.myProject.View;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.arkanoid.arkanoid.myProject.Models.*;
import org.arkanoid.arkanoid.myProject.System.Controller.GameManager;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.ImageLoader;

import java.util.HashMap;

/**
 * Lớp chịu trách nhiệm render toàn bộ hình ảnh và UI của game Arkanoid.
 * Quản lý: background, object images, hiệu ứng và thanh trạng thái (status bar).
 */
public class Render {

    // ===== CONSTANTS =====
    public static final int GAME_WIDTH = 720;
    public static final int GAME_HEIGHT = 700;
    public static final int STATUS_WIDTH = 150;
    // Dùng để quản lý ImageView của từng GameObject
    private static final HashMap<GameObject, ImageView> imageBox = new HashMap<>();
    // ===== UI COMPONENTS =====
    public final HBox root = new HBox();
    public final Pane gamePane = new Pane();
    // ===== SINGLETON LOADER =====
    private final ImageLoader loader = ImageLoader.getInstance();
    // ===== GAME IMAGE RESOURCES =====
    private final Image bgImage = loader.loadFromFileName("bg.jpg");
    private final Image PADDLE_IMG = loader.loadFromFileName("paddle.png");
    private final Image BALL_IMG = loader.loadFromFileName("blue_ball.png");
    private final Image BRICKS_IMG = loader.loadFromFileName("bricks.png");
    // Brick sprites (cắt từ sprite sheet)
    private final Image STRONG_BRICK = loader.getTile(BRICKS_IMG, 1, 0, 80, 30);
    private final Image SUPER_BRICK4 = loader.getTile(BRICKS_IMG, 3, 0, 80, 30);
    private final Image NORMAL_BRICK = loader.getTile(BRICKS_IMG, 5, 0, 80, 30);
    private final Image SUPER_BRICK3 = loader.getTile(BRICKS_IMG, 0, 0, 80, 30);
    private final Image UNBREAKABLE_BRICK = loader.getTile(BRICKS_IMG, 4, 0, 80, 30);
    private final Image BULLET_IMG = loader.loadFromFileName("bullets.png");
    // Power-ups
    private final Image EXPAND_POWER_UP_IMG = loader.loadFromFileName("Card_Expand_Paddle.png");
    private final Image BALL_POWER_UP_IMG = loader.loadFromFileName("Card_Ball_Speed.jpg");
    private final Image LASER_POWER_UP_IMG = loader.loadFromFileName("Card_Laser.png");
    private final StackPane gameLayer = new StackPane();
    private final StackPane overlayPane = new StackPane();
    private final Text statusText = new Text("Click to start");
    private StatusBar statusBar;
    private GameManager gameManager;

    // ===== CONSTRUCTOR =====
    public Render() {
        setupBackground();
        setupGameLayer();
        root.getChildren().addAll(gameLayer, new VBox()); // placeholder cho status bar
    }

    /**
     * Thiết lập background
     */
    private void setupBackground() {
        BackgroundImage bg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                        BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true
                )
        );
        gameLayer.setBackground(new Background(bg));
    }

    /**
     * Tạo lớp hiển thị chính của game
     */
    private void setupGameLayer() {
        gameLayer.setPrefSize(GAME_WIDTH, GAME_HEIGHT);

        // Thêm dòng chữ trạng thái ban đầu
        statusText.setFill(Color.GREY);
        statusText.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        statusText.setX(GAME_WIDTH / 2.0 - 60);
        statusText.setY(GAME_HEIGHT / 2.0 + 100);
        gamePane.getChildren().add(statusText);

        gameLayer.getChildren().addAll(gamePane, overlayPane);
    }

    // ===== DRAWING METHODS =====

    /**
     * Vẽ hoặc cập nhật một GameObject
     */
    public void drawImage(GameObject obj) {
        ImageView img = imageBox.get(obj);
        boolean isNew = (img == null);

        // Tạo ImageView nếu chưa có
        if (isNew) {
            img = createImageViewFor(obj);
            imageBox.put(obj, img);
            gamePane.getChildren().add(img);
        }

        // Cập nhật ảnh nếu trạng thái thay đổi
        updateImageIfNeeded(obj, img);

        // Cập nhật vị trí trên màn hình
        img.setX(obj.getX());
        img.setY(obj.getY());
    }

    /**
     * Tạo ImageView tương ứng với loại GameObject
     */
    private ImageView createImageViewFor(GameObject obj) {
        if (obj instanceof Paddle paddle) {
            ImageView view = new ImageView(PADDLE_IMG);
            view.setFitWidth(paddle.getWidth());
            view.setFitHeight(paddle.getHeight());
            view.setPreserveRatio(false);
            return view;
        } else if (obj instanceof Ball) return new ImageView(BALL_IMG);
        else if (obj instanceof NormalBrick) return new ImageView(NORMAL_BRICK);
        else if (obj instanceof StrongBrick) return new ImageView(STRONG_BRICK);
        else if (obj instanceof SuperStrongBrick) return new ImageView(SUPER_BRICK4);
        else if (obj instanceof UnbreakableBrick) return new ImageView(UNBREAKABLE_BRICK);
        else if (obj instanceof ExpandPaddlePowerUp) return new ImageView(EXPAND_POWER_UP_IMG);
        else if (obj instanceof FastBallPowerUp) return new ImageView(BALL_POWER_UP_IMG);
        else if (obj instanceof LaserPowerUp) return new ImageView(LASER_POWER_UP_IMG);
        else if (obj instanceof Bullet)
            return AnimationManager.createAnimatedView("bullets.png", 24, 30, 5, 30, -1);
        else return new ImageView(); // fallback
    }

    /**
     * Cập nhật hình ảnh nếu đối tượng thay đổi trạng thái (đặc biệt là brick)
     */
    private void updateImageIfNeeded(GameObject obj, ImageView img) {
        if (obj instanceof Paddle paddle) {
            img.setFitWidth(paddle.getWidth());
            img.setFitHeight(paddle.getHeight());
        } else if (obj instanceof StrongBrick brick) {
            Image newImg = (brick.getHitPoints() == 1) ? NORMAL_BRICK : STRONG_BRICK;
            if (img.getImage() != newImg) img.setImage(newImg);
        } else if (obj instanceof SuperStrongBrick brick) {
            Image newImg = switch (brick.getHitPoints()) {
                case 1 -> NORMAL_BRICK;
                case 2 -> STRONG_BRICK;
                case 3 -> SUPER_BRICK3;
                default -> SUPER_BRICK4;
            };
            if (img.getImage() != newImg) img.setImage(newImg);
        }
    }

    // ===== UI HELPER METHODS =====

    public void clearImages() {
        gamePane.getChildren().removeAll(imageBox.values());
        imageBox.clear();
    }

    public void remove(GameObject obj) {
        ImageView img = imageBox.remove(obj);
        if (img != null) gamePane.getChildren().remove(img);
    }

    public void showGameOver() {
        statusText.setText("Game Over");
        if (!gamePane.getChildren().contains(statusText))
            gamePane.getChildren().add(statusText);
    }

    public void showGameWin() {
        statusText.setText("You Win");
        if (!gamePane.getChildren().contains(statusText))
            gamePane.getChildren().add(statusText);
    }

    public void removeStatusText() {
        gamePane.getChildren().remove(statusText);
    }

    // ===== STATUS BAR =====

    /**
     * Gắn thanh trạng thái (UI bên phải) vào giao diện
     */
    public void initializeUI(GameManager gm) {
        this.statusBar = new StatusBar(gm);
        gm.setUI(statusBar);
        root.getChildren().set(1, statusBar.getStatusBar());
        this.gameManager = gm;
    }

    // ===== EFFECTS =====

    /**
     * Hiển thị hiệu ứng animation tại vị trí của obj
     */
    public void applyEffectOn(GameObject obj, String sheet, int w, int h, int frameCount) {
        ImageView effect = AnimationManager.createAnimatedView(sheet, w, h, frameCount, 24, 1);
        effect.setX(obj.getX() + obj.getWidth() / 2 - w / 2);
        effect.setY(obj.getY() + obj.getHeight() / 2 - h / 2);

        Platform.runLater(() -> gamePane.getChildren().add(effect));
    }

}
