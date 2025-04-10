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
    private Label statusSignup1;

    @FXML
    private Label statusSignup2;

    @FXML
    private Label statusSignup3;

    @FXML
    private TextField usernameField;

    @FXML
    private ChoiceBox<String> currentLevelChoiceBox;

    @FXML
    private ChoiceBox<String> goalLevelChoiceBox;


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

        if (ValidateUser.checkDuplicateUsername("src/main/java/data/users.csv", username)){
            statusSignup1.setText("Username already exists.");
            return;
        };

        int validateUsername = ValidateUser.validateUsername(username);
        int validatePassword = ValidateUser.validatePassword(password);

        // Handle username validation results
        switch (validateUsername) {
            case 1:
                statusSignup1.setText("Username is empty.");
                return;
            case 2:
                statusSignup1.setText("Username can't start with a number.");
                return;
            case 3:
                statusSignup1.setText("Invalid characters in username.");
                return;
            case 4:
                statusSignup1.setText("Username too short (min 4 chars).");
                return;
        }

        // Handle password validation results
        switch (validatePassword) {
            case 1:
                statusSignup1.setText("Password is empty.");
                return;
            case 2:
                statusSignup1.setText("Password length must be 8–20.");
                return;
            case 3:
                statusSignup1.setText("Password is missing uppercase letter.");
                return;
            case 4:
                statusSignup1.setText("Password is missing lowercase letter.");
                return;
            case 5:
                statusSignup1.setText("Password is missing a number.");
                return;
            case 6:
                statusSignup1.setText("Password is missing special char.");
                return;
        }

        // Check if password and re-entered password match
        if (!password.equals(rePassword)) {
            statusSignup1.setText("Passwords don't match.");
            return;
        }
    }

    private void loadNext(ActionEvent event, String fxmlFile, String title) throws IOException {
        // Load the second signup screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Parent root = loader.load();

        // Set up and show the signup window
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();

        // Close the current login window
        ((Node) event.getSource()).getScene().getWindow().hide();
    }

    @FXML
    private void nextSignup2(ActionEvent event) throws IOException {
        loadNext(event, "Signup2.fxml", "Create Account");
    }

    @FXML
    private void nextSignup3(ActionEvent event) throws IOException {

        String currentLevel = currentLevelChoiceBox.getValue();
        String goalLevel = goalLevelChoiceBox.getValue();

        // Check if at least one is not selected
        if (currentLevel == null) {
            statusSignup2.setText("Please select your current level");
            return;
        }

        // Check if goal level is selected (only applies if current is not ADVANCED)
        if (!(currentLevel.equals("ADVANCED")) && goalLevel == null) {
            statusSignup2.setText("Please select your goal level.");
            return;
        }

        loadNext(event, "Signup3.fxml", "Create Account");
    }


    /**
     * Loads a new FXML scene into a fresh stage and closes the current window.
     *
     * @param event     The ActionEvent triggered by the user (e.g., button click).
     * @param fxmlFile  The name of the FXML file to load (e.g., "Login.fxml").
     * @param title     The title to display in the new window.
     * @throws IOException If the FXML file cannot be loaded.
     */
    private void goBack(ActionEvent event, String fxmlFile, String title) throws IOException {
        // Load the FXML layout
        Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));

        // Set up and show the new stage with the specified scene and title
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();

        // Close the current window
        ((Node) event.getSource()).getScene().getWindow().hide();
    }


    /**
     * Handles the back button action to return to the login screen.
     *
     * @param event The ActionEvent triggered by clicking the back button.
     * @throws IOException If the FXML file for the login screen cannot be loaded.
     */
    @FXML
    private void backToLogin(ActionEvent event) throws IOException {
        goBack(event, "Login.fxml", "Login");
    }

    /**
     * Handles the back button action to return to the first sign-up step.
     *
     * @param event The ActionEvent triggered by clicking the back button.
     * @throws IOException If the FXML file for the first sign-up step cannot be loaded.
     */
    @FXML
    private void backToSignup1(ActionEvent event) throws IOException {
        goBack(event, "Signup1.fxml", "Create Account");
    }

    /**
     * Handles the back button action to return to the second sign-up step.
     *
     * @param event The ActionEvent triggered by clicking the back button.
     * @throws IOException If the FXML file for the first sign-up step cannot be loaded.
     */
    @FXML
    private void backToSignup2(ActionEvent event) throws IOException {
        goBack(event, "Signup2.fxml", "Create Account");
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


    /**
     * Initializes the sign-up screen (Step 2) with dynamic behavior for current level and goal level selection.
     * This method checks if the required ChoiceBoxes are present in the current FXML file before applying logic
     * to avoid null pointer exceptions.
     */
    @FXML
    public void initialize() {
        // Ensure both ChoiceBoxes exist in the current FXML
        if (currentLevelChoiceBox != null && goalLevelChoiceBox != null) {

            // Populate current level options
            currentLevelChoiceBox.getItems().addAll("BEGINNER", "INTERMEDIATE", "ADVANCED");

            // Disable goal level initially until a current level is selected
            goalLevelChoiceBox.setDisable(true);

            // Add a listener to update goal level options based on current level selection
            currentLevelChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                // Clear previous goal level options and disable the box
                goalLevelChoiceBox.getItems().clear();
                goalLevelChoiceBox.setDisable(true);

                // Return early if nothing is selected
                if (newVal == null) return;

                // Enable and set valid goal level options based on current selection
                switch (newVal) {
                    case "BEGINNER" -> {
                        goalLevelChoiceBox.setDisable(false);
                        goalLevelChoiceBox.getItems().addAll("INTERMEDIATE", "ADVANCED");
                    }
                    case "INTERMEDIATE" -> {
                        goalLevelChoiceBox.setDisable(false);
                        goalLevelChoiceBox.getItems().add("ADVANCED");
                    }
                }
            });
        }
    }

}
