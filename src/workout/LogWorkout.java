package workout;
import data.*;
import menu.*;
import user.*;

import java.sql.SQLOutput;
import java.time.LocalDate;
import java.util.*;

/**
 * The LogWorkout class extends WorkOutPlan and is responsible for managing and logging a user's workout progress for a selected skill area.
 */
public class LogWorkout extends WorkOutPlan {

    private final String username; // Username of user that is currently logged-in

    /**
     * Constructs a LogWorkout object by passing the necessary user workout data to the parent WorkOutPlan constructor.
     *
     * @param username   the username of the user
     * @param position   the selected position
     * @param skillLevel the user's current skill level
     * @param goalLevel  the user's goal skill level
     * @param duration   the workout duration in minutes (as a string)
     * @param frequency  the workout frequency string
     */
    public LogWorkout(String username, String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
    }

    /**
     * Logs the user's workout progress for a selected skill area.
     * Prompts the user to choose a skill, ensures input validation, and updates progress for one skill at a time.
     * If the skill has already been logged for the day, the user is informed, and the process restarts.
     *
     * @param userFile The file path for storing/updating user data.
     * @throws Exception If there is a failure in reading or writing user data or invalid user input.
     */
    @Override
    public void logWorkout(String userFile) throws Exception {
        Scanner sc = new Scanner(System.in);

        // Initialize the data storage manager with the given user file
        DataStorage dataStorage = new DataStorage(userFile);

        // Retrieve the user's data object
        User user = dataStorage.getUserData(username);

        // Extract user's current position and workout duration in minutes
        String userPosition = user.getPosition();
        int duration = Integer.parseInt(user.getWorkoutDuration().replaceAll("[^0-9]", ""));

        // Display header for logging progress
        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOG WORKOUT PROGRESS >> " + userPosition);
        System.out.println("--------------------------------------------------------------------");

        // Retrieve and display skill areas associated with the user's position
        String[] skills = PlayerPositions.skillNames(userPosition);
        MenuFunctions.displayList(skills);

        while (true) {
            try {
                String logProgressChoice = ""; // User's choice for skill area logging

                // Input validation to ensure only valid options are accepted
                while (logProgressChoice.isEmpty() ||
                        !logProgressChoice.matches("^-1|[1-7]$")) { // Allow only '-1' (exit) or skill selection options
                    System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU: ");
                    logProgressChoice = sc.nextLine();
                }

                // Check if the user chooses to return to the main menu
                if (logProgressChoice.equals("-1")) {
                    // Redirect the user to the main menu
                    menu.MenuFunctions.menuFunctionality(username, userPosition, userFile, sc);
                    break; // Exit the loop after returning to the menu
                }

                // Determine the selected skill based on user input
                String selectedSkill = skills[Integer.parseInt(logProgressChoice) - 1];

                // Check if the skill has already been logged for the day
                boolean skillAlreadyLogged = DataStorage.userDataExists(userFile, username, selectedSkill);
                String warning = """
                    [!] MAXIMUM LIMIT TO LOG IN A DAY IS ONCE.""";
                LocalDate today = LocalDate.now();

                if (skillAlreadyLogged) {
                    // Retrieve the date when the skill was last logged
                    String dateLogged = Objects.requireNonNull(DataStorage.getUserDirect(userFile, username, selectedSkill)).split(" ")[1];
                    LocalDate lastLoggedDate = LocalDate.parse(dateLogged);

                    // Prevent logging progress for the same skill on the same day
                    if (lastLoggedDate.isEqual(today)) {
                        System.out.println(warning);
                        logWorkout(userFile); // Restart the logging process
                        break; // Exit after displaying the warning
                    }
                }

                // Log the progress for the selected skill through the `logProcess` method
                logProcess(userFile, username, selectedSkill, duration, userPosition, today.toString(), sc);

                // Return to the menu after successful logging
                MenuFunctions.returnToMenu(sc, username, userFile, userPosition);
                break; // Exit the loop after logging the skill

            } catch (Exception e) {
                // Handle any unexpected error or invalid input
                System.out.println("[!] SOMETHING WENT WRONG.");
                e.printStackTrace();
            }
        }
    }


