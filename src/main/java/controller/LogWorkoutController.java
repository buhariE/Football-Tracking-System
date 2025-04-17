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

import java.time.LocalDate;
import java.util.*;

public class LogWorkoutController {


    private String username;

    String userFile = "src/main/java/data/users.csv";

    ObservableList<String> skillAreas;

    private int[] errors = {1,1,1,1,1};

    String logChoice = "";


    public void setUsername(String username) {

        this.username = username;

        getSkillAreas();

        logChoiceBox.setItems(skillAreas);

        // Customize the appearance of the selected item in the ComboBox
        logChoiceBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                // Show default prompt text if nothing is selected
                if (empty || item == null) {
                    setText("CHOOSE A SKILL");
                } else {
                    setText(item);
                }

                // Apply consistent styling: white text, custom font, and dark background
                setFont(Font.font("Avenir Next Condensed Demi Bold", FontWeight.NORMAL, 18));
                setTextFill(javafx.scene.paint.Color.WHITE);
                setStyle("-fx-background-color: #2C2C3E; -fx-alignment: CENTER;");
            }
        });

        // Customize the appearance of each item in the dropdown list of the ComboBox
        logChoiceBox.setCellFactory(lv -> {
            return new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);

                    // If item is empty or null, leave it blank; otherwise apply visual formatting
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);
                        setTextFill(javafx.scene.paint.Color.WHITE);
                        setFont(Font.font("Avenir Next Condensed Demi Bold", FontWeight.NORMAL, 18));
                        setStyle("-fx-background-color: #2C2C3E; -fx-alignment: CENTER;");
                    }
                }
            };
        });


        String duration = userLocal().get("Duration");

        validateTextFields(duration);

        logChoiceBox.getSelectionModel().selectedItemProperty().addListener(

            // If a valid skill is selected
            if (!newVal.equals("CHOOSE SKILL")) {
                // Prevent duplicate logs for the same skill on the same day
                if (duplicateLogAttempt(newVal)) {
                    statusLabel.setText("You already logged this skill today!\nPlease select another skill.");
                    statusLabel.setStyle("-fx-text-fill: red;");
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

    @FXML
    Pane logArea;

    @FXML
    Label statusLabel;

    @FXML
    ComboBox<String> logChoiceBox;


    @FXML
    Label exercise1;

    @FXML
    TextField exercise1Data;

    @FXML
    Label exercise1Label;

    @FXML
    Label exercise2;

    @FXML
    TextField exercise2Data;

    @FXML
    Label exercise2Label;

    @FXML
    Label exercise3;

    @FXML
    TextField exercise3Data;

    @FXML
    Label exercise3Label;

    @FXML
    Label exercise4;

    @FXML
    TextField exercise4Data;

    @FXML
    Label exercise4Label;

    @FXML
    Label exercise5;

    @FXML
    TextField exercise5Data;

    @FXML
    Label exercise5Label;


    private HashMap<String, String> userLocal() {
        return DataStorage.getUserDatahashMap("src/main/java/data/users.csv", username);
    }


    private void getSkillAreas() {
        String positionString = userLocal().get("WorkoutPlan");

        String[] skills = PlayerPositions.skillNames(positionString.toUpperCase());

        for (int i=0; i<skills.length; i++) {

            if(skills[i].equals("BALL_CONTROL")) {

                skills[i] = skills[i].replace("_", " ");

            }
        }

        skillAreas = FXCollections.observableArrayList(skills);

    }


    /**
     * Triggered when the user clicks the save button to log their workout session.
     * <p>
     * This method:
     * - Checks whether all or some of the exercise input fields are filled
     * - Displays appropriate warnings if fields are incomplete
     * - If all fields are filled, proceeds to save the data:
     *      - Calculates the user's session completion percentage
     *      - Updates the user's log data via `saveLoggedInfo`
     *      - Clears and resets the logging area for future use
     *
     */
    @FXML
    private void onSaveExerciseHRS() throws Exception {

        // Collect all duration input values from the text fields
        String[] inputs = {
                exercise1Data.getText(),
                exercise2Data.getText(),
                exercise3Data.getText(),
                exercise4Data.getText(),
                exercise5Data.getText()
        };

        boolean allEmpty = true;
        boolean someEmpty = false;

        // Determine if the user has left all or some fields blank
        for (String input : inputs) {
            if (!input.isBlank()) {
                allEmpty = false;
            } else {
                someEmpty = true;
            }
        }

        // User hasn't entered anything
        if (allEmpty) {
            statusLabel.setText("Please fill out all fields.");
            return;
        }

        // User partially filled the fields
        if (someEmpty) {
            statusLabel.setText("Please complete all fields before saving.");
            return;
        } else {
            // All fields are filled – proceed with saving

            // Extract numeric duration value from the format like "20 minutes"
            int duration = Integer.parseInt(userLocal().get("Duration").split(" ")[0]);

            // Save the entered data to the file
            saveLoggedInfo(duration, logChoice);

            // Reset the log panel for future use
            clearLogTable();

            // Confirm to the user that logging was successful
            statusLabel.setText("LOGGED SUCCESSFULLY FOR " + logChoice + "!");
            statusLabel.setStyle("-fx-text-fill: green;");

            // Disable the log input area and re-enable skill selection
            logArea.setDisable(true);
            logChoiceBox.setDisable(false);
            logChoiceBox.setValue("CHOOSE SKILL");
        }
    }


    private void validateTextFields(String duration){

        int mins = Integer.parseInt(duration.split(" ")[0]);

        exercise1Data.textProperty().addListener((obs, oldText, newText) -> {

            if (newText.matches(".*\\D+$")) {

                exercise1Data.setText(oldText);

            } else if (newText.length() > 2) {

                exercise1Data.setText(newText.substring(0, 2));

            } else {

                statusLabel.setText("");

                validateLimit(newText,mins,exercise1,0);

            }

        });

        exercise2Data.textProperty().addListener((obs, oldText, newText) -> {

            if (newText.length() > 2) {

                exercise2Data.setText(newText.substring(0, 2));

            } else if (newText.matches("\\D+$")) {

                exercise2Data.setText(oldText);

            } else {

                statusLabel.setText("");

                validateLimit(newText,mins,exercise2,1);
            }
        });

        exercise3Data.textProperty().addListener((obs, oldText, newText) -> {

            if (newText.length() > 2) {

                exercise3Data.setText(newText.substring(0, 2));

            } else if (newText.matches("\\D+$")) {

                exercise3Data.setText(oldText);

            } else {

                statusLabel.setText("");

                validateLimit(newText,mins,exercise3,2);

            }
        });

        exercise4Data.textProperty().addListener((obs, oldText, newText) -> {

            if (newText.length() > 2) {

                exercise4Data.setText(newText.substring(0, 2));

            } else if (newText.matches("\\D+$")) {

                exercise4Data.setText(oldText);

            } else {

                statusLabel.setText("");

                validateLimit(newText,mins,exercise4,3);

            }
        });

        exercise5Data.textProperty().addListener((obs, oldText, newText) -> {

            if (newText.length() > 2) {

                exercise5Data.setText(newText.substring(0, 2));

            } else if (newText.matches("\\D+$")) {

                exercise5Data.setText(oldText);

            } else {

                statusLabel.setText("");

                validateLimit(newText,mins,exercise5,4);

            }
        });
    }

    private void validateLimit(String input, int limit, Label textF, int i) {

        try{

            int inputInt = Integer.parseInt(input);

            if(inputInt > limit) {

                errors[i]=1;

                statusLabel.setText("You have entered a duration exceeding " + limit + " minutes for "+textF.getText()+"!");

            } else {

                statusLabel.setText("");

                errors[i]=0;
            }
        } catch (Exception e) {

            statusLabel.setText("");

            errors[i]=1;

        }
    }

    private void mapToLogTable(String exercise) {

        if (exercise.equals("BALL CONTROL")) {

            exercise = exercise.replace(" ","_");

        }

        String duration  = userLocal().get("Duration");

        String[] exercises = Skills.valueOf(exercise.toUpperCase()).getExercises();

        loadExerciseColumn(exercises);

        loadLoggedHoursColumn(duration);

    }

    private void loadExerciseColumn(String[] exercises) {

        exercise1.setText(exercises[0]);

        exercise2.setText(exercises[1]);

        exercise3.setText(exercises[2]);

        exercise4.setText(exercises[3]);

        exercise5.setText(exercises[4]);
    }

    private void loadLoggedHoursColumn(String duration) {
        exercise1Label.setText("/ "+duration);

        exercise2Label.setText("/ "+duration);

        exercise3Label.setText("/ "+duration);

        exercise4Label.setText("/ "+duration);

        exercise5Label.setText("/ "+duration);
    }

    private void clearLogTable() {

        exercise1.setText("...");

        exercise2.setText("...");

        exercise3.setText("...");

        exercise4.setText("...");

        exercise5.setText("...");

        exercise1Data.clear();

        exercise2Data.clear();

        exercise3Data.clear();

        exercise4Data.clear();
        exercise5Data.clear();

        exercise1Label.setText("/ ...");
        exercise2Label.setText("/ ...");
        exercise3Label.setText("/ ...");
        exercise4Label.setText("/ ...");
        exercise5Label.setText("/ ...");

    }

    private boolean duplicateLogAttempt(String skill){
        try{
            String skillLogOnFile = userLocal().get(skill).split(" ")[1];

            LocalDate today = LocalDate.now();

            LocalDate logDate = LocalDate.parse(skillLogOnFile);

            return logDate.isEqual(today);

        } catch(Exception e){

            return false;

        }
    }

    private void saveLoggedInfo(int duration,String skill)  {

        try{
            double[] loggedMins = new double[5];

            double cumulative = 0;
            String loggedHoursFromFile = DataStorage.getUserDirect(userFile,username,"LoggedHours");
            if (loggedHoursFromFile == null || loggedHoursFromFile.equals("N/A")) {
                loggedHoursFromFile = "0";
            }
            double loggedHours = Double.parseDouble(loggedHoursFromFile);

            loggedMins[0] = Double.parseDouble(exercise1Data.getText());

            loggedMins[1] = Double.parseDouble(exercise2Data.getText());

            loggedMins[2] = Double.parseDouble(exercise3Data.getText());

            loggedMins[3] = Double.parseDouble(exercise4Data.getText());

            loggedMins[4] = Double.parseDouble(exercise5Data.getText());

            for (double min : loggedMins) {

                cumulative += (min/duration);

                loggedHours += min;

            }

            cumulative /= loggedMins.length;

            cumulative *= 100;

            String loggedDate = LocalDate.now().toString();

            DataStorage.updateUserInfo(username,String.format("%s: %.2f%% %s",skill,cumulative,loggedDate),userFile,skill);

            DataStorage.updateUserInfo(username,String.format("LoggedHours: %.2f",loggedHours),userFile,"LoggedHours");
        } catch (Exception e) {

    /**
     * Displays a confirmation popup when the user tries to leave with unsaved logging data.
     * <p>
     * If the user confirms, it clears the logging state and resets relevant flags.
     * Otherwise, it keeps the logging session active.
     */
    public static void onLeavePopUp() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Unsaved Data Warning");
        alert.setHeaderText("You have unsaved data in Logging STAMINA.");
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
     * Handles the scenario where a user tries to switch skills while logging is in progress.
     * <p>
     * Shows a confirmation popup to ensure the user wants to discard unsaved data.
     * If confirmed, the form is cleared and the new skill is loaded.
     * If not, the selection is reverted to the previous skill.
     *
     * @param newVal the new skill the user tried to select
     * @param oldVal the previously selected skill
     */
    private void onChoiceInterrupt(String newVal, String oldVal) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Unsaved Data Warning");
        alert.setHeaderText("You have unsaved data in Logging STAMINA.");
        alert.setContentText("Are you sure you want to quit logging?");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        if (!loggedDataList.isEmpty()) {
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == yesButton) {
                // User agreed to discard unsaved work
                isActive = false;
                loggedDataList.clear();
                clearLogTable();
                mapToLogTable(newVal);
            } else {
                // Revert ComboBox selection and keep current data
                isResettingChoice = true;
                logChoiceBox.setValue(oldVal);
                alert.close();
            }
        } else {
            // No unsaved data, safe to proceed
            clearLogTable();
            mapToLogTable(newVal);
        }
    }




}
