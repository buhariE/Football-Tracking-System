package menu;

import data.*;
import workout.*;
import user.*;

import java.util.Arrays;
import java.util.Scanner;

/**
 * The MenuFunctions handles all core menu functionalities.
 * This class acts as the control hub that connects user inputs to data storage and workout logic.
 */
public class MenuFunctions  {
    public static String currentLevel;
    public static void loadUpSequence(String userFile, String credentialFile)throws Exception{
        // sort user file on start up
        DataStorage.sortUserData(userFile);
        // Scanner object for reading user input from the console
        Scanner sc = new Scanner(System.in);

        System.out.println();
        // Welcome message prompting the user to press ENTER to continue
        System.out.print("WELCOME TO SOCCER TRAINING SYSTEM! (PRESS ENTER)");
        String initial = sc.nextLine();

        // Make sure that the system doesn't load before the user presses ENTER
        while (!(initial.isEmpty())) {
            System.out.print("PRESS ENTER TO CONTINUE");
            initial = sc.nextLine();
        }

        // Ask the user if they want to Log in or Signup
        System.out.print("PRESS 'L' TO LOGIN AND 'S' TO SIGNUP: ");
        String login = sc.nextLine();

        // Make sure the system doesn't load until the user presses 'L' or 'S'
        while(!(login.equalsIgnoreCase("L") || (login.equalsIgnoreCase("S")))){
            System.out.print("PRESS 'L' TO LOGIN AND 'S' TO SIGNUP: ");
            login = sc.nextLine();
        }

        if (login.equalsIgnoreCase("L")){

            // Call handleLogin() that takes care of the login process
            handleLogin(userFile, credentialFile, sc);

        }

        else if (login.equalsIgnoreCase("S")){

            // Call handleSignup() that takes care of the signup process
            handleSignup(userFile, credentialFile, sc);
        }
    }

    /**
     * Handles user login by prompting for credentials and verifying them against stored data.
     * If login is successful, the user is directed to the main menu.
     *
     * @param sc The Scanner object used for user input.
     * @throws Exception If an error occurs during file reading or user validation.
     */
    public static void handleLogin(String userFile, String credentialFile, Scanner sc) throws Exception {

        // Prompt the user for their username
//        System.out.println();
//        System.out.print("ENTER YOUR USERNAME (-1 TO GO BACK): ");
        String userName = sc.nextLine().trim().toLowerCase();
//
//        if (userName.equals("-1")){
//
//            loadUpSequence(userFile, credentialFile);
//
//        }

        // Ensure the username exists in the system
        while (!(ValidateUser.checkDuplicateUsername(userFile, userName))) {
            System.out.println("USERNAME DOES NOT EXIST");
            System.out.print("ENTER YOUR USERNAME (-1 TO GO BACK): ");
            userName = sc.nextLine().trim().toLowerCase();
        }

        // Prompt the user for their password
        System.out.print("PASSWORD: ");
        String password = sc.nextLine().trim();

        // Validate the password against stored credentials
        while (!ValidateUser.validateCredentials(userName, password, credentialFile)) {
            System.out.println("INCORRECT PASSWORD");
            System.out.print("PASSWORD: ");
            password = sc.nextLine().trim();
        }

        // Login successful message
        System.out.println("--------------------------------------------------------------------");
        System.out.println("USER FOUND. LOGGING IN...");
        System.out.println("--------------------------------------------------------------------");

        currentLevel = levelTrackerDynamic(userFile, userName);
        // Retrieve the user's position from the data file
        String userPosition = DataStorage.getUserDirect(userFile, userName, "WorkoutPlan");

        // Direct the user to the main menu
        menuFunctionality(userName, userPosition, userFile, sc);

    }

