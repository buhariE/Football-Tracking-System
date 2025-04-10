package controller;

import javafx.event.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
import user.ValidateUser;

import java.io.IOException;

public class SignupController {

    @FXML
    private Button nextButton;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField rePasswordField;

    @FXML
    private Label statusSignup;

    @FXML
    private TextField usernameField;


    /**
     * Handles the "Next" button action on the sign-up form.
     * Validates the username and password inputs using username/password requirements.
     * If all validations pass, prepares for the next step in the sign-up process.
     *
     * @param event The ActionEvent triggered by clicking the "Next" button.
     * @throws Exception If an unexpected error occurs during processing.
     */
    @FXML
    private void onSignup(ActionEvent event) throws Exception {

        String username = usernameField.getText();
        String password = passwordField.getText();
        String rePassword = rePasswordField.getText();

        int validateUsername = ValidateUser.validateUsername(username);
        int validatePassword = ValidateUser.validatePassword(password);

        // Handle username validation results
        switch (validateUsername) {
            case 1:
                statusSignup.setText("Username is empty.");
                return;
            case 2:
                statusSignup.setText("Username can't start with a number.");
                return;
            case 3:
                statusSignup.setText("Invalid characters in username.");
                return;
            case 4:
                statusSignup.setText("Username too short (min 4 chars).");
                return;
        }

        // Handle password validation results
        switch (validatePassword) {
            case 1:
                statusSignup.setText("Password is empty.");
                return;
            case 2:
                statusSignup.setText("Password length must be 8–20.");
                return;
            case 3:
                statusSignup.setText("Password is missing uppercase letter.");
                return;
            case 4:
                statusSignup.setText("Password is missing lowercase letter.");
                return;
            case 5:
                statusSignup.setText("Password is missing a number.");
                return;
            case 6:
                statusSignup.setText("Password is missing special char.");
                return;
        }

        // Check if password and re-entered password match
        if (!password.equals(rePassword)) {
            statusSignup.setText("Passwords don't match.");
            return;
        }

        statusSignup.setText("Nice!");

        // TODO: When the user clicks Next, it takes the user to the next step of the signup.
    }


    /**
     * Handles the back button action on the sign-up screen.
     * Loads the login screen in a new stage and closes the current sign-up window.
     *
     * @param event The ActionEvent triggered by clicking the back button.
     * @throws IOException If the FXML file for the login screen cannot be loaded.
     */
    @FXML
    private void backToLogin(ActionEvent event) throws IOException {
        // Load the login screen FXML
        Parent loginRoot = FXMLLoader.load(getClass().getResource("Login.fxml"));

        // Create a new stage and show the login scene
        Stage stage = new Stage();
        stage.setTitle("Login");
        stage.setScene(new Scene(loginRoot));
        stage.show();

        // Close the current (sign-up) window
        ((Node) event.getSource()).getScene().getWindow().hide();
    }


    /**
     * Displays a help popup with the username requirements which is triggered when the user clicks the username help button ("?").
     */
    @FXML
    private void onUsernameHelp() {
        // Create and configure the alert dialog
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Username Help");
        alert.setHeaderText("Username Requirements");
        alert.setContentText("""
            - Must not be empty
            - Must not start with a number
            - Must only have letters, numbers, and underscores
            - Must be at least 4 characters long
            """);

        // Display the alert and wait for user to close it
        alert.showAndWait();
    }

    /**
     * Displays a help popup with the password requirements which is triggered when the user clicks the password help button ("?").
     */
    @FXML
    private void onPasswordHelp() {
        // Create and configure the alert dialog
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Password Help");
        alert.setHeaderText("Password Requirements");
        alert.setContentText("""
            - Must not be empty
            - Must be 8–20 characters long
            - Must include at least one uppercase letter, one lowercase letter, and one number
            - Must include at least one special character
            """);

        // Display the alert and wait for user to close it
        alert.showAndWait();
    }


    @FXML
        public void initialize() {
    }
}
