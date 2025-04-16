module controller {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.github.librepdf.openpdf;
    requires java.desktop;
    exports controller;
    opens controller to javafx.fxml;
}