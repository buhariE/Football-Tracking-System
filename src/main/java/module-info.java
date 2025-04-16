module controller {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.github.librepdf.openpdf;
    exports controller;
    opens controller to javafx.fxml;
}