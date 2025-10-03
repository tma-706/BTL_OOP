module org.arkanoid.arkanoid {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;


    opens org.arkanoid.arkanoid.myProject.View to javafx.graphics;
    exports org.arkanoid.arkanoid.myProject.View; // Export package View
    exports org.arkanoid.arkanoid.myProject.Models;
    exports org.arkanoid.arkanoid.myProject.GameRunner;
    exports org.arkanoid.arkanoid.myProject.Controller;// Export package Models nếu cần
}