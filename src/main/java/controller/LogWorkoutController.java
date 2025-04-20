package controller;

import data.DataStorage;
import data.PlayerPositions;
import data.Skills;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import user.Level;
import java.time.LocalDate;
import java.util.*;

/**
 * Controller class for the Log Workout screen.
 * <p>
 * Handles all interactions and logic related to logging a user's workout session,
 * including retrieving input data, validating fields, saving session data, and updating the UI accordingly.
 */
public class LogWorkoutController {

    // Logging input section
    @FXML private Pane logArea;
    @FXML private Label statusLabel;
    @FXML private ComboBox<String> logChoiceBox;

    // Exercise input fields and labels
    @FXML private Label exercise1, exercise1Label, exercise2, exercise2Label, exercise3, exercise3Label;
    @FXML private Label exercise4, exercise4Label, exercise5, exercise5Label;
    @FXML private TextField exercise1Data, exercise2Data, exercise3Data, exercise4Data, exercise5Data;

    // Stores the current user's username
    private String username;

    // Flag to temporarily suppress ComboBox change listener when resetting choice
    private boolean isResettingChoice = false;

    // Path to the user data CSV file
    String userFile = "src/main/java/data/users.csv";

    // List of skill areas associated with the user's position
    ObservableList<String> skillAreas;

    // Array for tracking validation errors in each of the 5 exercise fields (1 = error, 0 = valid)
    public int[] errors = {1, 1, 1, 1, 1};

    // Currently selected skill choice from ComboBox
    String logChoice = "";

    // Global flag indicating if a logging session is in progress
    public static boolean isActive = false;

    // List of currently logged exercises (used for validation and data handling)
    public static List<String> loggedDataList = new ArrayList<>();