    /**
     * Handles user signup by prompting for a username and password, validating the input, and storing the user data in `users.csv`.
     * After registration, the user is directed to set up their skill levels.
     *
     * @param sc The Scanner object used for user input.
     * @throws Exception If an error occurs while storing user data.
     */
    public static void handleSignup(String userFile, String credentialFile, Scanner sc) throws Exception{

        // Display information about username requirements
        System.out.println("--------------------------------------------------------------------");
        System.out.println("LET'S CREATE A USERNAME");
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Username Requirements:");
        System.out.println("1. Must not be empty.");
        System.out.println("2. Must not start with a number.");
        System.out.println("3. Must only have letters, numbers, and underscores.");
        System.out.println("4. Must be at least 4 characters long.");
        System.out.println("--------------------------------------------------------------------");

        System.out.println();

        // Prompt the user to create a username
        System.out.print("CREATE A USERNAME (-1 TO GO BACK): ");
        String userName = sc.nextLine().trim().toLowerCase(); // Trims spaces and converts to lowercase

        if (userName.equals("-1")){

            loadUpSequence(userFile, credentialFile);

        }

        // Validate the username format
        while (!(ValidateUser.validateUsername(userName) == 0)) {
            switch (ValidateUser.validateUsername(userName)) {
                case 1:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Username cannot be empty.");
                    break;
                case 2:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Username can not start with a number.");
                    break;
                case 3:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Username contains invalid characters.");
                    break;
                case 4:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Username has to be at least 4 characters long.");
                    break;
            }
            System.out.print("CREATE A USERNAME (-1 TO GO BACK): ");
            userName = sc.nextLine().trim().toLowerCase();
        }

        // Check for duplicate username to make sure that each username is unique
        while (ValidateUser.checkDuplicateUsername(userFile, userName)) {
            System.out.println("--------------------------------------------------------------------");
            System.out.println("USERNAME ALREADY EXISTS.");
            System.out.print("CREATE A USERNAME (-1 TO GO BACK): "); // Prompt user for a new username if the username entered already exists
            userName = sc.nextLine().trim();
        }

        // Display password requirements
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Password Requirements:");
        System.out.println("1. Must not be empty.");
        System.out.println("2. Must be 8-20 characters.");
        System.out.println("3. Must have at least one uppercase letter, one lowercase letter and one number.");
        System.out.println("4. Must have at least one special character.");
        System.out.println("--------------------------------------------------------------------");

        // Prompt the user to create a password
        System.out.print("CREATE A PASSWORD: ");
        String password = sc.nextLine().trim(); // Trims spaces from the password

        // Validate the password format
        while (!(ValidateUser.validatePassword(password) == 0)){
            switch (ValidateUser.validatePassword(password)){
                case 1:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password cannot be empty.");
                    break;
                case 2:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password has to be between 8 and 20 characters long.");
                    break;
                case 3:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password must have at least one Uppercase character.");
                    break;
                case 4:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password must have at least one Lowercase character.");
                    break;
                case 5:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password must have at least one Number.");
                    break;
                case 6:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Password must have at least one Special character.");
                    break;

            }
            System.out.print("CREATE A PASSWORD: ");
            password = sc.nextLine().trim();
        }

        // Register the user by storing their username in `users.csv`
        // At this point, we do not yet have their skill levels, so we store `"N/A"` as placeholders
        // These will be updated later after the user selects their skill levels

        // Create a data.DataStorage object
        DataStorage dataStorage = new DataStorage(userFile);

        // Create a user.User object
        User newUser = new User(userName, "N/A", "N/A");

        // Attempt to add the user
        boolean success = dataStorage.addUser(newUser);

        user.ValidateUser.storeCredentials(userName, password, credentialFile);

        if (success) {
            System.out.println("                 ------------------------------");
            System.out.println("                 |  REGISTERED SUCCESSFULLY!  |");
            System.out.println("                 ------------------------------");


            // Now that the user is successfully registered, we prompt them to select their skill levels
            // Call `levelChecker()` to ensure the user picks a valid skill level.
            Level[] levels = levelChecker(sc);

            // Once the user has set their skill levels, we collect their workout goals and store this data in `users.csv`.
            captureWorkoutData(sc, userName, userFile, levels);
        }
        else {
            // Display an appropriate message if the registration fails due to an error
            System.out.println("--------------------------------------------");
            System.out.println("|  THERE WAS SOME ERROR STORING THE DATA.  |");
            System.out.println("--------------------------------------------");
        }
    }


