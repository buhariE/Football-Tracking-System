package workout;

import data.*;
import java.time.LocalDate;
import java.util.HashMap;

/**
 * GenerateReport is a subclass of WorkOutPlan responsible for generating a formatted training report for a user.
 */
public class GenerateReport extends WorkOutPlan {

    private final String username; // Username of the user for whom the report is generated

    /**
     * Constructs a GenerateReport object with all necessary workout details.
     *
     * @param username   the username of the user
     * @param position   the position selected by the user
     * @param skillLevel the user's current skill level
     * @param goalLevel  the user's target skill level
     * @param duration   the workout duration per session
     * @param frequency  the frequency of workouts
     */
    private final String frequency;
    public GenerateReport(String username,String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
        this.frequency = frequency;
    }
    public String getrawFrequency() {
        return frequency;
    }

    // Leave this blank for now
    @Override
    public void logWorkout(String userFile) {

    }

    /**
     * Generates and displays a training report for the user.
     */
    @Override
    public void generateReport(String userFile) {
        try {
            // Retrieve all user data as key-value pairs
            HashMap<String, String> userData = DataStorage.getUserDatahashMap(userFile, username);

            // Check if user is not found in storage
            if (userData == null) {
                System.out.println("[!] USER NOT FOUND. CANNOT GENERATE REPORT.");
                return;
            }

            // Section: Basic User Information
            System.out.println("\n=============================================================");
            System.out.println("                      USER TRAINING REPORT                    ");
            System.out.println("=============================================================");
            System.out.printf("%-18s: %s%n", "USERNAME", username);
            System.out.printf("%-18s: %s%n", "STARTING LEVEL", getSkillLevel());
            System.out.printf("%-18s: %s%n", "GOAL LEVEL", getGoalLevel());
            System.out.printf("%-18s: %s%n", "WORKOUT PLAN", getPosition().getPositionName());
            System.out.printf("%-18s: %s%n", "FREQUENCY", getFrequency().name());
            System.out.printf("%-18s: %s%n", "DURATION(MINUTES)", getDuration());

            // Section: Historical Progress Logs
            System.out.println("\n====================== TRAINING HISTORY ======================");
            System.out.printf("%-23s | %-20s | %-15s%n", "DATE RANGE", "WORKOUT", "COMPLETION %");
            System.out.println("--------------------------------------------------------------");

            // Get list of skills for the user's position
            String[] skillAreas = PlayerPositions.skillNames(getPosition().getPositionName());

            // Loop through each skill and retrieve logged workout info
            for (String skill : skillAreas) {
                String fetchedUserData = DataStorage.getUserDirect(userFile, username, skill);

                // Check if the skill has been logged and has data
                if ( fetchedUserData != null && !fetchedUserData.equals("N/A")) {
                    String[] parts = fetchedUserData.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = parts[1];

                        // Print out the historical log entry
                        System.out.printf("%-20s | %-20s | %-15s%n", date + " - " + LocalDate.now(), skill, percentage);
                    }
                }
            }

            System.out.println("\n=============================================================");

        } catch (Exception e) {
            // Catch any unexpected issues with data loading or formatting
            System.out.println("[!] ERROR GENERATING REPORT " + e.getMessage());
        }
    }

    public String getUsername() {
        return username;
    }
}
