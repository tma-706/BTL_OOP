module org.arkanoid.arkanoid {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;
    requires java.prefs;
    requires java.net.http;
    requires javafx.media;
    requires java.sql;
    requires com.google.gson;

    opens org.arkanoid.arkanoid.myProject.GameRunner to javafx.fxml;
    exports org.arkanoid.arkanoid.myProject.GameRunner;
    opens org.arkanoid.arkanoid.myProject.View to javafx.graphics;
    opens org.arkanoid.arkanoid.myProject.System to javafx.fxml;
    exports org.arkanoid.arkanoid.myProject.View; // Export package View
    exports org.arkanoid.arkanoid.myProject.Models;
    exports org.arkanoid.arkanoid.myProject.System;
    exports org.arkanoid.arkanoid.myProject.System.Controller;
    opens org.arkanoid.arkanoid.myProject.System.Controller to javafx.fxml;
    exports org.arkanoid.arkanoid.myProject.System.Controller.Menu;
    opens org.arkanoid.arkanoid.myProject.System.Controller.Menu to javafx.fxml;
    exports org.arkanoid.arkanoid.myProject.System.Controller.Screen;
    opens org.arkanoid.arkanoid.myProject.System.Controller.Screen to javafx.fxml;
    opens org.arkanoid.arkanoid.myProject.System.UserDatabase to com.google.gson;
}
