package controller;

import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.draw.LineSeparator;
import data.DataStorage;
import data.PlayerPositions;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import workout.GenerateReport;
import javafx.collections.ObservableList;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Controller class for the Report view in the application.
 * <p>
 * This class handles:
 * <ul>
 *     <li>Initializing and populating the skill progression table and bar chart</li>
 *     <li>Displaying user-specific training data and workout plans</li>
 *     <li>Generating and exporting training reports as formatted PDF files</li>
 * </ul>
 * It communicates with the {@code GenerateReport} model to extract user data,
 * and uses JavaFX components to visualize and export the information.
 */
public class ReportController {
    // FXML UI components
    @FXML private Label usernameLabel, workoutLabel, currentLabel, durationLabel, frequencyLabel, goalLabel;
    @FXML private TableColumn<ObservableList<String>, String> skillColumn, percentageColumn, dateColumn;
    @FXML private TableView<ObservableList<String>> progressionTable;
    @FXML private BarChart<String, Number> barchart;
    @FXML private Button saveButton;

    // Internal data
    private GenerateReport report;
    private String username;


    /**
     * Initializes the ReportController once the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        // Display an empty label instead of "No content in table"
        progressionTable.setPlaceholder(new Label(""));

        // Map the first column (Date) to the 0th index of each row
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(0)));

        // Map the second column (Workout Skill) to the 1st index of each row
        skillColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(1)));

        // Map the third column (Percentage) to the 2nd index of each row
        percentageColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get(2)));
    }

    /**
     * Sets the username for the current report session.
     *
     * @param username the username of the currently logged-in user
     */
    public void setUsername(String username) {
        this.username = username;

        // Load the report for the given user from the data file
        loadReport();
    }


