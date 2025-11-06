package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import org.arkanoid.arkanoid.myProject.System.UserDatabase.HighScoreService;

public class HighScoreScreenGraphicController {

    @FXML private Label titleLabel;
    @FXML private TableView<HighScoreService.Entry> scoreTable;
    @FXML private Button refreshBtn;
    @FXML private Button backBtn;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private HighScoreService service;
    private Runnable onBack;
    
    private final ObservableList<HighScoreService.Entry> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set up table columns
        TableColumn<HighScoreService.Entry, Number> rankCol = new TableColumn<>("Rank");
        rankCol.setCellValueFactory(p -> 
            new ReadOnlyObjectWrapper<>(scoreTable.getItems().indexOf(p.getValue()) + 1));
        rankCol.setPrefWidth(80);

        TableColumn<HighScoreService.Entry, String> nameCol = new TableColumn<>("Name");
        /*nameCol.setCellValueFactory(p ->
            new ReadOnlyObjectWrapper<>(p.getValue().getUsername()));*/
        nameCol.setPrefWidth(260);

        TableColumn<HighScoreService.Entry, Number> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(p -> 
            new ReadOnlyObjectWrapper<>(p.getValue().getScore()));
        scoreCol.setPrefWidth(120);

        scoreTable.getColumns().addAll(rankCol, nameCol, scoreCol);
        scoreTable.setItems(data);

        // Wire up button actions
        refreshBtn.setOnAction(e -> loadTop10());
        backBtn.setOnAction(e -> handleBack());
    }

    /**
     * Must be called after FXML is loaded to inject dependencies
     */
    public void initScreen(HighScoreService service) {
        this.service = service;
    }

    private void handleBack() {
        if (onBack != null) {
            onBack.run();
        }
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public void loadTop10() {
        if (service == null) {
            setLoading(false, "Service not initialized");
            return;
        }

        setLoading(true, "Loading top 10...");
        service.fetchTop(10).thenAccept(entries -> Platform.runLater(() -> {
            data.setAll(entries);
            String msg = entries.isEmpty() ? "No records found." : "Loaded " + entries.size() + " records.";
            
            // Simple heuristic for offline mode
            if (entries.size() > 0 && entries.size() < 10) {
                msg += " (from local - offline mode)";
            }
            setLoading(false, msg);
        })).exceptionally(ex -> {
            Platform.runLater(() -> setLoading(false, "Error: " + ex.getMessage()));
            return null;
        });
    }

    private void setLoading(boolean isLoading, String msg) {
        loadingIndicator.setVisible(isLoading);
        statusLabel.setText(msg);
    }
}
