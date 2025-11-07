package org.arkanoid.arkanoid.myProject.System.LoadAssets;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MusicService đơn giản để load/phát nhạc và hiệu ứng âm thanh (SFX) từ resources.
 * - Dành cho JavaFX (cần module javafx-media).
 * - Thread-safe cơ bản thông qua Platform.runLater cho các thao tác MediaPlayer.
 * <p>
 * Cách dùng nhanh:
 * MusicService audio = MusicService.getInstance();
 * audio.playBgm("audio/bgm/menu.mp3", 0.6);
 * audio.playSfx("audio/sfx/click.wav", 0.9);
 * audio.stopBgm();
 */
public final class MusicService {

    private static final MusicService INSTANCE = new MusicService();
    // Giữ reference SFX players để tránh bị GC khi đang phát; tự remove khi xong
    private final CopyOnWriteArrayList<MediaPlayer> sfxPlayers = new CopyOnWriteArrayList<>();
    private volatile MediaPlayer bgmPlayer;
    private volatile String currentBgmResource;
    // THAY ĐỔI TẬN GỐC: DÙNG CÔNG TẮC!
    private volatile boolean bgmEnabled = true;
    private volatile boolean sfxEnabled = true;
    private volatile double bgmVolume = 0.7;
    private volatile double sfxVolume = 0.9;

    private MusicService() {
    }

    public static MusicService getInstance() {
        return INSTANCE;
    }

    private static double clamp01(double v) {
        if (v < 0.0) return 0.0;
        if (v > 1.0) return 1.0;
        return v;
    }

    // Tải resource trong classpath; ném IllegalArgumentException nếu không tìm thấy
    // Làm resolve "trâu" hơn: thử cả ContextClassLoader và Class.getResource với path có/không có '/'
    private URL resolveResource(String resourcePath) {
        URL url = Thread.currentThread().getContextClassLoader().getResource(resourcePath);
        if (url == null && resourcePath.startsWith("/")) {
            url = MusicService.class.getResource(resourcePath);
        }
        if (url == null && !resourcePath.startsWith("/")) {
            url = MusicService.class.getResource("/" + resourcePath);
        }
        if (url == null) {
            System.err.println("[MusicService] Cannot locate resource via classpath: " + resourcePath);
            throw new IllegalArgumentException("Resource not found: " + resourcePath);
        }
        return url;
    }

    /**
     * Phát BGM lặp lại. Nếu đang phát một bài khác, sẽ dừng bài cũ rồi phát bài mới.
     *
     * @param resourcePath đường dẫn tương đối trong resources (vd: "audio/bgm/menu.mp3")
     * @param volume       nếu < 0 thì dùng bgmVolume hiện tại
     */
    public void playBgm(String resourcePath, double volume) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        URL url = resolveResource(resourcePath);

        Platform.runLater(() -> {
            if (Objects.equals(currentBgmResource, resourcePath) && bgmPlayer != null) {
                if (bgmPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                    bgmPlayer.play();
                }
                return;
            }
            if (bgmPlayer != null) {
                try {
                    bgmPlayer.stop();
                } catch (Exception ignored) {
                }
                try {
                    bgmPlayer.dispose();
                } catch (Exception ignored) {
                }
                bgmPlayer = null;
            }

            Media media = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            double v = (volume >= 0.0 && volume <= 1.0) ? volume : bgmVolume;
            player.setVolume(bgmEnabled ? v : 0.0);
            player.setOnError(() -> System.err.println("[MusicService] BGM error: " + player.getError()));

            player.play();
            bgmPlayer = player;
            currentBgmResource = resourcePath;
            bgmVolume = v;
        });
    }

    /**
     * Dừng BGM hiện tại (nếu có).
     */
    public void stopBgm() {
        Platform.runLater(() -> {
            if (bgmPlayer != null) {
                try {
                    bgmPlayer.stop();
                } catch (Exception ignored) {
                }
                try {
                    bgmPlayer.dispose();
                } catch (Exception ignored) {
                }
                bgmPlayer = null;
                currentBgmResource = null;
            }
        });
    }

    public double getBgmVolume() {
        return bgmVolume;
    }

    /**
     * Chỉnh volume cho BGM hiện tại và lưu làm mặc định.
     *
     * @param volume 0..1
     */
    public void setBgmVolume(double volume) {
        bgmVolume = clamp01(volume);
        Platform.runLater(() -> {
            if (bgmPlayer != null) {
                bgmPlayer.setVolume(bgmEnabled ? bgmVolume : 0.0);
            }
        });
    }

    /**
     * Phát SFX một lần, tự giải phóng khi xong.
     *
     * @param resourcePath đường dẫn trong resources (vd: "audio/sfx/click.wav")
     * @param volume       nếu < 0 thì dùng sfxVolume hiện tại
     */
    public void playSfx(String resourcePath, double volume) {
        if (!sfxEnabled) return;
        Objects.requireNonNull(resourcePath, "resourcePath");
        URL url = resolveResource(resourcePath);

        Platform.runLater(() -> {
            Media media = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            double v = (volume >= 0.0 && volume <= 1.0) ? volume : sfxVolume;
            player.setVolume(v);
            player.setOnError(() -> System.err.println("[MusicService] SFX error: " + player.getError()));
            player.setOnEndOfMedia(() -> cleanupSfxPlayer(player));
            player.setOnStopped(() -> cleanupSfxPlayer(player));

            sfxPlayers.add(player);
            player.play();
        });
    }

    public double getSfxVolume() {
        return sfxVolume;
    }

    /**
     * Chỉnh volume mặc định cho SFX (không ảnh hưởng các SFX đang phát).
     *
     * @param volume 0..1
     */
    public void setSfxVolume(double volume) {
        sfxVolume = clamp01(volume);
    }

    /**
     * Dừng tất cả SFX đang phát.
     */
    public void stopAllSfx() {
        Platform.runLater(() -> {
            for (MediaPlayer p : sfxPlayers) {
                try {
                    p.stop();
                } catch (Exception ignored) {
                }
                try {
                    p.dispose();
                } catch (Exception ignored) {
                }
            }
            sfxPlayers.clear();
        });
    }

    /**
     * Gọi khi thoát game để dọn tài nguyên.
     */
    public void shutdown() {
        stopBgm();
        stopAllSfx();
    }

    private void cleanupSfxPlayer(MediaPlayer player) {
        try {
            player.dispose();
        } catch (Exception ignored) {
        }
        sfxPlayers.remove(player);
    }

    public boolean isBgmEnabled() {
        return bgmEnabled;
    }

    public void setBgmEnabled(boolean on) {
        bgmEnabled = on;
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(on ? bgmVolume : 0.0);
        }
    }

    public boolean isSfxEnabled() {
        return sfxEnabled;
    }

    public void setSfxEnabled(boolean on) {
        sfxEnabled = on;
        if (!on) stopAllSfx();
    }
}