    /**
     * Captures and records user workout data, including position, workout frequency, and duration.
     * The function ensures valid input at each step and updates the user’s information in the system.
     *
     * @param sc Scanner object for reading user input.
     * @param username The username of the user.
     * @param levels   A string array containing the user's starting and goal skill levels.
     * @throws Exception Handles any unexpected input errors.
     */
    public static void captureWorkoutData(Scanner sc,String username, String userFile, Level[] levels) throws Exception {

        // Start by asking the user to choose a position
        System.out.println("--------------------------------------------------------------------");
        System.out.println("CHOOSE YOUR POSITION");
        System.out.println("--------------------------------------------------------------------");

        String[] positions = PlayerPositions.positionNames();
        displayList(positions);

        // Ensure the user selects a valid position (1, 2, or 3)
        int position; // Initialize position variable that stores the user input
        position = getValidIntegerInRange(sc, "\nCHOOSE A VALID POSITION ", 1, 3);


        // Store the selected position and display available workout sets
        String levelName = positions[position - 1]; // Get the position name based on user input
        String[] workSets = PlayerPositions.skillNames(levelName);
        System.out.println("--------------------------------------------------------------------");
        System.out.println("                           "+levelName.toUpperCase());
        System.out.println("--------------------------------------------------------------------");
        System.out.println("[ ] YOUR POSITION HAS THE FOLLOWING WORKOUT SET\n");
        displayList(workSets); // Display the list of workout sets for the selected position

        // Option to expand workout areas to see detailed skill sets
        String expandWorkSet;
        while (true) {

            // Prompt the user two options:
            // 'e' - expand skill areas to see the specific exercises
            // 'c' - continue without expanding
            System.out.print("\n[ ] TYPE 'e' TO EXPAND SKILL AREAS OR 'c' TO CONTINUE, THEN PRESS ENTER: ");
            expandWorkSet = sc.nextLine().toLowerCase(); // Read user input

            if (expandWorkSet.equals("e")){
                // If the user chose to expand and view more details about skill areas
                System.out.println("--------------------------------------------------------------------");
                System.out.println("                           "+levelName.toUpperCase());
                System.out.println("--------------------------------------------------------------------");

                // Call helper function to display expanded workout details for each skill area
                displayExpandedList(workSets);
                break;

            } else if (expandWorkSet.equals("c")){
                // If the user chose to continue without expanding skill areas
                break;

            } else {
                // If input is invalid, display an error message and prompt again
                System.out.println("[!] INVALID INPUT. PLEASE ENTER EITHER 'c' OR 'e' TO CONTINUE.");
            }
        }

        // Prompt the user to select workout frequency
        System.out.println("--------------------------------------------------------------------");
        System.out.println("FREQUENCY FOR WORKOUTS");
        System.out.println("--------------------------------------------------------------------");

        // Retrieve predefined frequency options using the Frequency enum
        String[] frequencyNames = Frequency.getFrequencyNames();
        Frequency[] frequencies = Frequency.values();
        System.out.println();


        displayList(frequencyNames); // Display available workout frequency options in a formatted list
        System.out.println();
        int workoutFrequency = getValidIntegerInRange(sc, "CHOOSE A FREQUENCY FOR WORKOUTS ", 1, 4);
        // capture frequency here
        String selectedFrequencyEnum = frequencies[workoutFrequency - 1].name();

        int workoutDays = 0;
        // If frequency is not DAILY, allow user to customize workout days
        if (workoutFrequency >= 2 && workoutFrequency <= 4) {
            System.out.println("--------------------------------------------------------------------");
            workoutDays = getValidIntegerInRange(
                    sc,
                    "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequencyEnum + ": ",
                    1,
                    frequencies[workoutFrequency - 1].getDays()
            );
            selectedFrequencyEnum += "( " + workoutDays + " days )";
        }

        System.out.println("--------------------------------------------------------------------");
        int duration;
        duration = getValidIntegerInRange(sc, "ENTER THE NUMBER OF MINUTES PER EXERCISE ", 5, 30);


        // Show goal milestone message
        String mileStoneMessage = """
                 ------------------------------
                 |    GOAL SET SUCCESSFULLY!  |
                 ------------------------------
                """;
        System.out.println();
        System.out.println(mileStoneMessage);

        // Format the information in a text-friendly format
        String newInfo = DataStorage.formatTrainingData(
                username,
                levels[0].name(),
                levels[1].name(),
                positions[position-1],
                selectedFrequencyEnum,
                duration
        );

        // Write the formatted user data to the `users.csv` file to save their workout plan
        DataStorage.modifyUserInfo(username, newInfo, userFile,true);

        // Redirect the user to the main menu where they can choose further actions
        menuFunctionality(username,positions[position-1],userFile, sc);
    }

    /**
     * Displays a list of items in a numbered format
     * Each item is prefixed with its position in the list (starting from 1)
     *
     * @param list A 1D String array containing the items to display
     */
    public static void displayList(String[] list){
        for (int i = 0; i < list.length; i++) {
            System.out.println("[" + (i+1) + "] " + list[i].replace("_", " "));
        }
    }

