package org.arkanoid.arkanoid.myProject.System.UserDatabase;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HighScoreService {
    // DTO đơn giản cho leaderboard
    public static class Entry {
        @SerializedName("username")  // Ánh xạ JSON "username" vào trường này
        private String username;  // Đổi từ 'name'
        private int score;

        public Entry() {}

        public Entry(String username, int score) {  // Constructor cập nhật
            this.username = username;
            this.score = score;
        }

        public String getUsername() {  // Getter mới
            return username;
        }

        public void setUsername(String username) {  // Setter mới
            this.username = username;
        }

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }
    }

    private final String baseUrl;
    private final HttpClient client;
    private final Gson gson = new Gson();
    private final String dbUrl = "jdbc:sqlite:highscores.db";  // File DB local cho offline

    public HighScoreService(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        initDatabase();  // Khởi tạo DB local và table nếu chưa tồn tại
    }

    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            // Tạo table nếu chưa tồn tại, với constraint score >= 0
            stmt.execute("CREATE TABLE IF NOT EXISTS highscores (" +
                    "username TEXT NOT NULL, " +
                    "score INTEGER NOT NULL CHECK (score >= 0)" +
                    ")");
        } catch (SQLException e) {
            System.err.println("[HighScoreService] Lỗi khởi tạo DB local: " + e.getMessage());
        }
    }

    /**
     * Submit score lên server (online). Nếu fail, lưu vào local DB.
     * @param playerName Tên người chơi
     * @param score Điểm số
     * @return CompletableFuture<Boolean> - true nếu submit server thành công
     */
    public CompletableFuture<Boolean> submitScore(String playerName, int score) {
        Entry entry = new Entry(playerName, score);
        String json = gson.toJson(entry);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/highscores"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        return client.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    boolean success = resp.statusCode() >= 200 && resp.statusCode() < 300;
                    if (success) {
                        syncLocalToServer(); // Sync local lên server nếu online
                    }
                    return success;
                })
                .exceptionally(ex -> {
                    System.err.println("[HighScoreService] submitScore lên server fail: " + ex.getMessage());
                    saveLocalScore(entry); // Lưu vào local DB nếu fail
                    return false;
                });
    }

    /**
     * Fetch top N scores từ server (online). Nếu fail, fallback load từ local DB.
     * @param n Số lượng top scores
     * @return CompletableFuture<List<Entry>>
     */
    public CompletableFuture<List<Entry>> fetchTop(int n) {
        // Thử endpoint /leaderboard trước
        String url1 = baseUrl + "/leaderboard";
        HttpRequest req1 = HttpRequest.newBuilder()
                .uri(URI.create(url1))
                .timeout(Duration.ofSeconds(6))
                .GET()
                .build();

        return client.sendAsync(req1, HttpResponse.BodyHandlers.ofString())
                .thenCompose(resp -> {
                    if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                        List<Entry> list = parseEntries(resp.body());
                        syncLocalToServer(); // Sync nếu online
                        return CompletableFuture.completedFuture(limitAndSort(list, n));
                    }
                    // Fallback endpoint /api/highscores?limit=n
                    String url2 = baseUrl + "/api/highscores?limit=" + Math.max(1, n);
                    HttpRequest req2 = HttpRequest.newBuilder()
                            .uri(URI.create(url2))
                            .timeout(Duration.ofSeconds(6))
                            .GET()
                            .build();
                    return client.sendAsync(req2, HttpResponse.BodyHandlers.ofString())
                            .thenApply(resp2 -> {
                                if (resp2.statusCode() >= 200 && resp2.statusCode() < 300) {
                                    List<Entry> list = parseEntries(resp2.body());
                                    syncLocalToServer(); // Sync nếu online
                                    return limitAndSort(list, n);
                                } else {
                                    // Offline: Load từ local DB
                                    System.err.println("[HighScoreService] Fetch server fail, fallback local.");
                                    return limitAndSort(loadLocal(), n);
                                }
                            });
                })
                .exceptionally(ex -> {
                    System.err.println("[HighScoreService] fetchTop fail: " + ex.getMessage());
                    // Offline: Load từ local DB
                    return limitAndSort(loadLocal(), n);
                });
    }

    /**
     * Sync all local entries lên server, rồi xóa local nếu thành công.
     */
    private void syncLocalToServer() {
        List<Entry> localEntries = loadLocal();
        if (localEntries.isEmpty()) return;

        boolean allSuccess = true;
        for (Entry entry : localEntries) {
            // Submit từng entry (blocking để đảm bảo thứ tự)
            boolean success = submitScore(entry.getUsername(), entry.score).join();
            if (!success) {
                allSuccess = false;
                break; // Nếu fail, dừng sync để tránh mất data
            }
        }
        if (allSuccess) {
            clearLocal(); // Xóa local sau sync thành công
            System.out.println("[HighScoreService] Sync local to server thành công.");
        } else {
            System.err.println("[HighScoreService] Sync fail, giữ nguyên local data.");
        }
    }

    /**
     * Load all entries từ local DB.
     */
    private List<Entry> loadLocal() {
        List<Entry> entries = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name, score FROM highscores ORDER BY score DESC")) {  // Sort ngay trong query
            while (rs.next()) {
                entries.add(new Entry(rs.getString("username"), rs.getInt("score")));
            }
        } catch (SQLException e) {
            System.err.println("[HighScoreService] Lỗi load local: " + e.getMessage());
        }
        return entries;
    }

    /**
     * Lưu một entry vào local DB.
     */
    private void saveLocalScore(Entry entry) {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO highscores (name, score) VALUES (?, ?)")) {
            pstmt.setString(1, entry.getUsername());
            pstmt.setInt(2, entry.score);
            pstmt.executeUpdate();
            System.out.println("[HighScoreService] Đã lưu score local: " + entry.getUsername() + " - " + entry.score);
        } catch (SQLException e) {
            System.err.println("[HighScoreService] Lỗi save local: " + e.getMessage());
        }
    }

    /**
     * Xóa all data trong local DB.
     */
    private void clearLocal() {
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM highscores");
            System.out.println("[HighScoreService] Đã xóa local DB.");
        } catch (SQLException e) {
            System.err.println("[HighScoreService] Lỗi clear local: " + e.getMessage());
        }
    }

    /**
     * Parse JSON từ server response thành List<Entry>.
     */
    private List<Entry> parseEntries(String json) {
        try {
            // Gson linh hoạt, hỗ trợ "name" hoặc "username" nếu cần customize
            return gson.fromJson(json, new TypeToken<List<Entry>>() {}.getType());
        } catch (Exception e) {
            System.err.println("[HighScoreService] Parse JSON fail: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Sort descending và limit top N.
     */
    private List<Entry> limitAndSort(List<Entry> list, int n) {
        if (list == null || list.isEmpty()) return new ArrayList<>();
        list.sort(Comparator.comparingInt(e -> -e.score));  // Descending
        return new ArrayList<>(list.subList(0, Math.min(n, list.size())));
    }
}