package controller;

import data.DataStorage;
import data.PlayerPositions;
import data.Skills;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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

        logChoiceBox.setValue("CHOOSE SKILL");

        logChoiceBox.setItems(skillAreas);

        String duration = userLocal().get("Duration");

        validateTextFields(duration);

        logChoiceBox.getSelectionModel().selectedItemProperty().addListener(

                (obs, oldVal, newVal) -> {

                    if(!newVal.equals("CHOOSE SKILL")) {

                        if(duplicateLogAttempt(newVal)) {

                            statusLabel.setText("You already have a duplicate log attempt");

                        } else {
                            logChoice = newVal;

                            logArea.setDisable(false);

                            logChoiceBox.setDisable(true);

                            mapToLogTable(newVal);
                        }

                    }
        });


    }

    @FXML
    public void initialize() {}

    @FXML
    Pane statusArea;

    @FXML
    Pane logArea;

    @FXML
    Label statusLabel;

    @FXML
    ChoiceBox<String> logChoiceBox;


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


    @FXML
    private void onSaveExerciseHRS() throws Exception {

        boolean isError = false;

        for (int error : errors) {

            if (error == 1) {

                isError = true;

                break;
            }

        }

        if(isError) {

            statusLabel.setText("ERROR OCCURRED WHILE ATTEMPTING TO SAVE EXERCISE DATA.");

            statusLabel.setStyle("-fx-text-fill: red;");

        } else {

            int duration = Integer.parseInt(userLocal().get("Duration").split(" ")[0]);

            saveLoggedInfo(duration,logChoice);

            clearLogTable();

            statusLabel.setText("LOGGED SUCCESSFULLY!");

            statusLabel.setStyle("-fx-text-fill: green;");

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

                statusLabel.setStyle("-fx-text-fill: black;");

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

                statusLabel.setText("You have entered a duration exceeding " + limit + " minutes in "+textF.getText()+" !");

                statusLabel.setStyle("-fx-text-fill: red;");

            } else {

                statusLabel.setText("");

                statusLabel.setStyle("-fx-text-fill: black;");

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
            if (loggedHoursFromFile == null) loggedHoursFromFile = "0";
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

        }


    }



}