    /**
     * Displays a list of items in a single-line format using inline array notation
     *
     * @param list A 1D String array containing the items to display
     */
    public static void displayInlineList(String[] list){
        System.out.println("   >>> "+ Arrays.toString(list));
    }


    /**
     * Displays an expanded list where each item is printed with an associated sub-list
     *
     * @param list A 1D String array containing the primary items to display
     */
    public static void displayExpandedList(String[] list){
        for (int i = 0; i < list.length; i++) {
            System.out.println("[" + (i+1) + "] " + list[i]);
            displayInlineList(Skills.valueOf(list[i]).getExercises());
        }
    }


    /**
     * Prompts the user for a number within a specified range and validates input.
     *
     * @param sc Scanner object for user input
     * @param prompt The message to display when asking for input
     * @param min Minimum allowed value
     * @param max Maximum allowed value
     * @return A valid integer within the specified range
     */
    public static int getValidIntegerInRange(Scanner sc, String prompt, int min, int max) {
        int value;

        while (true) {
            System.out.print(prompt + "(" + min + "-" + max + "): ");

            try {
                value = Integer.parseInt(sc.nextLine());

                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("[!] INVALID INPUT. PLEASE ENTER A NUMBER BETWEEN " + min + " AND " + max + ".\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] INVALID INPUT. MAYBE YOU ARE MISSING A NUMBER?\n");
            }
        }
    }


    /**
     * Prompts the user to select their current and goal skill levels.
     *
     * @param sc Scanner object for reading user input
     * @return an array of two Level enums: [currentLevel, goalLevel]
     */
    public static Level[] levelChecker(Scanner sc){

        int choice1, choice2;
        String[] levels = Level.getNames(); // Get enum names for display

        displayList(levels); // Display options for current skill level
        System.out.println();
        choice1 = getValidIntegerInRange(sc, "SELECT YOUR CURRENT SKILL LEVEL", 1, 3);
        System.out.println("--------------------------------------------------------------------\n");

        // Based on current level, restrict goal level options
        if (choice1 == 1) {
            displayList(Arrays.copyOfRange(levels,choice1,levels.length));
            System.out.println();
            choice2 = getValidIntegerInRange(sc, "SELECT YOUR GOAL LEVEL", 1, 2)+1;
            System.out.println();
        } else if (choice1 == 2) {
            displayList(Arrays.copyOfRange(levels,choice1,levels.length));
            System.out.println();
            choice2 = getValidIntegerInRange(sc, "SELECT YOUR GOAL LEVEL [1]: ", 1, 1)+2;
            System.out.println();
        } else {
            choice2 = choice1; // Advanced level cannot progress further
        }

        Level skillLevel = Level.valueOf(levels[choice1 - 1]);
        Level goalLevel = Level.valueOf(levels[choice2 - 1]);
        return new Level[]{skillLevel, goalLevel};
    }


