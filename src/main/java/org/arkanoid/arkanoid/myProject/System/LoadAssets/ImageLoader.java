package org.arkanoid.arkanoid.myProject.System.LoadAssets;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

import java.util.HashMap;
import java.util.Map;

/**
 * {@code ImageLoader} là lớp tiện ích dùng để tải và quản lý ảnh trong game.
 *
 * <p>Được thiết kế theo mẫu Singleton – chỉ có một thể hiện duy nhất trong toàn chương trình.
 * Lớp này giúp:
 * <ul>
 *     <li>Tải ảnh từ tài nguyên trong thư mục /image/.</li>
 *     <li>Lưu cache để tránh load lại ảnh nhiều lần.</li>
 *     <li>Cắt một phần ảnh hoặc lấy tile từ sprite sheet.</li>
 * </ul>
 *
 * <p>Ví dụ sử dụng:
 * <pre>{@code
 * ImageLoader loader = ImageLoader.getInstance();
 * Image bg = loader.loadFromFileName("background.png");
 * Image tile = loader.getTile(bg, 0, 1, 32, 32);
 * }</pre>
 */
public final class ImageLoader {

    /**
     * Thể hiện duy nhất của lớp (Singleton).
     */
    private static final ImageLoader instance = new ImageLoader();

    /**
     * Đường dẫn gốc chứa ảnh trong resource.
     */
    private static final String IMG_PATH = "/org/arkanoid/arkanoid/image/";

    /**
     * Cache để lưu các ảnh đã load nhằm tránh load lại.
     */
    private final Map<String, Image> cache = new HashMap<>();

    /**
     * Constructor private – ngăn tạo mới từ bên ngoài.
     */
    private ImageLoader() {
    }

    /**
     * Trả về thể hiện duy nhất của {@code ImageLoader}.
     *
     * @return instance duy nhất của lớp.
     */
    public static ImageLoader getInstance() {
        return instance;
    }

    // ---------------------------------------------------------------------
    //  Các hàm xử lý ảnh
    // ---------------------------------------------------------------------

    /**
     * Tải ảnh từ đường dẫn đầy đủ (ví dụ: "/org/arkanoid/arkanoid/image/bg.png").
     * <p>Ảnh được cache để không phải load lại trong lần sau.</p>
     *
     * @param path đường dẫn đầy đủ của ảnh trong resource.
     * @return đối tượng {@link Image} đã được load.
     * @throws IllegalArgumentException nếu không tìm thấy ảnh.
     */
    public Image load(String path) {
        if (cache.containsKey(path)) return cache.get(path);

        var stream = ImageLoader.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalArgumentException("Resource not found: " + path);
        }

        Image img = new Image(stream);
        cache.put(path, img);
        return img;
    }

    /**
     * Tải ảnh từ tên file – tự động nối với {@link #IMG_PATH}.
     * <p>Ví dụ: {@code loadFromFileName("bg.png")} sẽ load từ
     * "/org/arkanoid/arkanoid/image/bg.png".</p>
     *
     * @param filename tên file ảnh.
     * @return ảnh tương ứng.
     * @throws IllegalArgumentException nếu tên file rỗng hoặc null.
     */
    public Image loadFromFileName(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("Filename cannot be null or empty");
        }
        String fullPath = IMG_PATH + filename;
        return load(fullPath);
    }

    /**
     * Cắt một phần ảnh (sub-image) từ ảnh gốc hoặc sprite sheet.
     *
     * @param sheet  ảnh gốc.
     * @param x      tọa độ X của góc trái trên phần cần cắt.
     * @param y      tọa độ Y của góc trái trên phần cần cắt.
     * @param width  chiều rộng vùng cần cắt.
     * @param height chiều cao vùng cần cắt.
     * @return ảnh con được cắt ra.
     * @throws IllegalArgumentException nếu tọa độ hoặc kích thước không hợp lệ.
     */
    public Image crop(Image sheet, int x, int y, int width, int height) {
        if (sheet == null) throw new NullPointerException("Sheet image is null");
        if (x < 0 || y < 0 || width <= 0 || height <= 0)
            throw new IllegalArgumentException("Invalid crop dimensions");
        if (x + width > sheet.getWidth() || y + height > sheet.getHeight())
            throw new IllegalArgumentException("Crop out of bounds");

        PixelReader reader = sheet.getPixelReader();
        return new WritableImage(reader, x, y, width, height);
    }

    /**
     * Lấy một tile (ô) trong sprite sheet dựa theo hàng và cột.
     *
     * @param sheet      sprite sheet gốc.
     * @param row        chỉ số hàng (tính từ 0).
     * @param col        chỉ số cột (tính từ 0).
     * @param tileWidth  chiều rộng mỗi ô.
     * @param tileHeight chiều cao mỗi ô.
     * @return ảnh tile được cắt ra.
     */
    public Image getTile(Image sheet, int row, int col, int tileWidth, int tileHeight) {
        int x = col * tileWidth;
        int y = row * tileHeight;
        return crop(sheet, x, y, tileWidth, tileHeight);
    }

    /**
     * Xóa toàn bộ cache ảnh đã lưu.
     * Dùng khi muốn giải phóng bộ nhớ hoặc reload tài nguyên.
     */
    public void clearCache() {
        cache.clear();
    }
}
