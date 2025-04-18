package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.io.IOException;

/**
 * Controls the main dashboard view after a user logs in.
 * Handles skill card loading, navigation to other views (Log, Report), and menu toggling.
 */
public class DashboardController {

    private String username; // Holds the current user's username

    @FXML
    private Label welcomeLabel;

    @FXML
    private VBox menuVBox;

    @FXML
    private AnchorPane mainContentArea;

    /**
     * Called after FXML is loaded.
     * Sets a static welcome message at the top of the dashboard.
     */
    @FXML
    public void initialize() {
        welcomeLabel.setText("WELCOME TO YOUR DASHBOARD");
    }

    /**
     * Called immediately after login to inject the username.
     * Also triggers loading of the Workout Plan view by default.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
        loadView("WorkoutPlan.fxml", username); // Load cards immediately
    }

    /**
     * Loads a given FXML into the dashboard's central content area.
     * Also passes the username to the target controller if applicable.
     *
     * @param fxmlPath the file name of the FXML view
     * @param username the currently logged-in user
     */
    private void loadView(String fxmlPath, String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            // Inject username into the controller if it's the workout plan
            if (fxmlPath.equals("WorkoutPlan.fxml")) {
                WorkoutPlanController controller = loader.getController();
                controller.setUsername(username);
            } else if (fxmlPath.equals("LogWorkout.fxml")) {
                LogWorkoutController controller = loader.getController();
                controller.setUsername(username);
            } else if (fxmlPath.equals("Report.fxml")) {
                ReportController controller = loader.getController();
                controller.setUsername(username);
            }

            // Replace the current view in the center of the dashboard
            mainContentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles click on the Workout Plan menu button.
     * Loads the workout plan screen.
     */
    @FXML
    private void onWorkoutPlanClick() {
        // Prompt user with a confirmation popup if there is unsaved data
        LogWorkoutController.onLeavePopUp();

        // Proceed only if logging is not active or all changes have been discarded
        if (!LogWorkoutController.isActive || LogWorkoutController.loggedDataList.isEmpty()) {
            loadView("WorkoutPlan.fxml", username); // Load the Workout Plan scene
        }
    }

    /**
     * Handles click on the Log Workout menu button.
     * Loads the workout logging screen.
     */
    @FXML
    private void onLogWorkoutClick() {
        // Navigate only if there's no active logging or no unsaved data
        if (!LogWorkoutController.isActive || LogWorkoutController.loggedDataList.isEmpty()) {
            loadView("LogWorkout.fxml", username); // Load the Log Workout scene
        }
    }

    /**
     * Handles click on the Report menu button.
     * Loads the progress/report screen.
     */
    @FXML
    private void onReportClick() {
        // Display confirmation popup if the user is in the middle of logging
        LogWorkoutController.onLeavePopUp();

        // Navigate to Report screen only if it's safe to leave
        if (!LogWorkoutController.isActive || LogWorkoutController.loggedDataList.isEmpty()) {
            loadView("Report.fxml", username); // Load the Report/Progress scene
        }
    }

    /**
     * Toggles the visibility of the side menu bar.
     * Useful for cleaner UI or responsive designs.
     */
    @FXML
    private void toggleMenu() {
        boolean isVisible = menuVBox.isVisible();
        menuVBox.setVisible(!isVisible);
        menuVBox.setManaged(!isVisible); // Adjusts layout space accordingly
    }

    /**
     * Handles logout button click.
     * Redirects back to the login screen.
     *
     * @param event the ActionEvent from the logout button
     * @throws IOException if navigation fails
     */
    @FXML
    private void onLogout(ActionEvent event) throws IOException {
        SignupController.goBack(event, "Login.fxml", "Login");
    }

    /**
     * This method creates a popup when the about button is clicked
     * This method is responsible for displaying information about the system purpose, key features and author contact information
     */
    @FXML
    private void onAbout() {
        Alert aboutAlert = new Alert(Alert.AlertType.INFORMATION);
        aboutAlert.setTitle("ABOUT");
        aboutAlert.setHeaderText("FOOTBALL TRAINING SYSTEM v1.0");
        TextArea content = new TextArea("""
                This Application allows users to create workouts plans and track their progress for future use\s
                 \s
                KEY FEATURES\s
                
                - Full user customization including custom username and password creation.
                - Custom selection of SkillLevel, GoalLevel, Duration and frequency. \s
                - Wide variety of workouts available for users to log\s
                - Workout history displayed in a table, including dates and completion percentage\s
                - Visual progress tracking through bar charts. \s
                - Ability to export reports as PDF files to a user-specified directory.
                
                AUTHORS & CONTACT INFO
                
                 Aaditya Dhungana : aaditya.dhungana@ucalgary.ca\s
                 Emmanuel Buhari : emmanuel.buhari@ucalgary.ca \s
                 Geffery Addai : geffery.addai1@ucalgary.ca\s
                \s""");
        content.setEditable(false);
        content.setWrapText(true);
        content.setMaxWidth(600);
        content.setMaxHeight(300);
        aboutAlert.getDialogPane().setContent(content);
        aboutAlert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        aboutAlert.getDialogPane().setMaxWidth(Region.USE_PREF_SIZE);
        aboutAlert.getDialogPane().setPrefSize(650, 400);
        aboutAlert.showAndWait();
    }
}