    /**
     * Logs the progress of a user's workout session for a specific skill area.
     *
     * @param userFile      The file path for storing/updating user data.
     * @param username      The username of the user logging the workout progress.
     * @param selectedSkill The specific skill area being logged.
     * @param duration      The total workout duration in minutes for the selected skill.
     * @param userPosition  The user's current role/position in the workout program.
     * @param today         The current date in String format, representing the day of logging.
     * @param sc            A Scanner object for receiving user input during the logging process.
     * @throws Exception If there is an error during data handling or file operations.
     */
    private void logProcess(String userFile, String username, String selectedSkill, int duration, String userPosition, String today, Scanner sc) throws Exception {
        // Create a new Workout instance for the selected skill area and duration
        Workout workout = new Workout(duration, Skills.valueOf(selectedSkill), getFrequency());

        // Get a list of exercises mapped to the selected skill area
        String[] exercises = Skills.valueOf(selectedSkill).getExercises();

        // Display the workout details to the user
        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOG WORKOUT PROGRESS >> " + userPosition + " >> " + selectedSkill);
        System.out.println("--------------------------------------------------------------------");

        // Display the exercises related to the selected skill
        MenuFunctions.displayList(exercises);

        int durationProgression;         // Holds duration logged for each exercise
        double percentage = 0;           // The calculated skill progression percentage

        // Iterate over each exercise to log the user's progress
        for (String exercise : exercises) {
            System.out.println();
            // Prompt the user to input how many minutes were completed for the current exercise
            durationProgression = MenuFunctions.getValidIntegerInRange(sc,
                    "LOG PROGRESS FOR " + exercise.toUpperCase() + " ", 0, duration
            );

            // Log the duration for the current exercise
            System.out.println("[*] LOGGED " + durationProgression + "/" + duration + " MINUTES FOR " + exercise.toUpperCase());

            // Register the duration for this exercise in the Workout object
            workout.setExerciseDuration(exercise, durationProgression);
        }

        // Calculate the overall skill progress based on exercise durations
        percentage = workout.calculateSkillProgress();

        // Update the total workout duration and progress for the skill
        workout.updateWorkoutProgress();

        // Log the total duration for the selected skill, updating user records
        logHours(userFile, username, selectedSkill, workout.getTotalDurationHrs());

        // Format the skill progress details along with the date of logging
        String formattedDurationProgression = workout.toString() + " " + today;

        // Save the updated skill progress to the user's data file
        DataStorage.updateUserInfo(username, formattedDurationProgression, userFile, selectedSkill);

        // Display a confirmation message for successful logging
        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOGGED SUCCESSFULLY: " + String.format("%.2f", percentage) + "% " + selectedSkill + " | " + today + " | ");
        System.out.println("--------------------------------------------------------------------");
    }


    /**
     * Logs the total workout hours for a user, either updating an existing value or initializing it.
     *
     * @param userFile      The file path for storing/updating user data.
     * @param username      The username of the user whose hours are being logged.
     * @param selectedSkill The name of the skill area for which hours are being logged.
     * @param newHoursLog   The new hours to be added to the logged total.
     * @throws Exception If there is an error during data retrieval or update operations.
     */
    private void logHours(String userFile, String username, String selectedSkill, double newHoursLog) throws Exception {
        // Check if the user already has logged hours stored in the data file
        boolean skillAlreadyLogged = DataStorage.userDataExists(userFile, username, "LoggedHours");

        double hoursLogged = 0; // Variable to hold the previously logged hours (if any)

        if (skillAlreadyLogged) {
            // Fetch the previously logged hours for the user (if the record exists)
            hoursLogged = Double.parseDouble(
                    Objects.requireNonNull(DataStorage.getUserDirect(userFile, username, "LoggedHours"))
            ) + newHoursLog; // Add new hours to the previously logged hours

            // Format the updated logged hours as a string in the required format
            String newInfo = "LoggedHours: " + String.format("%.2f", hoursLogged);

            // Update the user's logged hours in the data file
            DataStorage.updateUserInfo(username, newInfo, userFile, "LoggedHours");
        } else {
            // If this is the first time the hours are being logged, initialize the record
            String newInfo = "LoggedHours: " + String.format("%.2f", newHoursLog);

            // Add the new logged hours to the user's data file
            DataStorage.updateUserInfo(username, newInfo, userFile, "LoggedHours");
        }
    }



    // leave this blank for now.
    @Override
    public void generateReport(String userFile) {}
}
