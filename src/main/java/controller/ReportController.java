package controller;
import data.DataStorage;
import data.PlayerPositions;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import workout.GenerateReport;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;

import java.util.HashMap;
import java.util.Optional;


public class ReportController {

    /** TODO: Handle everything related to Report
     *     Must have the option to download the report in .pdf format
     *     The Report should be clear in A4 format (LetterSize)
      */
    @FXML
    private BarChart<String, Number> barchart;

    @FXML
    private Label durationLabel;

    @FXML
    private Label frequencyLabel;
    @FXML
    private TextArea chartDetails;

    @FXML
    private Label startinglabel;

    @FXML
    private TreeTableView<WorkoutLog> tabel;
    @FXML
    private TreeTableColumn<WorkoutLog, String> skillcolumn;
    @FXML
    private TreeTableColumn<WorkoutLog, String> percentagecolumn;
    @FXML
    private TreeTableColumn<WorkoutLog, String> datecolumn;
    private final ObservableList<WorkoutLog> workoutLogs = FXCollections.observableArrayList();
    @FXML
    private Label usernameLabel;

    @FXML
    private Label workoutlabel;
    private GenerateReport report;
    private void loadReport(){

        if (username == null || username.isEmpty()) {
            System.out.println("username is empty");
            return;
        }
        String userFile = "src/main/java/data/users.csv";

        HashMap<String, String> data = DataStorage.getUserDatahashMap(userFile, username);
        if (data != null) {
            String position = data.get("WorkoutPlan");
            String skilllevel = data.get("StartingLevel");
            String goalLevel = data.get("GoalLevel");

            String Frequency = DataStorage.getUserDirect(userFile, username, "WorkoutFrequency");

            String duration = data.get("Duration");

            report = new GenerateReport(username, position, skilllevel, goalLevel, duration, Frequency);
            setReportData(report);

            String[] skillAreas = PlayerPositions.skillNames(report.getPosition().getPositionName());
            ObservableList<WorkoutLog> logs = FXCollections.observableArrayList();
            for (String skill : skillAreas) {
                String fetchedUserData = DataStorage.getUserDirect(userFile, username, skill);
                if (fetchedUserData != null && !fetchedUserData.equals("N?A")) {
                    String[] parts = fetchedUserData.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = parts[1];
                        logs.add(new WorkoutLog(skill, date + "-" + java.time.LocalDate.now(), percentage));
                    }
                }


            }

            tabel.setRoot(buildTreeTable(logs));
            tabel.setShowRoot(false);

            updateBarChart(logs);

        }

    }
    private String username;
    public void setUsername(String username) {
        this.username = username;
        loadReport();
    }


    @FXML
    public void initialize() {
        setupTablecolumns();

    }

    private void setupTablecolumns() {
        skillcolumn.setCellValueFactory(param -> new ReadOnlyStringWrapper(param.getValue().getValue().getSkill()));
        percentagecolumn.setCellValueFactory(param -> new ReadOnlyStringWrapper(param.getValue().getValue().getPercentage()));
        datecolumn.setCellValueFactory(param -> new ReadOnlyStringWrapper(param.getValue().getValue().getDate()));

    }
    private TreeItem<WorkoutLog> buildTreeTable(ObservableList<WorkoutLog> logs) {
        TreeItem<WorkoutLog> root = new TreeItem<>(new WorkoutLog("","",""));
        for (WorkoutLog log : logs){
            root.getChildren().add(new TreeItem<>(log));
        }
        return root;
    }




    public void setReportData(GenerateReport generateReport) {
        String file = "src/main/java/data/users.csv";
        usernameLabel.setText(generateReport.getUsername());
        startinglabel.setText(generateReport.getSkillLevel());
        workoutlabel.setText(generateReport.getPosition().getPositionName());
        String formattedFrequency = DataStorage.getUserDirect(file, username, "WorkoutFrequency");
        frequencyLabel.setText(formattedFrequency);
        durationLabel.setText(String.valueOf(generateReport.getDuration()));

    }

    /**
     * Updates the bar chart to visually represent the user's skill progress.
     *
     * Clears existing chart data, configures axis ranges, and populates the chart
     * with a new data series derived from the provided workout logs.
     * Each bar in the chart represents a skill and its completion percentage.
     *
     * Adds interactive tooltips that display detailed skill progress on hover.
     * @param logs logs a list of WorkoutLog entries with info on skill name and completion percent
     */
    private void updateBarChart(ObservableList<WorkoutLog> logs) {
        barchart.getData().clear();
        barchart.getYAxis().setAutoRanging(false);
        ((NumberAxis) barchart.getYAxis()).setLowerBound(0);
        ((NumberAxis) barchart.getYAxis()).setUpperBound(100);
        ((NumberAxis) barchart.getYAxis()).setTickUnit(10);



        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("skill progress");
        for (WorkoutLog log : logs) {
            String skillname = log.getSkill();
            double percent = 0.0;
            try {
                percent = Double.parseDouble(log.getPercentage().replace("%","").trim());

            }catch (NumberFormatException e){
                System.out.println("could not parse percentage");
                continue;
            }
            final String finalskillname = skillname;
            final double finalpercent = percent;
            XYChart.Data<String, Number> point = new XYChart.Data<>(skillname, percent);
            point.nodeProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null ) {
                    newValue.setOnMouseEntered(event -> {
                        chartDetails.setText(finalskillname + " : "+ finalpercent +"% complete ");

                    });
                    newValue.setOnMouseExited(event -> {
                        chartDetails.clear();
                    });
                }
            });
            series.getData().add(point);

        }
        barchart.getData().add(series);
    }

    /**
     * This method handles saving user triggers saveUserReport method on the click of the save button
     */
    public void onsaveclick() {
        try {
            if (report != null) {
                createPDF.saveUserReport("src/main/java/user/report.pdf", report);
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Save Report");
                alert.setHeaderText(null);
                alert.setContentText("Report saved for " + report.getUsername());
                alert.showAndWait();

            }
        } catch (Exception e) {
            System.out.println("ERROR");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Saving Report");
            alert.setHeaderText(null);
            alert.setContentText("Report could not be saved for " + report.getUsername());
            alert.showAndWait();
            e.printStackTrace();
        }
    }


}