    /**
     * Loads the training report data for the current user from the data file.
     * This method:
     * - Retrieves user details and skill data from the CSV file
     * - Builds a GenerateReport object with metadata
     * - Populates the visible user details on the report view
     * - Constructs table rows and updates the TableView and BarChart
     */
    private void loadReport() {
        String userFile = "src/main/java/data/users.csv";

        // Fetch all available key-value pairs for the current user
        HashMap<String, String> data = DataStorage.getUserDatahashMap(userFile, username);

        if (data != null) {
            // Extract user profile details from the data map
            String position = data.get("WorkoutPlan");
            String skillLevel = data.get("StartingLevel");
            String goalLevel = data.get("GoalLevel");
            String frequency = DataStorage.getUserDirect(userFile, username, "WorkoutFrequency");
            String duration = data.get("Duration");

            // Create a report object to be used for saving or displaying
            report = new GenerateReport(username, position, skillLevel, goalLevel, duration, frequency);

            // Display report details in the UI labels
            setReportData(report);

            // Retrieve all skill areas based on the user's workout plan
            String[] skillAreas = PlayerPositions.skillNames(report.getPosition().getPositionName());

            // Table data (each row = [Skill, Percentage, DateRange])
            ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();

            for (String skill : skillAreas) {
                // Fetch the saved progress log for the given skill
                String fetchedUserData = "";
                if(skill.equals("BALL_CONTROL")) {
                    fetchedUserData = DataStorage.getUserDirect(userFile, username, "BALL-CONTROL");
                } else {
                    fetchedUserData = DataStorage.getUserDirect(userFile, username, skill);
                }
                if (fetchedUserData != null && !fetchedUserData.equals("N/A")) {
                    // get the first date user logged an exercise
                    String firstLoggedDate = DataStorage.getUserDirect(userFile, username, "FirstLoggedDate");
                    String[] parts = fetchedUserData.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = firstLoggedDate + " to " + java.time.LocalDate.now();

                        // Add the entry to the table rows
                        rows.add(FXCollections.observableArrayList(date, WorkoutPlanController.formatEnumName(skill), percentage));
                    }
                }
            }

            // Populate the Progress Table with data
            progressionTable.setItems(rows);

            // Update the bar chart to reflect progress visually
            updateBarChart(rows);
        }
    }


    /**
     * Sets all the visible report labels using data from the provided {@link GenerateReport} instance.
     * This includes username, starting level, workout plan, workout frequency, and session duration.
     * Frequency is pulled directly from the data source so the label shows the full formatted string
     *
     * @param generateReport the object containing all user-specific report data
     */
    public void setReportData(GenerateReport generateReport) {
        String file = "src/main/java/data/users.csv";

        // Display username in the left panel
        usernameLabel.setText(generateReport.getUsername());

        // Display current starting level
        currentLabel.setText(generateReport.getSkillLevel());

        // Display goal level
        goalLabel.setText(generateReport.getGoalLevel());

        // Display workout plan position
        workoutLabel.setText(generateReport.getPosition().getPositionName());

        // Get and display full frequency text from the file
        String formattedFrequency = DataStorage.getUserDirect(file, username, "WorkoutFrequency");
        frequencyLabel.setText(formattedFrequency);

        // Display workout duration in minutes
        durationLabel.setText(String.valueOf(generateReport.getDuration()));

    }


    /**
     * Updates the bar chart with the current user's skill progress data.
     * Each skill is represented as a bar, with its height corresponding to the completion percentage.
     *
     * @param rows the list of rows representing skill data to be visualized
     */
    private void updateBarChart(ObservableList<ObservableList<String>> rows) {
        // Clear any previously displayed chart data
        barchart.getData().clear();

        // Set Y-axis bounds manually (0 to 100%) for consistent scaling
        barchart.getYAxis().setAutoRanging(false);
        ((NumberAxis) barchart.getYAxis()).setLowerBound(0);
        ((NumberAxis) barchart.getYAxis()).setUpperBound(100);
        ((NumberAxis) barchart.getYAxis()).setTickUnit(10);

        // Create a new data series to hold the progress bars
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Skill Progress");

        // Iterate through each row and extract skill and percent data
        for (ObservableList<String> row : rows) {
            if (row.size() < 2) continue; // Ensure the row has enough data

            String skillName = row.get(1);
            String percentStr = row.get(2).replace("%", "").trim(); // Remove % and whitespace

            double percent;
            try {
                percent = Double.parseDouble(percentStr);
            } catch (NumberFormatException e) {
                // Skip invalid data and continue with the next row
                System.out.println("Could not parse percentage: " + percentStr);
                continue;
            }

            // Add data point to the chart series
            XYChart.Data<String, Number> point = new XYChart.Data<>(skillName, percent);
            series.getData().add(point);
        }

        // Add the final series to the chart
        barchart.getData().add(series);
    }


    /**
     * Triggered when the "Save as PDF" button is clicked.
     * This method:
     * - Opens a file chooser to let the user select where to save the PDF
     * - Generates the PDF report using the current {@link GenerateReport} object
     * - Attempts to open the generated PDF in the system's default PDF viewer
     * - Displays an alert if any errors occur or if no report is loaded
     */
    public void onSaveClick() {
        // Create and configure a file chooser for saving a PDF
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Report As");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        // Suggest a default filename in the dialog
        fileChooser.setInitialFileName("report.pdf");

        // Show the file chooser dialog and capture the selected file path
        File selectedFile = fileChooser.showSaveDialog(saveButton.getScene().getWindow());

        // Proceed only if the user selected a file and a report exists
        if (selectedFile != null && report != null) {
            String selectedPath = selectedFile.getAbsolutePath();

            // Save the report as a PDF (snapshot or formatted version)
            saveUserReport(selectedPath, report);

            try {
                // Attempt to open the PDF in the system's default viewer
                if (selectedFile.exists() && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(selectedFile);
                } else {
                    // Handle case where the file exists but cannot be opened
                    showAlert("Could not open PDF", "PDF report was saved but could not be opened.");
                }
            } catch (Exception e) {
                // Handle errors during the open process
                showAlert("Error opening PDF", "PDF report was saved but failed to open.");
                e.printStackTrace();
            }
        }
        // If no report is loaded, alert the user
        else if (report == null) {
            showAlert("No report to save", "You can't save a report because no report exists.");
        }
    }


    /**
     * Displays an error alert dialog with a given title and message.
     * This method is used for informing the user about issues like failed saves, missing data, or unsupported operations.
     *
     * @param title   the title of the alert window
     * @param message the main content message shown in the alert
     */
    private void showAlert(String title, String message) {
        // Create an alert of type ERROR
        Alert alert = new Alert(Alert.AlertType.ERROR);

        // Set the title of the alert window
        alert.setTitle(title);

        // No header text to keep the dialog clean
        alert.setHeaderText(null);

        // Set the main message content
        alert.setContentText(message);

        // Show the alert and wait for user response
        alert.showAndWait();
    }


    /**
     * Generates a PDF training report for the given user using the data provided in the {@link GenerateReport} object.
     * The report includes:
     * - A title section with the user's name
     * - A user information table with workout-related details
     * - A horizontal line separator
     * - A skill progression history table showing dates, skill names, and percentages
     * <p>
     *
     * @param filepath the destination file path to save the generated PDF
     * @param report   the GenerateReport object containing user metadata and plan details
     */
    public static void saveUserReport(String filepath, GenerateReport report) {
        try {
            // Create a new PDF document with A4 size and standard margins
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, new FileOutputStream(filepath));
            document.open();

            // Define font styles for different sections
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font sectionHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font usernameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.ITALIC);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            // Title section with the user's name
            Paragraph title = new Paragraph(report.getUsername() + "'s TRAINING REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // USER DETAILS section header
            document.add(new Paragraph("USER DETAILS", sectionHeader));

            // Create a two-column table for user details
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(10f);
            infoTable.setSpacingAfter(40f);
            infoTable.setWidths(new float[]{1f, 2f}); // Column width ratio: label : value

            // Fill in the user info rows
            addInfoRow(infoTable, "Username:", report.getUsername(), labelFont, usernameFont);
            addInfoRow(infoTable, "Starting Level:", report.getSkillLevel(), labelFont, valueFont);
            addInfoRow(infoTable, "Goal Level:", report.getGoalLevel(), labelFont, valueFont);
            addInfoRow(infoTable, "Workout Plan:", report.getPosition().getPositionName(), labelFont, valueFont);
            addInfoRow(infoTable, "Frequency:", report.getRawFrequency(), labelFont, valueFont);
            addInfoRow(infoTable, "Duration (minutes):", String.valueOf(report.getDuration()), labelFont, valueFont);

            document.add(infoTable); // Add user info table to the document

            // Add a horizontal line to separate sections
            LineSeparator line = new LineSeparator();
            document.add(line);

            // TRAINING HISTORY section header
            document.add(new Paragraph("TRAINING HISTORY", sectionHeader));

            // Create a table for historical skill data (Date Range, Skill, %)
            PdfPTable historyTable = new PdfPTable(3);
            historyTable.setWidthPercentage(100);
            historyTable.setWidths(new float[]{2f, 2f, 1f});
            historyTable.setSpacingBefore(30f);

            // Add table headers
            addTableHeader(historyTable, "DATE RANGE");
            addTableHeader(historyTable, "WORKOUT SKILL");
            addTableHeader(historyTable, "PERCENTAGE");

            // Load user skill data from file
            String[] skillAreas = PlayerPositions.skillNames(report.getPosition().getPositionName());
            String userFile = "src/main/java/data/users.csv";

            for (String skill : skillAreas) {

                String entry = DataStorage.getUserDirect(userFile, report.getUsername(), skill);

                // Get stored data for each skill
                if (skill.equals("BALL_CONTROL")){
                    entry = DataStorage.getUserDirect(userFile, report.getUsername(), "BALL-CONTROL");
                }

                if (entry != null && !entry.equals("N/A")) {
                    String[] parts = entry.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = parts[1];
                        String dateRange = date + " to " + LocalDate.now();

                        // Add a new row to the training history table
                        historyTable.addCell(new PdfPCell(new Phrase(dateRange, valueFont)));

                        if (skill.equals("BALL_CONTROL")){
                            historyTable.addCell(new PdfPCell(new Phrase("BALL CONTROL", valueFont)));
                        }
                        else{
                            historyTable.addCell(new PdfPCell(new Phrase(skill, valueFont)));
                        }
                        historyTable.addCell(new PdfPCell(new Phrase(percentage, valueFont)));
                    }
                }
            }

            // Add the completed history table to the document
            document.add(historyTable);

            // Finalize the PDF document
            document.close();

        } catch (Exception e) {
            e.printStackTrace(); // Log any errors during PDF generation
        }
    }

    /**
     * Adds a two-column row to a given PDF table where the left cell contains the label and the right cell contains the corresponding value.
     * <p>
     * This is used to format key-value pairs in the "USER DETAILS" section of the report.
     *
     * @param table      the PdfPTable to which the row will be added
     * @param label      the label or field name
     * @param value      the value associated with the label
     * @param labelFont  the font style used for the label
     * @param valueFont  the font style used for the value
     */
    private static void addInfoRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        // Add the label in the left column using bold font
        table.addCell(new PdfPCell(new Phrase(label, labelFont)));

        // Add the value in the right column using regular or styled font
        table.addCell(new PdfPCell(new Phrase(value, valueFont)));
    }

    /**
     * Adds a single header cell to a PDF table with center alignment and padding.
     * This is used for headers in the training history table
     *
     * @param table  the PdfPTable to which the header cell will be added
     * @param header the text to be used as the column header
     */
    private static void addTableHeader(PdfPTable table, String header) {
        // Create a bold font for the header
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

        // Create a header cell with the given header text
        PdfPCell headerCell = new PdfPCell(new Phrase(header, headFont));

        // Center the text horizontally in the cell
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);

        // Add padding inside the cell for better spacing
        headerCell.setPadding(5);

        // Add the final header cell to the table
        table.addCell(headerCell);
    }

}
