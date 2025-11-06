package org.arkanoid.arkanoid.myProject.View;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.arkanoid.arkanoid.myProject.System.LoadAssets.ImageLoader;

/**
 * Quản lý việc tạo và phát hoạt ảnh (animation) từ sprite sheet.
 *
 * <p>Dùng để tạo {@link AnimatedImageView} – một ImageView có thể tự động phát
 * animation từ các frame ảnh cắt từ sprite sheet.</p>
 */
public class AnimationManager {

    // Ngăn tạo instance vì đây là class tiện ích (chỉ chứa static method)
    private AnimationManager() {
    }

    /**
     * Tạo một ảnh động (AnimatedImageView) từ sprite sheet.
     *
     * @param sheetFile   Tên file sprite sheet trong thư mục /image/
     *                    (ví dụ: "bullet_anim.png").
     * @param frameWidth  Chiều rộng mỗi frame.
     * @param frameHeight Chiều cao mỗi frame.
     * @param frameCount  Số lượng frame trong sheet.
     * @param fps         Tốc độ phát (frames per second).
     * @param loopCount   Số lần lặp (-1 = vô hạn).
     * @return Một {@link ImageView} có thể hiển thị animation.
     */
    public static ImageView createAnimatedView(
            String sheetFile, int frameWidth, int frameHeight,
            int frameCount, double fps, int loopCount) {

        ImageLoader loader = ImageLoader.getInstance();

        // Tải toàn bộ sprite sheet
        Image spriteSheet = loader.loadFromFileName(sheetFile);
        Image[] frames = new Image[frameCount];

        // Cắt các frame riêng lẻ từ sheet
        for (int i = 0; i < frameCount; i++) {
            int x = i * frameWidth;
            frames[i] = loader.crop(spriteSheet, x, 0, frameWidth, frameHeight);
        }

        // Tạo và phát animation
        AnimatedImageView animatedView = new AnimatedImageView(frames, fps, loopCount);
        animatedView.play();

        return animatedView;
    }
}
