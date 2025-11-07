package org.arkanoid.arkanoid.myProject.View;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * Hiển thị ảnh động (sprite animation) dựa trên mảng các frame ảnh.
 * Có thể tự động dừng và xóa khỏi giao diện sau khi chạy đủ số vòng lặp.
 */
public class AnimatedImageView extends ImageView {

    /**
     * Danh sách frame của ảnh động
     */
    private final Image[] frames;
    /**
     * Bộ đếm thời gian để chuyển frame
     */
    private final Timeline timeline;
    /**
     * Số vòng lặp tối đa (-1 = vô hạn)
     */
    private final int maxLoops;
    /**
     * Chỉ số frame hiện tại
     */
    private int currentFrame = 0;
    /**
     * Số vòng lặp đã hoàn thành
     */
    private int loopsCompleted = 0;

    /**
     * Tạo ảnh động từ mảng frame.
     *
     * @param frames    Mảng các frame (ảnh tĩnh)
     * @param fps       Số khung hình/giây
     * @param loopCount Số lần lặp (-1 = vô hạn)
     */
    public AnimatedImageView(Image[] frames, double fps, int loopCount) {
        this.frames = frames;
        this.maxLoops = loopCount;

        // Cài đặt ban đầu cho ImageView
        setImage(frames[0]);
        setFitWidth(frames[0].getWidth());
        setFitHeight(frames[0].getHeight());
        setPreserveRatio(false);

        // Tạo timeline điều khiển chuyển frame
        timeline = new Timeline(new KeyFrame(
                Duration.seconds(1.0 / fps),
                e -> nextFrame()
        ));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Chuyển sang frame kế tiếp và xử lý kết thúc vòng lặp
     */
    private void nextFrame() {
        currentFrame = (currentFrame + 1) % frames.length;
        setImage(frames[currentFrame]);

        // Khi hoàn tất 1 vòng lặp
        if (currentFrame == 0 && maxLoops != -1) {
            loopsCompleted++;
            if (loopsCompleted >= maxLoops) {
                stop();
                removeFromParent(); // tự xóa khỏi Pane chứa
            }
        }
    }

    /**
     * Bắt đầu phát animation (nếu chưa đạt giới hạn vòng lặp)
     */
    public void play() {
        if (maxLoops == -1 || loopsCompleted < maxLoops) {
            timeline.playFromStart();
        }
    }

    /**
     * Dừng animation và trở về frame đầu tiên
     */
    public void stop() {
        timeline.stop();
        currentFrame = 0;
        setImage(frames[0]);
    }

    /**
     * Đặt lại toàn bộ trạng thái animation (chưa chạy lần nào)
     */
    public void reset() {
        stop();
        loopsCompleted = 0;
    }

    /**
     * Tự xóa khỏi parent Pane (phải gọi trên JavaFX Application Thread)
     */
    public void removeFromParent() {
        Platform.runLater(() -> {
            if (getParent() instanceof Pane parent) {
                parent.getChildren().remove(this);
            }
        });
    }
}
