package controller;

import data.DataStorage;
import data.Frequency;
import data.PlayerPositions;
import user.SignupData;
import javafx.event.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
import user.Level;
import user.User;
import user.ValidateUser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SignupController {

    // Signup input fields
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField, rePasswordField;

    // Status labels for signup steps
    @FXML private Label statusSignup1, statusSignup2, statusSignup3;

    // Choice boxes for user preferences
    @FXML private ChoiceBox<Level> currentLevelChoiceBox, goalLevelChoiceBox;
    @FXML private ChoiceBox<PlayerPositions> positionChoiceBox;
    @FXML private ChoiceBox<Frequency> frequencyChoiceBox;
    @FXML private ChoiceBox<Integer> daysChoiceBox, durationChoiceBox;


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

        // Store the username and password(hashed) tentatively
        SignupData.setUsername(username);
        SignupData.setHashedPassword(password);

        nextSignup1(event);
    }


    /**
     * Loads the specified FXML screen and opens it in a new stage.
     * Closes the current window after loading the new one.
     *
     * @param event     The ActionEvent triggered by the user (e.g., button click).
     * @param fxmlFile  The FXML file to load (e.g., "Signup2.fxml").
     * @param title     The title to display in the new window.
     * @throws IOException If the FXML file cannot be loaded.
     */
    private void loadNext(ActionEvent event, String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();

        // Close the current window (e.g., previous step)
        ((Node) event.getSource()).getScene().getWindow().hide();
    }

    /**
     * Proceeds from Signup Step 1 to Step 2.
     *
     * @param event The ActionEvent triggered by clicking the "Next" button on Signup1.
     * @throws IOException If the FXML file for Signup2 cannot be loaded.
     */
    @FXML
    private void nextSignup1(ActionEvent event) throws IOException {
        loadNext(event, "Signup2.fxml", "Create Account");
    }

    /**
     * Handles the transition from Signup Step 2 to Step 3.
     * Validates that both current and goal levels are selected before proceeding.
     *
     * @param event The ActionEvent triggered by clicking the "Next" button on Signup2.
     * @throws IOException If the FXML file for Signup3 cannot be loaded.
     */
    @FXML
    private void nextSignup2(ActionEvent event) throws IOException {
        Level currentLevel = currentLevelChoiceBox.getValue();
        Level goalLevel = goalLevelChoiceBox.getValue();

        // Validate current level selection
        if (currentLevel == null) {
            statusSignup2.setText("Please select your current level");
            return;
        }

        // Validate goal level selection (unless user is already advanced)
        if (goalLevel == null && !(currentLevel.equals(Level.ADVANCED))) {
            statusSignup2.setText("Please select your goal level.");
            return;
        }

        // Store current level and goal level tentatively
        SignupData.setCurrentLevel(currentLevel);
        SignupData.setGoalLevel(goalLevel);

        loadNext(event, "Signup3.fxml", "Create Account");
    }

    /**
     * Handles the final step of the signup process.
     * Collects all user input, validates it, creates a complete User object,
     * stores credentials and user data, and navigates back to the login screen.
     *
     * @param event The ActionEvent triggered by clicking the final "Next" button.
     */
    @FXML
    private void nextSignup3(ActionEvent event) {
        try {
            // Retrieve data from earlier signup steps
            String username = SignupData.getUsername();
            String password = SignupData.getHashedPassword();
            Level currentLevel = SignupData.getCurrentLevel();
            Level goalLevel = SignupData.getGoalLevel();

            // Get selections from the current screen
            PlayerPositions position = positionChoiceBox.getValue();
            Frequency frequency = frequencyChoiceBox.getValue();
            Integer days = daysChoiceBox.getValue();
            Integer duration = durationChoiceBox.getValue();

            // Validate required fields
            if (position == null || frequency == null || duration == null ||
                    (frequency != Frequency.DAILY && days == null)) {
                statusSignup3.setText("At least one of the fields is empty.");
                return;
            }

            // Create and populate the User object
            User user;
            if (currentLevel == Level.ADVANCED) {
                user = new User(username, currentLevel.toString(), currentLevel.toString());
            } else {
                user = new User(username, currentLevel.toString(), goalLevel.toString());
            }
            user.setPosition(position.toString());

            // Store DAILY without any days and other frequencies with days
            if (frequency == Frequency.DAILY) {
                user.setWorkoutFrequency(frequency.toString());
            } else {
                user.setWorkoutFrequency(frequency + " (" + days + " days)");
            }
            user.setDuration(duration + " minutes");

            // Save user and credentials
            DataStorage storage = new DataStorage("src/main/java/data/users.csv");
            boolean success = storage.addUser(user);

            ValidateUser.storeCredentials(username, password, "src/main/java/data/credentials.csv");

            // After the user is added, go back to log in to prompt the user for username and password
            if (success) {
                SignupData.clear();
                backToLogin(event);
            }else{
                statusSignup3.setText("There was an error when adding the user.");
            }

        } catch (Exception e) {
            e.printStackTrace(); // Log any errors during Sign Up
            statusSignup3.setText("Something went wrong.");
        }
    }


    /**
     * Loads a new FXML scene into a fresh stage and closes the current window.
     *
     * @param event     The ActionEvent triggered by the user (e.g., button click).
     * @param fxmlFile  The name of the FXML file to load (e.g., "Login.fxml").
     * @param title     The title to display in the new window.
     * @throws IOException If the FXML file cannot be loaded.
     */
    protected static void goBack(ActionEvent event, String fxmlFile, String title) throws IOException {
        // Load the FXML layout
        Parent root = FXMLLoader.load(SignupController.class.getResource(fxmlFile));

        // Set up and show the new stage with the specified scene and title
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setResizable(false);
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

        // Apply custom font to the content text
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-font-family: 'Avenir Next Condensed Demi Bold'; -fx-font-size: 14px;");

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
            - Must include at least one uppercase letter, \n  one lowercase letter, and one number
            - Must include at least one special character
            """);

        // Apply custom font to the content text
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-font-family: 'Avenir Next Condensed Demi Bold'; -fx-font-size: 14px;");

        // Display the alert and wait for user to close it
        alert.showAndWait();
    }


    /**
     * Sets up the current level and goal level ChoiceBoxes.
     * Adds a listener to populate goal levels dynamically based on current level selection.
     */
    private void setupLevels() {
        // Ensure both ChoiceBoxes exist in the current FXML
        if (currentLevelChoiceBox != null && goalLevelChoiceBox != null) {

            // Populate current level options
            currentLevelChoiceBox.getItems().addAll(Level.BEGINNER, Level.INTERMEDIATE, Level.ADVANCED);

            // Initially disable goal level ChoiceBox until current level is selected
            goalLevelChoiceBox.setDisable(true);

            // Listener to dynamically adjust goal level choices
            currentLevelChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                goalLevelChoiceBox.getItems().clear();
                goalLevelChoiceBox.setDisable(true);

                if (newVal == null) return;

                // Determine allowed goal levels based on current selection
                switch (newVal) {
                    case Level.BEGINNER -> {
                        goalLevelChoiceBox.setDisable(false);
                        goalLevelChoiceBox.getItems().addAll(Level.INTERMEDIATE, Level.ADVANCED);
                    }
                    case Level.INTERMEDIATE -> {
                        goalLevelChoiceBox.setDisable(false);
                        goalLevelChoiceBox.getItems().add(Level.ADVANCED);
                    }
                }
            });
        }
    }


    /**
     * Populates the position ChoiceBox with predefined player positions.
     */
    private void setPositionChoiceBox() {
        if (positionChoiceBox != null) {
            positionChoiceBox.getItems().addAll(
                    PlayerPositions.ATTACKING,
                    PlayerPositions.DEFENDING,
                    PlayerPositions.GOALKEEPING
            );
        }
    }


    /**
     * Populates the frequency ChoiceBox with available training frequencies.
     */
    private void setFrequencyChoiceBox() {
        if (frequencyChoiceBox != null) {
            frequencyChoiceBox.getItems().addAll(
                    Frequency.DAILY,
                    Frequency.WEEKLY,
                    Frequency.BIWEEKLY,
                    Frequency.MONTHLY
            );
        }
    }


    /**
     * Sets up a listener on the frequency ChoiceBox.
     * Dynamically populates the days ChoiceBox based on the selected frequency using a numeric range (e.g., 1–7 for weekly).
     */
    private void setDaysChoiceBoxListener() {
        if (frequencyChoiceBox != null && daysChoiceBox != null) {
            frequencyChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                daysChoiceBox.getItems().clear();
                daysChoiceBox.setDisable(true);

                if (newVal == null) return;

                // Dynamically generate number range based on selected frequency
                switch (newVal) {
                    case Frequency.WEEKLY -> {
                        daysChoiceBox.setDisable(false);
                        daysChoiceBox.getItems().addAll(generateDayNumbers(Frequency.WEEKLY.getDays()));
                    }
                    case Frequency.BIWEEKLY -> {
                        daysChoiceBox.setDisable(false);
                        daysChoiceBox.getItems().addAll(generateDayNumbers(Frequency.BIWEEKLY.getDays()));
                    }
                    case Frequency.MONTHLY -> {
                        daysChoiceBox.setDisable(false);
                        daysChoiceBox.getItems().addAll(generateDayNumbers(Frequency.MONTHLY.getDays()));
                    }
                }
            });
        }
    }


    /**
     * Populates the duration ChoiceBox with fixed session durations (in minutes).
     */
    private void setDurationChoiceBox() {
        if (durationChoiceBox != null) {
            durationChoiceBox.setDisable(false);
            durationChoiceBox.getItems().addAll(5, 10, 15, 20, 25, 30);
        }
    }


    /**
     * Generates a list of integers from 1 to the given maxDay value.
     * Used to populate the days ChoiceBox with options based on frequency.
     *
     * @param maxDay The maximum number of days to generate (e.g., 7, 14, 30).
     * @return A list of integers from 1 to maxDay.
     */
    private List<Integer> generateDayNumbers(int maxDay) {
        List<Integer> days = new ArrayList<>();
        for (int i = 1; i <= maxDay; i++) {
            days.add(i);
        }
        return days;
    }


    /**
     * Initializes the sign-up screen (Step 2) by populating all relevant ChoiceBoxes and
     * setting up listeners to create dynamic behavior based on user selections.
     * Ensures all fields are safely initialized to avoid null pointer issues.
     */
    @FXML
    public void initialize() {
        setupLevels();               // Set up current and goal level interaction
        setPositionChoiceBox();      // Set available player positions
        setFrequencyChoiceBox();     // Set available training frequencies
        setDaysChoiceBoxListener();  // Attach logic to generate days based on frequency
        setDurationChoiceBox();      // Set fixed workout duration options
    }
}
