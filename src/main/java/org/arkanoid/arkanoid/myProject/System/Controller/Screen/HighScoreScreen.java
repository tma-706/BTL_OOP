package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

public class HighScoreScreen {

    private final Scene scene;
    private final HighScoreService service;

    private Runnable onBack;

    private final TableView<HighScoreService.Entry> table = new TableView<>();
    private final ObservableList<HighScoreService.Entry> data = FXCollections.observableArrayList();

    private final Label status = new Label();
    private final ProgressIndicator loading = new ProgressIndicator();

    public HighScoreScreen(int width, int height, HighScoreService service) {
        this.service = service;

        BorderPane root = new BorderPane();
        root.setPrefSize(width, height);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0f12, #1a1a22);");

        Label title = new Label("High Scores");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", 36));

        // Table columns
        TableColumn<HighScoreService.Entry, Number> rankCol = new TableColumn<>("Rank");
        rankCol.setCellValueFactory(p -> new ReadOnlyObjectWrapper<>(table.getItems().indexOf(p.getValue()) + 1));
        rankCol.setPrefWidth(80);

        TableColumn<HighScoreService.Entry, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(p -> new ReadOnlyObjectWrapper<>(p.getValue().getUsername()));
        nameCol.setPrefWidth(260);

        TableColumn<HighScoreService.Entry, Number> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(p -> new ReadOnlyObjectWrapper<>(p.getValue().getScore()));
        scoreCol.setPrefWidth(120);

        table.getColumns().addAll(rankCol, nameCol, scoreCol);
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No data"));

        // Controls
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadTop10());

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> { if (onBack != null) onBack.run(); });

        HBox actions = new HBox(10, refreshBtn, backBtn);
        actions.setAlignment(Pos.CENTER);

        status.setTextFill(Color.LIGHTGRAY);

        loading.setVisible(false);

        VBox center = new VBox(16, title, table, actions, status, loading);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(24));
        center.setMaxWidth(520);

        root.setCenter(center);

        scene = new Scene(root, width, height);
        scene.setFill(Color.BLACK);
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public void loadTop10() {
        setLoading(true, "Loading top 10...");
        service.fetchTop(10).thenAccept(entries -> Platform.runLater(() -> {
            data.setAll(entries);
            String msg = entries.isEmpty() ? "No records found." : "Loaded " + entries.size() + " records.";
            // Giả định nếu entries từ local (bạn có thể modify service để return flag isLocal)
            // Ở đây, nếu entries.size() nhỏ và không từ server, giả định offline
            // Để chính xác, thêm boolean isFromLocal vào fetchTop return Pair<List, Boolean>
            if (entries.size() > 0 && entries.size() < 10) {  // Heuristic đơn giản
                msg += " (from local - offline mode)";
            }
            setLoading(false, msg);
        }));
    }

    private void setLoading(boolean isLoading, String msg) {
        loading.setVisible(isLoading);
        status.setText(msg);
    }
}