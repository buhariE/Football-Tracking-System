module controller {
    requires javafx.controls;
    requires javafx.fxml;
    exports controller;
    opens controller to javafx.fxml;
}