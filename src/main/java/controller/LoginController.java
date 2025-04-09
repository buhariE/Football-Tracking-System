package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import user.ValidateUser;

public class LoginController {

    @FXML
    private Button loginButton;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLogin;

    @FXML
    private TextField usernameField;


    /**
     * Set up the window state
     */
    @FXML
    public void initialize() {
        // Simulate the button click when the user clicks Enter after entering their password
        passwordField.setOnAction(event -> {
            loginButton.fire(); // Simulates a button click
        });
    }

    /**
     * Handles the login button click event.
     * Retrieves user input from the username and password fields, validates the credentials against a CSV file,
     * and updates the login status label accordingly.
     *
     * @param actionEvent The event triggered by clicking the login button.
     * @throws Exception If any validation or file reading error occurs.
     */
    @FXML
    private void onLogin(javafx.event.ActionEvent actionEvent) throws Exception {

        // Get the input values from the username and password fields
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Validate credentials by checking them against the credentials.csv file
        boolean validation = ValidateUser.validateCredentials(username, password, "src/main/java/data/credentials.csv");

        if (validation) {
            // If credentials are valid, display a success message in green
            statusLogin.setText("Login Successful!");
            statusLogin.setStyle("-fx-text-fill: green");
        } else {
            // If credentials are invalid, show an error message
            statusLogin.setText("Your Username or Password is incorrect.");
        }
    }
}