    /**
     * Sets the current user and initializes the logging UI accordingly.
     *
     * <p>This method performs the following:
     * - Saves the username for local access
     * - Loads skill areas based on the user's workout plan
     * - Sets up the ComboBox with formatted skill choices
     * - Applies style customization to ComboBox items
     * - Sets up input validation for exercise durations
     * - Adds a listener for ComboBox selection changes that handles unsaved data
     *
     * @param username the name of the user who has logged in
     */
    public void setUsername(String username) {
        this.username = username;

        // Load the list of skill areas for the current user's position
        getSkillAreas();

        // Populate the ComboBox with these skill areas
        logChoiceBox.setItems(skillAreas);

        // Customize the appearance of the currently selected item in the ComboBox
        logChoiceBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                // Display default prompt if nothing is selected
                if (empty || item == null) {
                    setText("CHOOSE A SKILL");
                } else {
                    setText(item);
                }

                // Apply font and color styling
                setFont(Font.font("Avenir Next Condensed Demi Bold", FontWeight.NORMAL, 18));
                setTextFill(javafx.scene.paint.Color.WHITE);
                setStyle("-fx-background-color: #2C2C3E; -fx-alignment: CENTER;");
            }
        });

        // Customize the appearance of each dropdown item in the ComboBox
        logChoiceBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setTextFill(javafx.scene.paint.Color.WHITE);
                    setFont(Font.font("Avenir Next Condensed Demi Bold", FontWeight.NORMAL, 18));
                    setStyle("-fx-background-color: #2C2C3E; -fx-alignment: CENTER;");
                }
            }
        });

        // Retrieve the user's allowed workout duration (e.g., "20 minutes")
        String duration = userLocal().get("Duration");

        // Set up listeners to validate that user input does not exceed allowed duration
        validateTextFields(duration);

        // Add listener to handle when a user selects a different skill from the ComboBox
        logChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (isResettingChoice) {
                // If we’re programmatically resetting the selection, ignore this trigger
                isResettingChoice = false;
                isActive = false;
                loggedDataList.clear();
                return;
            }

            // If a valid skill is selected
            if (!newVal.equals("CHOOSE SKILL")) {
                // Prevent duplicate logs for the same skill on the same day
                if (duplicateLogAttempt(newVal)) {
                    statusLabel.setText("You already logged this skill today!\nPlease select another skill.");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    isActive = false;
                    logArea.setDisable(true);
                    clearLogTable();
                } else {
                    statusLabel.setText("");
                    logChoice = newVal;
                    logArea.setDisable(false); // Enable the input pane
                    isActive = true; // Mark that logging is in progress
                    onChoiceInterrupt(newVal, oldVal); // Handle unsaved data, if any
                }
            }
        });
    }

    @FXML
    public void initialize() {}

    /**
     * Retrieves a HashMap containing the current user's stored data from the user data file.
     *
     * @return a HashMap where keys are field names (e.g., "Duration", "WorkoutPlan") and values are the corresponding data for the user.
     */
    private HashMap<String, String> userLocal() {
        // Fetches user data from the CSV file based on the username
        return DataStorage.getUserDatahashMap(userFile, username);
    }



    /**
     * Populates the list of skill areas based on the user's workout plan position.
     *
     * <p>This method does the following:
     * - Retrieves the user's position from their workout plan data.
     * - Gets the corresponding list of skills for that position using PlayerPositions.
     * - Formats skill names (e.g., replaces underscores in "BALL_CONTROL" with a space for UI display).
     * - Converts the skills array into an observable list for use in UI components.
     */
    private void getSkillAreas() {
        // Retrieve the user's position from stored workout plan data (e.g., "Goalkeeper", "Midfielder")
        String positionString = userLocal().get("WorkoutPlan");

        // Get the array of skills associated with the position (as uppercase enum names)
        String[] skills = PlayerPositions.skillNames(positionString.toUpperCase());

        // Format any skill names (e.g., "BALL_CONTROL") to be more user-friendly (e.g., "BALL CONTROL")
        for (int i = 0; i < skills.length; i++) {
            if (skills[i].equals("BALL_CONTROL")) {
                skills[i] = skills[i].replace("_", " ");
            }
        }

        // Convert the array of skills into an observable list for use in ComboBox or ListView
        skillAreas = FXCollections.observableArrayList(skills);
    }



    /**
     * Triggered when the user clicks the "Save" button to log their workout session.
     *
     * @throws Exception if file operations during logging fail
     */
    @FXML
    private void onSaveExerciseHours() throws Exception {
        // Collect input from all exercise fields
        String[] inputs = {
                exercise1Data.getText(),
                exercise2Data.getText(),
                exercise3Data.getText(),
                exercise4Data.getText(),
                exercise5Data.getText()
        };

        // If every field is blank, prompt the user to fill something
        if (!hasUnsavedInput(inputs)) {
            statusLabel.setText("Please fill out all fields.");
            isActive = false;
            loggedDataList.clear();
            return;
        }

        // If any individual field is left blank, prompt the user to complete all
        for (String input : inputs) {
            if (input.isBlank()) {
                statusLabel.setText("Please complete all fields before saving.");
                return;
            }
        }

        // Extract duration from the format like "20 minutes"
        int duration = Integer.parseInt(userLocal().get("Duration").split(" ")[0]);

        // Save the logged data with the extracted duration and selected skill
        saveLoggedInfo(duration, logChoice);

        // Reset the form and confirm success to the user
        clearLogTable();
        statusLabel.setText("LOGGED SUCCESSFULLY FOR " + logChoice + "!");
        statusLabel.setStyle("-fx-text-fill: green;");
        logArea.setDisable(true);
        logChoiceBox.setValue("CHOOSE SKILL");
        isActive = false;
    }



    /**
     * Attaches input validation listeners to each of the five exercise text fields.
     * <p>
     * This method ensures:
     * <ul>
     *   <li>Only numeric input is accepted (non-digits are rejected).</li>
     *   <li>Input length does not exceed two characters.</li>
     *   <li>Input values do not exceed the user's allowed session duration.</li>
     * </ul>
     *
     * @param duration the maximum allowed duration (e.g., "20 minutes"), parsed for validation.
     */
    private void validateTextFields(String duration) {
        // Parse the duration string to extract the number of minutes (e.g., "20 minutes" → 20)
        int mins = Integer.parseInt(duration.split(" ")[0]);

        // Set up validation for exercise 1 input field
        exercise1Data.textProperty().addListener((obs, oldText, newText) -> {
            // If input contains non-digit characters, revert to previous valid text
            if (newText.matches(".*\\D+$")) {
                exercise1Data.setText(oldText);
            }
            // Limit input to 2 characters (to prevent excessive numbers)
            else if (newText.length() > 2) {
                exercise1Data.setText(newText.substring(0, 2));
            }
            // Input is numeric and within length, proceed to further validation
            else {
                statusLabel.setText("");
                validateLimit(newText, mins, exercise1, 0);
            }
        });

        // Validation for exercise 2
        exercise2Data.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > 2) {
                exercise2Data.setText(newText.substring(0, 2));
            } else if (newText.matches("\\D+$")) {
                exercise2Data.setText(oldText);
            } else {
                statusLabel.setText("");
                validateLimit(newText, mins, exercise2, 1);
            }
        });

        // Validation for exercise 3
        exercise3Data.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > 2) {
                exercise3Data.setText(newText.substring(0, 2));
            } else if (newText.matches("\\D+$")) {
                exercise3Data.setText(oldText);
            } else {
                statusLabel.setText("");
                validateLimit(newText, mins, exercise3, 2);
            }
        });

        // Validation for exercise 4
        exercise4Data.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > 2) {
                exercise4Data.setText(newText.substring(0, 2));
            } else if (newText.matches("\\D+$")) {
                exercise4Data.setText(oldText);
            } else {
                statusLabel.setText("");
                validateLimit(newText, mins, exercise4, 3);
            }
        });

        // Validation for exercise 5
        exercise5Data.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > 2) {
                exercise5Data.setText(newText.substring(0, 2));
            } else if (newText.matches("\\D+$")) {
                exercise5Data.setText(oldText);
            } else {
                statusLabel.setText("");
                validateLimit(newText, mins, exercise5, 4);
            }
        });
    }


    /**
     * Validates a single exercise duration input against the allowed limit.
     * <p>
     * This method ensures that:
     * <ul>
     *   <li>The input is numeric.</li>
     *   <li>The input does not exceed the specified duration limit.</li>
     *   <li>The error status and logged data are updated accordingly.</li>
     * </ul>
     *
     * @param input  the user-entered text for the duration field
     * @param limit  the maximum allowed duration in minutes
     * @param textF  the Label associated with the current exercise (used for messaging)
     * @param i      the index of the current exercise (used for updating the error array and data list)
     */
    private void validateLimit(String input, int limit, Label textF, int i) {
        try {
            // Attempt to parse the input text to an integer
            int inputInt = Integer.parseInt(input);

            // If input exceeds the allowed limit, flag an error
            if (inputInt > limit) {
                errors[i] = 1;
                statusLabel.setText("You have entered a duration exceeding " + limit + " minutes for " + textF.getText() + "!");
                statusLabel.setStyle("-fx-text-fill: red;");
            } else {
                // Valid input — clear error message and record the label name at the corresponding index
                statusLabel.setText("");
                loggedDataList.add(i, textF.getText());
                errors[i] = 0;
            }

        } catch (Exception e) {
            // Handle invalid input (e.g., empty or non-numeric)
            statusLabel.setText("");
            loggedDataList.remove(textF.getText()); // Remove the associated label if it was previously added
            errors[i] = 1; // Flag the input as invalid
        }
    }


    /**
     * Maps the selected skill to its corresponding exercise list and displays it in the UI.
     * <p>
     * This method:
     * <ul>
     *   <li>Converts display-friendly skill names (e.g., "BALL CONTROL") to enum format (e.g., "BALL_CONTROL").</li>
     *   <li>Retrieves the exercises and session duration associated with the skill.</li>
     *   <li>Loads the exercise names and allowed duration values into the logging form.</li>
     * </ul>
     *
     * @param exercise the skill selected by the user (e.g., "SHOOTING", "BALL CONTROL")
     */
    private void mapToLogTable(String exercise) {

        // Normalize skill name for enum matching
        if (exercise.equals("BALL CONTROL")) {
            exercise = exercise.replace(" ", "_");
        }

        // Get the user's allowed session duration (e.g., "20 minutes")
        String duration = userLocal().get("Duration");

        // Retrieve the exercises associated with the skill from the Skills enum
        String[] exercises = Skills.valueOf(exercise.toUpperCase()).getExercises();

        // Populate UI labels and input prompts
        loadExerciseColumn(exercises);
        loadLoggedHoursColumn(duration);
    }

    /**
     * Loads exercise names into the respective label fields for display.
     *
     * @param exercises an array of 5 exercise names to display
     */
    private void loadExerciseColumn(String[] exercises) {
        exercise1.setText(exercises[0]);
        exercise2.setText(exercises[1]);
        exercise3.setText(exercises[2]);
        exercise4.setText(exercises[3]);
        exercise5.setText(exercises[4]);
    }

    /**
     * Displays the allowed duration next to each exercise for reference.
     *
     * @param duration the user's allowed workout time (e.g., "20 minutes")
     */
    private void loadLoggedHoursColumn(String duration) {
        exercise1Label.setText("/ " + duration);
        exercise2Label.setText("/ " + duration);
        exercise3Label.setText("/ " + duration);
        exercise4Label.setText("/ " + duration);
        exercise5Label.setText("/ " + duration);
    }

    /**
     * Clears all fields and labels in the workout logging form.
     * <p>Used when resetting the form or after successfully logging data.
     */
    private void clearLogTable() {
        // Reset exercise name labels
        exercise1.setText("...");
        exercise2.setText("...");
        exercise3.setText("...");
        exercise4.setText("...");
        exercise5.setText("...");

        // Clear all input fields
        exercise1Data.clear();
        exercise2Data.clear();
        exercise3Data.clear();
        exercise4Data.clear();
        exercise5Data.clear();

        // Reset duration labels
        exercise1Label.setText("/ ...");
        exercise2Label.setText("/ ...");
        exercise3Label.setText("/ ...");
        exercise4Label.setText("/ ...");
        exercise5Label.setText("/ ...");
    }

    /**
     * Checks if the user has already logged the given skill today.
     * <p>
     * Prevents duplicate logging by comparing today's date with the last saved log date.
     *
     * @param skill the skill name to check (e.g., "SHOOTING")
     * @return true if the skill was already logged today; false otherwise
     */
    private boolean duplicateLogAttempt(String skill) {
        try {
            // Get the log entry string from user data (e.g., "SHOOTING: 90% 2025-04-16")
            String skillLogOnFile = "";
            if(skill.equals("BALL CONTROL")) {
                skillLogOnFile = userLocal().get("BALL-CONTROL").split(" ")[1];
            } else {
                skillLogOnFile = userLocal().get(skill).split(" ")[1];
            }


            // Get today's date
            LocalDate today = LocalDate.now();

            // Parse the log date from stored data
            LocalDate logDate = LocalDate.parse(skillLogOnFile);

            // Return true if user already logged this skill today
            return logDate.isEqual(today);
        } catch (Exception e) {
            // No log found or parsing failed — assume not logged yet
            return false;
        }
    }


    /**
     * Saves the logged workout information for a specific skill.
     * <p>
     * This method:
     * <ul>
     *   <li>Retrieves and parses user-entered durations for each of the 5 exercises.</li>
     *   <li>Calculates the completion percentage based on total duration allowed.</li>
     *   <li>Updates both the skill-specific log and the total logged hours in the user data file.</li>
     * </ul>
     *
     * @param duration the expected total duration for the workout session (e.g., 20 minutes)
     * @param skill    the name of the skill being logged (e.g., "SHOOTING")
     */
    private void saveLoggedInfo(int duration, String skill) {
        try {
            double[] loggedMins = new double[5];
            double cumulative = 0;

            // Retrieve previously logged hours from file, default to 0 if empty
            String loggedHoursFromFile = DataStorage.getUserDirect(userFile, username, "LoggedHours");
            if (loggedHoursFromFile == null || loggedHoursFromFile.equals("N/A")) {
                loggedHoursFromFile = "0";
            }
            double loggedHours = Double.parseDouble(loggedHoursFromFile);

            // Parse durations entered by user into an array
            loggedMins[0] = Double.parseDouble(exercise1Data.getText());
            loggedMins[1] = Double.parseDouble(exercise2Data.getText());
            loggedMins[2] = Double.parseDouble(exercise3Data.getText());
            loggedMins[3] = Double.parseDouble(exercise4Data.getText());
            loggedMins[4] = Double.parseDouble(exercise5Data.getText());

            // Calculate completion % and total hours logged
            for (double min : loggedMins) {
                cumulative += (min / duration); // e.g., 10/20 = 0.5
                loggedHours += min;
            }

            cumulative /= loggedMins.length;  // average of the 5 exercise completion ratios
            cumulative *= 100;                // convert to percentage

            String loggedDate = LocalDate.now().toString(); // today's date

            // Update total hours logged
            DataStorage.updateUserInfo(username,
                    String.format("LoggedHours: %.2f", loggedHours),
                    userFile, "LoggedHours");

            levelTrackerDynamic();

            // Save skill log in format: "Skill: 85.0% 2025-04-16"
            if(skill.equals("BALL CONTROL")) {
                logCumulative("BALL-CONTROL",loggedDate,cumulative);
            } else {
                logCumulative(skill,loggedDate,cumulative);
            }


        } catch (Exception e) {
            // Silently fail; could be improved with logging or error alerts
        }
    }


    /**
     * Displays a confirmation popup when the user tries to leave with unsaved logging data.
     * <p>
     * If the user confirms, it clears the logging state and resets relevant flags.
     * Otherwise, it keeps the logging session active.
     */
    public static void onLeavePopUp() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("You have unsaved data in Logging Exercise.");
        alert.setContentText("Are you sure you want to quit logging?");

        // Define Yes and No buttons
        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        // Only show popup if a log session is active and has unsaved data
        if (isActive && !loggedDataList.isEmpty()) {
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == yesButton) {
                isActive = false;
                loggedDataList.clear(); // Abandon changes
            } else {
                alert.close(); // Continue editing
            }
        }
    }


    /**
     * Handles the scenario where a user attempts to switch workout skills while a logging session is in progress.
     * If unsaved data is detected, the user is prompted to confirm whether they want to discard it.
     *
     *
     * @param newVal the new skill the user tried to select
     * @param oldVal the previously selected skill (used for confirmation and potential reversion)
     */
    private void onChoiceInterrupt(String newVal, String oldVal) {
        // Collect all exercise field values
        String[] inputs = {
                exercise1Data.getText(),
                exercise2Data.getText(),
                exercise3Data.getText(),
                exercise4Data.getText(),
                exercise5Data.getText()
        };

        // Check if there is any unsaved data in the fields
        if (hasUnsavedInput(inputs)) {
            // Ask user if they want to discard their changes
            if (confirmDiscard(oldVal)) {
                isActive = false;               // Reset logging state
                loggedDataList.clear();         // Clear any logged data
                clearLogTable();                // Clear UI table
                mapToLogTable(newVal);          // Load the new skill's data
            } else {
                // User cancelled — revert selection back to the old skill
                isResettingChoice = true;
                logChoiceBox.setValue(oldVal);
            }
        } else {
            // No unsaved data — just switch to the new skill
            clearLogTable();
            mapToLogTable(newVal);
        }
    }


    /**
     * Checks if any of the provided input fields contain non-blank text.
     * Used to detect whether the user has entered any unsaved logging data.
     *
     * @param inputs an array of String inputs representing the exercise fields
     * @return true if at least one input field is non-blank; false if all are empty
     */
    private boolean hasUnsavedInput(String[] inputs) {
        for (String input : inputs) {
            if (!input.isBlank()) return true; // At least one field has data
        }
        return false; // All fields are empty
    }

    /**
     * Displays a confirmation dialog to the user if they attempt to leave a logging session
     * that contains unsaved data. If the user confirms, returns true to proceed with discarding.
     *
     * @param skillName the name of the skill currently being logged (used in the alert message)
     * @return true if the user agrees to discard changes; false if the user cancels
     */
    private boolean confirmDiscard(String skillName) {
        // Create confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setHeaderText("You have unsaved data in Logging " + skillName + ".");
        alert.setContentText("Are you sure you want to quit logging?");

        // Define Yes and No buttons
        ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yes, no);

        // Wait for user's decision and return accordingly
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yes;
    }

    /**
     * Stores the date when the user first logged any workout activity.
     * <p>
     * This field is only set once per user. If the date is already stored,
     * it does nothing. Otherwise, it creates a new key `FirstLoggedDate` in the user file.
     *
     * @param loggedDate the date to record as the user's first logging activity (in yyyy-MM-dd format)
     * @throws Exception if file access or update fails
     */
    private void firstLoggedDate(String loggedDate) throws Exception {
        // Check if the user's data file already has a FirstLoggedDate field
        if (!DataStorage.userDataExists(userFile, username, "FirstLoggedDate")) {
            String newInfo = "FirstLoggedDate: " + loggedDate;

            // Update user data file with the first logging date
            DataStorage.updateUserInfo(username, newInfo, userFile, "FirstLoggedDate");
        }
    }


    /**
     * Logs the cumulative progress percentage for a specific skill.
     * <p>
     * If the skill has already been logged before, the new value is averaged with the existing one.
     * Otherwise, it sets the value as the first entry and records the first logged date.
     *
     * @param skill      the skill name being logged (e.g., "SHOOTING")
     * @param loggedDate the current date in yyyy-MM-dd format
     * @param cumulative the completion percentage for the current session
     * @throws Exception if file operations fail
     */
    private void logCumulative(String skill, String loggedDate, double cumulative) throws Exception {
        // If the user has logged this skill before, calculate the new average
        if (DataStorage.userDataExists(userFile, username, skill)) {
            // Extract the previously stored percentage (e.g., "45.2% 2025-04-12")
            double oldCumulative = Double.parseDouble(
                    userLocal().get(skill).split(" ")[0].replace("%", "")
            );

            // Average the new and old cumulative values
            double averaged = (cumulative + oldCumulative) / 2;

            // Update the stored entry with the new average and date
            DataStorage.updateUserInfo(
                    username,
                    String.format("%s: %.2f%% %s", skill, averaged, loggedDate),
                    userFile,
                    skill
            );
        } else {
            // First time logging this skill — store the date and the current value
            firstLoggedDate(loggedDate);

            DataStorage.updateUserInfo(
                    username,
                    String.format("%s: %.2f%% %s", skill, cumulative, loggedDate),
                    userFile,
                    skill
            );
        }
    }

    /**
     * Tracks and dynamically updates a user's level based on their logged hours.
     * <p>
     * This method checks if the specified user has an existing starting level and determines if their logged hours
     * surpass the milestone required for a level upgrade. If the milestone is exceeded, the user's level is upgraded
     * and their starting level information in the user data file is updated.
     *
     * @throws Exception If an error occurs while reading or writing to the user file.
     */
    public void levelTrackerDynamic() throws Exception {
        // Check if the user has a "StartingLevel" information in the data file
        boolean levelFound = DataStorage.userDataExists(userFile, username, "StartingLevel");
        // Retrieve the user's logged hours from the data file
        String loggedHrsString = DataStorage.getUserDirect(userFile, username, "LoggedHours");

        // Proceed only if a level is found and logged hours are not null
        if (levelFound && loggedHrsString != null) {
            // Retrieve the user's current level as a string
            String levelString = DataStorage.getUserDirect(userFile, username, "StartingLevel").trim();
            // Convert logged hours to a numeric value
            double loggedHours = Double.parseDouble(loggedHrsString);
            // Get the current level as a `Level` object
            Level level = Level.valueOf(levelString);

            // Check if logged hours surpass the current level's milestone for an upgrade
            if (loggedHours > level.getMilestone()) {
                // Calculate the next level
                Level newLevel = Level.nextLevel(level.getID());
                assert newLevel != null; // Ensure the next level is valid (not null)

                // Prepare the string to update the "StartingLevel" in the user data file
                String newLevelString = String.format("StartingLevel: %s", newLevel.name());
                // Update the user data with the new StartingLevel
                DataStorage.updateUserInfo(username, newLevelString, userFile, "StartingLevel");
            }


        }

    }

}
