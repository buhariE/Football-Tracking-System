package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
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
    private void onLogin(ActionEvent actionEvent) throws Exception {

        // Get the input values from the username and password fields
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Check if either field is empty
        if (username.isEmpty() || password.isEmpty()) {
            statusLogin.setText("Please enter both username and password.");
            return;
        }

        // Validate credentials by checking them against the credentials.csv file
        boolean validation = ValidateUser.validateCredentials(username, password, "src/main/java/data/credentials.csv");

        if (validation) {

            // Load the Dashboard.fxml layout file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Dashboard.fxml"));
            Parent root = loader.load();

            // Get the controller instance and pass the logged-in username to it
            DashboardController controller = loader.getController();
            controller.setUsername(username); // triggers personalized dashboard setup

            // Create a new Stage (window) for the dashboard
            Stage stage = new Stage();
            stage.setTitle("Dashboard"); // Set the window title
            stage.setScene(new Scene(root, 1280, 720)); // Set size and attach the layout
            stage.setResizable(false); // Make dashboard window non-resizable
            stage.show(); // Display the dashboard

            // Close the current login window
            ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
        }
        else{
            statusLogin.setText("Username and Password don't match.");
        }
    }

    /**
     * Handles the "Create one!" hyperlink/button action from the login screen.
     * Loads the first sign-up window in a new stage, and hides the current login window.
     *
     * @param event The ActionEvent triggered by clicking the "Create one!" link.
     * @throws Exception If loading the FXML file fails.
     */
    @FXML
    private void onCreateOne(ActionEvent event) throws Exception {
        // Load the first signup screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Signup1.fxml"));
        Parent root = loader.load();

        // Set up and show the signup window
        Stage stage = new Stage();
        stage.setTitle("Create Account");
        stage.setScene(new Scene(root));
        stage.show();

        // Close the current login window
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}