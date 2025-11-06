package org.arkanoid.arkanoid.myProject.System.Controller.Screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class HelpScreen {
    private final Scene scene;
    private Runnable onBack = () -> {};

    public HelpScreen(int width, int height) {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: rgba(0,0,0,0.9);");

        Text title = new Text("HELP / CONTROLS");
        title.setFill(Color.ORANGE);
        title.setFont(Font.font(28));

        // Nội dung hướng dẫn (tuỳ chỉnh tùy game)
        Text line1 = new Text("Mouse: Di chuyển paddle");
        Text line2 = new Text("Click chuột | SPACE | ENTER | W | ↑: Phóng bóng khi READY");
        Text line3 = new Text("A | ← và D | →: Di chuyển paddle bằng phím");
        Text line4 = new Text("ESC | P: Tạm dừng (Pause)");
        Text line5 = new Text("Nút Pause góc phải trên: Mở màn Pause");
        Text line6 = new Text("F2: Mở/Đóng màn Help");

        for (Text t : new Text[]{line1, line2, line3, line4, line5, line6}) {
            t.setFill(Color.LIGHTGRAY);
            t.setFont(Font.font(18));
        }

        Button backBtn = new Button("BACK (F2 / ESC)");
        backBtn.setOnAction(e -> onBack.run());

        root.getChildren().addAll(title, line1, line2, line3, line4, line5, line6, backBtn);

        scene = new Scene(root, width, height, Color.BLACK);

        // Phím tắt đóng Help
        scene.setOnKeyPressed(e -> {
            KeyCode c = e.getCode();
            if (c == KeyCode.F2 || c == KeyCode.ESCAPE) {
                onBack.run();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = (onBack != null) ? onBack : () -> {};
    }
}