module controller {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    exports controller;
    opens controller to javafx.fxml;
}