    /**
     * Tracks and dynamically updates a user's level based on their logged hours.
     *
     * This method checks if the specified user has an existing starting level and determines if their logged hours
     * surpass the milestone required for a level upgrade. If the milestone is exceeded, the user's level is upgraded
     * and their starting level information in the user data file is updated.
     *
     * @param userFile The file where user data is stored.
     * @param username The username of the user whose level is being tracked.
     * @throws Exception If an error occurs while reading or writing to the user file.
     */
    public static String levelTrackerDynamic(String userFile, String username) throws Exception {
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

            return levelString;
        }
        return "";
    }

    /**
     * Displays the centered main menu layout with available options.
     */
    public static void displayCenteredMenu(){
        System.out.println("------------------------------------------------");
        System.out.println(" Current Level:"+currentLevel);
        System.out.println();
        System.out.println("------------------------------------------------");
        System.out.println("|                    MENU                      |");
        System.out.println("------------------------------------------------");
        System.out.println("| [G]  Generate Workout Plan                   |");
        System.out.println("| [L]  Log Workout Progress                    |");
        System.out.println("| [R]  View Activity Report                    |");
        System.out.println("| [-1] Exit                                    |");
        System.out.println("------------------------------------------------");
        System.out.println();
    }



    /**
     * Generates and displays the user's full workout plan based on saved preferences.
     *
     * @param username current user
     * @param userFile user data file
     * @param sc       Scanner object for input
     * @throws Exception if user data can't be retrieved or displayed
     */
    public static void generateWorkoutPlan(String username,String userFile,Scanner sc) throws Exception {

        // Create an instance of data.DataStorage
        DataStorage dataStorage = new DataStorage(userFile);

        // Call the method using the instance
        User user = dataStorage.getUserData(username);

        // Ensure user data is not null before proceeding
        assert user != null;

        // Extract relevant user details from the retrieved array
        String startLevel = user.getSkillLevel();
        String goalLevel = user.getGoalSkill();
        String userPosition = user.getPosition();
        String frequency = user.getWorkoutFrequency();
        String duration = user.getWorkoutDuration();

        DisplayWorkoutPlan workoutPlan = new DisplayWorkoutPlan(userPosition.toUpperCase(),startLevel,goalLevel,duration,frequency);
        workoutPlan.displayWorkout();
        System.out.println("--------------------------------------------------------------");
        returnToMenu(sc,username,userFile,userPosition);
    }


    /**
     * Displays the main menu and allows the user to select options, go back, or exit
     * @param username String representing the user's username
     * @param position String representing the user's position
     * @param sc Scanner object for reading user inputs
     * @throws Exception Handles any exceptions that may occur during execution
     */
    public static void menuFunctionality(String username,String position, String userFile, Scanner sc) throws Exception {

        // Display the centered menu interface
        displayCenteredMenu();

        // Define an array of valid menu options
        String[] acceptableMenuOption = {"g", "l","r","-1"};

        System.out.print("CHOOSE A MENU OPTION ABOVE : ");
        String menuOption = sc.nextLine().toLowerCase();

        // Loop to handle invalid menu selections
        while (!(Arrays.asList(acceptableMenuOption).contains(menuOption))) {
            // Re-display the menu for clarity
            displayCenteredMenu();

            System.out.print("CHOOSE A MENU OPTION ABOVE : ");
            menuOption = sc.next().toLowerCase();
        }

        switch (menuOption){
            case "g":
                generateWorkoutPlan(username,userFile,sc);
                return;
            case "l":
                logWorkoutProgress(username, userFile, sc);
                return;
            case "r":
                generateUserReport(sc, username, userFile);
                return;
            case "-1":
                System.out.println("                 --------------------------------------------");
                System.out.println("                 |             EXITED SUCCESSFULLY!         |");
                System.out.println("                 --------------------------------------------");
                return;
        }
    }

    /**
     * Handles workflow for logging a user’s workout and returning to the menu.
     *
     * @param username current user
     * @param sc       Scanner object for input
     * @throws Exception if workout log or return flow fails
     */
    public static void logWorkoutProgress(String username, String userFile, Scanner sc) throws Exception {

        // Create an instance of DataStorage
        DataStorage dataStorage = new DataStorage(userFile);

        // Retrieve user data as an object
        User user = dataStorage.getUserData(username);

        LogWorkout log = new LogWorkout(user.getUsername(),
                user.getPosition(),
                user.getSkillLevel(),
                user.getGoalSkill(),
                user.getWorkoutDuration(),
                user.getWorkoutFrequency()
        );
        log.logWorkout(userFile);
        currentLevel = levelTrackerDynamic(userFile,username);
    }

    /**
     * Generates a report of the user’s progress and returns to the menu.
     *
     * @param sc       Scanner object
     * @param username current user
     * @param userFile user data file
     * @throws Exception if report generation fails
     */
    public static void generateUserReport(Scanner sc, String username, String userFile) throws Exception {
        DataStorage dataStorage = new DataStorage(userFile);
        User user = dataStorage.getUserData(username);

        GenerateReport report = new GenerateReport(user.getUsername(),
                user.getPosition(),
                user.getSkillLevel(),
                user.getGoalSkill(),
                user.getWorkoutDuration(),
                user.getWorkoutFrequency()
        );

        report.generateReport(userFile);
        returnToMenu(sc,username,userFile,user.getPosition());
    }

    /**
     * Prompts the user to press '-1' to return to the menu. Waits until a valid input is received.
     *
     * @param sc       Scanner for user input
     * @param username current user
     * @param position user’s current position
     * @throws Exception if navigation back to menu fails
     */
    public static void returnToMenu(Scanner sc, String username, String userFile, String position) throws Exception {
        String choice;

        do {
            System.out.print("\n[?] ENTER '-1' TO RETURN TO MENU: ");
            choice = sc.nextLine();
        } while (!choice.equals("-1"));

        menuFunctionality(username, position, userFile, sc);
    }

}
