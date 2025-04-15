package controller;

import data.DataStorage;
import data.PlayerPositions;
import data.Skills;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.util.HashMap;

/**
 * The DashboardController class manages the dashboard view after user login.
 * It displays a set of skill cards based on the logged-in user's training plan.
 */
public class DashboardController {

    @FXML
    private GridPane skillCardGrid; // The grid layout that holds all skill cards

    @FXML
    private Label welcomeLabel;

    @FXML
    private VBox menuVBox;

    private String username; // Stores the currently logged-in user's username

    /**
     * Handles the logout button click.
     * Redirects the user back to the login screen.
     *
     * @param event the ActionEvent triggered by logout button
     * @throws IOException if FXML navigation fails
     */
    @FXML
    void onLogout(ActionEvent event) throws IOException {
        SignupController.goBack(event, "Login.fxml", "Login");
    }

    /**
     * Sets the current user's username and initializes the dashboard
     * with skill cards based on their position.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
        try {
            loadUserDashboard();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads user data from CSV and determines their training plan position.
     * Then displays the corresponding set of skill cards.
     */
    private void loadUserDashboard() {
        HashMap<String, String> userData = DataStorage.getUserDatahashMap("src/main/java/data/users.csv", username);
        String positionString = userData.get("WorkoutPlan"); // Key must match CSV header
        PlayerPositions position = PlayerPositions.valueOf(positionString.toUpperCase());
        showSkillCards(position);
    }

    /**
     * Populates the skillCardGrid with cards based on the player's position.
     *
     * @param position the PlayerPosition of the user (e.g., GOALKEEPING, ATTACKING)
     */
    private void showSkillCards(PlayerPositions position) {
        skillCardGrid.getChildren().clear(); // Remove old cards if any

        Skills[] skills = position.getSkillSets();

        int col = 0, row = 0;
        for (Skills skill : skills) {
            VBox card = createSkillCard(skill);
            skillCardGrid.add(card, col, row);

            col++;
            if (col == 3) { // 3 cards per row
                col = 0;
                row++;
            }
        }
    }

    /**
     * Converts enum names like "BALL_CONTROL" into display-friendly format like "BALL CONTROL".
     *
     * @param rawName the original enum name
     * @return formatted string with underscores replaced by spaces
     */
    private String formatEnumName(String rawName) {
        return rawName.replace("_", " ");
    }

    /**
     * Creates an individual skill card with:
     * - Title
     * - Scrollable list of exercises
     * - Skill effect label
     *
     * @param skill the skill to create a card for
     * @return a styled VBox representing the skill card
     */
    private VBox createSkillCard(Skills skill) {
        VBox card = new VBox(10);
        card.setPrefSize(200, 200);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: #2C2C3E;" +
                        "-fx-border-color: #3C3C4F;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 12;"
        );

        Label title = new Label(formatEnumName(skill.getSkillName()));
        title.setAlignment(Pos.CENTER);
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");

        VBox exerciseList = new VBox(4);
        exerciseList.setStyle("-fx-background-color: #2C2C3E;");

        for (String ex : skill.getExercises()) {
            Label exLabel = new Label("• " + ex);
            exLabel.setStyle("-fx-text-fill: #CCCCCC; -fx-font-size: 13px;");
            exerciseList.getChildren().add(exLabel);
        }

        ScrollPane scrollPane = new ScrollPane(exerciseList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-insets: 0;" +
                        "-fx-padding: 0;" +
                        "-fx-border-color: transparent;" +
                        "-fx-focus-color: transparent;" +
                        "-fx-faint-focus-color: transparent;"
        );
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Label effect = new Label("Effect: " + skill.getEffects());
        effect.setStyle("-fx-text-fill: #AAAAAA; -fx-font-size: 12px;");

        card.getChildren().addAll(title, scrollPane, effect);
        return card;
    }

    /**
     * Hides/Shows the Menu Bar if the user clicks it
     */
    @FXML
    private void toggleMenu() {
        boolean isVisible = menuVBox.isVisible();
        menuVBox.setVisible(!isVisible);     // Hide/show it visually
        menuVBox.setManaged(!isVisible);     // Include/exclude it from layout
    }


    /**
     * Initializes the dashboard.
     */
    @FXML
    public void initialize() {
        welcomeLabel.setText("WELCOME TO YOUR DASHBOARD");
    }
}
