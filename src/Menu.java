import java.time.LocalDate;
import java.util.*;

public class Menu {
    public static void main(String[] args) throws Exception {

        // Scanner object for reading user input from the console
        Scanner sc = new Scanner(System.in);

        // Welcome message prompting the user to press ENTER to continue
        System.out.print("WELCOME TO SOCCER TRAINING SYSTEM! (PRESS ENTER)");
        String initial = sc.nextLine();

        // Make sure that the system doesn't load before the user presses ENTER
        while (!(initial.isEmpty())) {
            System.out.print("PRESS ENTER TO CONTINUE");
            initial = sc.nextLine();
        }

        System.out.print("USERNAME: ");
        String userName = sc.nextLine().trim().toLowerCase(); // Normalize username input

        // Check if the username exists in users.txt
        if (Data.checkDuplicateUsername("users.txt", userName)) {
            System.out.println("--------------------------------------------------------------------");
            System.out.println("USER FOUND. LOGGING IN...");
            System.out.println("--------------------------------------------------------------------");

            // Retrieve user's position from file
            String userPosition = Data.getUserDirect("users.txt", userName, "WorkoutPlan");

            // Directly jump to menu
            menuFunctionality(userName, userPosition, sc);
        } else {

            // A user-friendly and easy-to-understand display
            System.out.println("--------------------------------------------------------------------");
            System.out.println("USERNAME DOES NOT EXIST");
            System.out.println("LET'S CREATE A USERNAME");
            System.out.println("--------------------------------------------------------------------");

            // Username requirements for validation
            System.out.println("Username Requirements:");
            System.out.println("1. Must not be empty.");
            System.out.println("2. Must not start with a number.");
            System.out.println("3. Must only have letters, numbers, and underscores.");
            System.out.println("4. Must be at least 4 characters long.");
            System.out.println("--------------------------------------------------------------------");


            System.out.print("ENTER A USERNAME: ");
            userName = sc.nextLine().trim().toLowerCase(); // Trims spaces and converts to lowercase


            // The loop continuously asks the user for a valid username until it meets all validation criteria.
            // The validateUsername() function returns an integer indicating the type of validation error.
            while (!(validateUsername(userName) == 0)) {
                switch (validateUsername(userName)) {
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
                System.out.print("ENTER YOUR USERNAME: ");
                userName = sc.nextLine().trim().toLowerCase();
            }

            // Check for duplicate username to make sure that each username is unique
            while (Data.checkDuplicateUsername("users.txt", userName)) {
                System.out.println("--------------------------------------------------------------------");
                System.out.println("Username already exists.");
                System.out.print("ENTER YOUR USERNAME: "); // Prompt user for a new username if the username entered already exists
                userName = sc.nextLine().trim();
            }
            System.out.println("--------------------------------------------------------------------");


            // Register the user by storing their username in (`users.txt`)
            // At this point, we do not yet have their skill levels, so we store `"N/A"` as placeholders
            // These will be updated later after the user selects their skill levels
            boolean success = Data.addUser("users.txt", userName, "N/A", "N/A");
            if (success) {
                System.out.println("                 ------------------------------");
                System.out.println("                 |  REGISTERED SUCCESSFULLY!  |");
                System.out.println("                 ------------------------------");

                // Now that the user is successfully registered, we prompt them to select their skill levels
                // The valid skill levels are predefined: "Beginner", "Intermediate", and "Advanced"
                HashSet<String> validSkillSet = new HashSet<>(Arrays.asList("Beginner", "Intermediate", "Advanced"));

                // Call `levelChecker()` to ensure the user picks a valid skill level.
                String[] levels = levelChecker(validSkillSet, sc);

                // Once the user has set their skill levels, we collect their workout goals and store this data in `users.txt`.
                captureWorkoutData(sc, userName, levels);

            } else {
                // Display an appropriate message if the registration fails due to an error
                System.out.println("--------------------------------------------");
                System.out.println("|  THERE WAS SOME ERROR STORING THE DATA.  |");
                System.out.println("--------------------------------------------");
            }
        }
    }

    /**
     * Validates the given username based on specific rules.
     *
     * @param username The username entered by the user.
     * @return An integer indicating the validation result:
     *         1 - Username is empty.
     *         2 - Username starts with a number.
     *         3 - Username contains invalid characters.
     *         4 - Username is too short (must be at least 4 characters long).
     *         0 - Username is valid.
     */
    public static int validateUsername(String username) {
        if (username.isEmpty()) {
            return 1; // Empty username
        }
        if (Character.isDigit(username.charAt(0))) {
            return 2; // Starts with a number
        }
        if (!username.matches("[a-zA-Z0-9_]+")) {
            return 3; // Contains invalid characters
        }
        if (username.length() < 4) {
            return 4; // Too short
        }
        return 0; // Valid username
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
    public static void captureWorkoutData(Scanner sc,String username, String[] levels) throws Exception {

        // Start by asking the user to choose a position
        System.out.println("--------------------------------------------------------------------");
        System.out.println("CHOOSE YOUR POSITION");
        System.out.println("--------------------------------------------------------------------");


        // Get the list of available positions from the Data class.
        // These positions are stored as keys in a hash map, where each position has a set of skill areas.
        // We extract only the position names and display them as options for the user.
        String[] positions = Data.getSkillAreas().keySet().toArray(new String[0]);
        displayList(positions);

        // Ensure the user selects a valid position (1, 2, or 3)
        int position; // Initialize position variable that stores the user input
        position = getValidIntegerInRange(sc, "CHOOSE A VALID POSITION ", 1, 3);


        // Store the selected position and display available workout sets
        String levelName = positions[position - 1]; // Get the position name based on user input
        String[] workSets = Data.getSkillAreas().get(levelName); // Call getSkillAreas() and pass the stored value of levelName
        System.out.println("--------------------------------------------------------------------");
        System.out.println("                           "+levelName.toUpperCase());
        System.out.println("--------------------------------------------------------------------");
        System.out.println("[ ] YOUR POSITION HAS THE FOLLOWING WORKOUT SET");
        System.out.println();
        displayList(workSets); // Display the list of workout sets for the selected position

        // Option to expand workout areas to see detailed skill sets
        String expandWorkSet;

        while (true) {

            // Prompt the user two options:
            // 'e' - expand skill areas to see the specific exercises
            // 'c' - continue without expanding
            System.out.println();
            System.out.print("[ ] TYPE 'e' TO EXPAND SKILL AREAS OR 'c' TO CONTINUE, THEN PRESS ENTER: ");
            expandWorkSet = sc.nextLine().toLowerCase(); // Read user input

            if (expandWorkSet.equals("e")){
                // If the user chose to expand and view more details about skill areas
                System.out.println("--------------------------------------------------------------------");
                System.out.println("                           "+levelName.toUpperCase());
                System.out.println("--------------------------------------------------------------------");

                // Call helper function to display expanded workout details for each skill area
                displayExpandedList(workSets);
                break; // Exit the loop after displaying details

            } else if (expandWorkSet.equals("c")){
                // If the user chose to continue without expanding skill areas
                break; // Exit the loop and proceed to picking workout frequency and duration

            } else {
                // If input is invalid, display an error message and prompt again
                System.out.println("[!] INVALID INPUT. PLEASE ENTER EITHER 'c' OR 'e' TO CONTINUE.");
            }
        }

        // Prompt the user to select the frequency of their workouts
        System.out.println("--------------------------------------------------------------------");
        System.out.println("FREQUENCY FOR WORKOUTS");
        System.out.println("--------------------------------------------------------------------");

        // Retrieve predefined workout frequency options from Data class which are stored in an array
        String[] frequency = Data.getFrequency();
        System.out.println();

        // Retrieve predefined custom frequency options from Data class which are stored in an array
        String[] custom = Data.getCustomFrequency();

        displayList(frequency); // Display available workout frequency options in a formatted list
        System.out.println();
        int workoutFrequency = getValidIntegerInRange(sc, "CHOOSE A FREQUENCY FOR WORKOUTS ", 1, 4);

        String selectedFrequency = frequency[workoutFrequency - 1];

        int workoutDays = 0;

        switch (workoutFrequency){
            case 2:
                System.out.println("--------------------------------------------------------------------");
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT "+selectedFrequency + "? ",1, 7);
                selectedFrequency += "( "+ workoutDays + " days )";
                break;
            case 3:
                System.out.println("--------------------------------------------------------------------");
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequency + "? ", 1, 14);
                selectedFrequency += "( "+ workoutDays + " days )";
                break;
            case 4:
                System.out.println("--------------------------------------------------------------------");
                System.out.println("CUSTOM FREQUENCY OPTIONS");
                System.out.println("--------------------------------------------------------------------");
                displayList(custom);
                System.out.println();
                int customFrequency = getValidIntegerInRange(sc, "CHOOSE A CUSTOM FREQUENCY ", 1, 3);
                selectedFrequency = custom[customFrequency - 1];

                switch (customFrequency) {
                    case 1:
                        System.out.println("--------------------------------------------------------------------");
                        workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequency + "? ", 1, 7);
                        selectedFrequency += "( "+ workoutDays + " days )";
                        break;
                    case 2:
                        System.out.println("--------------------------------------------------------------------");
                        workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequency + "? ", 1, 14);
                        selectedFrequency += "( "+ workoutDays + " days )";
                        break;
                    case 3:
                        System.out.println("--------------------------------------------------------------------");
                        workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequency + "? ", 1, 30);
                        selectedFrequency += "( "+ workoutDays + " days )";
                        break;
                }
        }

        System.out.println("--------------------------------------------------------------------");
        int duration; // Initialize variable to store duration of each workout
        duration = getValidIntegerInRange(sc, "ENTER THE NUMBER OF MINUTES PER FREQUENCY ", 10, 60);


        // Milestone! The user has successfully set their workout goal!
        System.out.println();
        System.out.println("                 ------------------------------");
        System.out.println("                 |    GOAL SET SUCCESSFULLY!  |");
        System.out.println("                 ------------------------------");

        // Update user info in users.txt to reflect the newly stored goal
        // Format the information in a text-friendly format
        String newInfo = Data.formatTrainingData(
                username,levels[0], // The user's name
                levels[1], // Current skill level
                positions[position-1], // The selected position
                selectedFrequency, // The chosen workout frequency
                duration); // The chosen duration in minutes

        // Write the formatted user data to the `users.txt` file to save their workout plan
        Data.modifyUserInfo(username,newInfo,"users.txt",true);

        // Redirect the user to the main menu where they can choose further actions
        menuFunctionality(username,positions[position-1],sc);
    }

    /**
     * Displays a list of items in a numbered format
     * Each item is prefixed with its position in the list (starting from 1)
     *
     * @param list A 1D String array containing the items to display
     */
    public static void displayList(String[] list){
        for (int i = 0; i < list.length; i++) {
            System.out.println("[" + (i+1) + "] " + list[i]);
        }
    }

    /**
     * Overloaded method that displays a list of items along with a duration
     *
     * @param list A 1D String array containing the items to display
     * @param duration A string representing the duration associated with each item
     */
    public static void displayList(String[] list, String duration){
        for (String i : list) {
            System.out.println(" - " + i + "(" + duration + ")");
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
            displayInlineList(Data.getWorkoutPlan().get(list[i]));
        }
    }

    /**
     * checks starting level and determines what to display next
     * @param level String start level
     * @return outputMessage a string that shows options to select
     */
    // checks starting level and determines what to display next
    public static String checkCurentLevel(String level){
        String outputMessage = "";
        switch(level){
            case "Beginner":
                outputMessage = "ENTER YOUR GOAL SKILL LEVEL\n[Intermediate, Advanced] : ";
                break;
            case "Intermediate":
                outputMessage = "ENTER YOUR GOAL SKILL LEVEL\n[Advanced] : ";
                break;
        }
        return outputMessage;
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
                    System.out.println("[!] INVALID INPUT. PLEASE ENTER A NUMBER BETWEEN " + min + " AND " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] INVALID INPUT. MAYBE YOU ARE MISSING A NUMBER?");
            }
        }
    }

    /**
     * Validates the user's input for their current and goal skill levels
     * If the user fails 3 times, they are given a reminder
     *
     * @param validSkillSet A HashSet containing valid skill levels
     * @param sc Scanner object to read user input
     * @return A String array where:
     *         - index [0] contains the validated current skill level.
     *         - index [1] contains the validated goal skill level or "N/A" if not applicable.
     */
    public static String[] levelChecker(HashSet<String> validSkillSet,Scanner sc){
        int count = 0; // Counter to track the number of incorrect attempts

        String skillLevel;
        String goalLevel;

        // Loop until the user enters a valid skill level
        while(true){
            System.out.print("ENTER YOUR CURRENT SKILL LEVEL\n[Beginner, Intermediate, Advanced] : ");
            skillLevel = sc.nextLine().trim(); // Read skill level and remove extra spaces

            if (validSkillSet.contains(skillLevel)){
                break; // Exit the loop if valid skill level is entered
            }
            else{
                // Display a message for invalid skill level
                System.out.println("\nINVALID SKILL LEVEL.");
            }

            count++; // Increment the counter everytime the user enters an invalid skill level

            // Check if the user fails to correctly input the Skill Level three consecutive times and display a message
            if (count % 3 == 0){
                System.out.println("--------------------------------------------------------------------");
                System.out.println("You have already attempted "+ count +" times.\n" +
                        "\nPLEASE MAKE SURE:" +
                        "\nThe Skill Level starts with a Capital Letter, " +
                        "\nThe spelling is correct, and " +
                        "\nIt is one of the three Skill Sets mentioned.");
                System.out.println("--------------------------------------------------------------------");
            }
        }

        // Determine the goal skill level based on the user's current level
        if (!checkCurentLevel(skillLevel).isEmpty()) {
            System.out.print(checkCurentLevel(skillLevel));
            goalLevel = sc.nextLine().trim(); // Read the goal level and remove extra spaces

        } else {
            goalLevel = "N/A";  // If no goal level is applicable, assign "N/A"
        }
        // Return the user's skill levels as a String array
        return new String[]{skillLevel,goalLevel};
    }

    // Display a centered Menu
    public static void displayCenteredMenu(){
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
     * Menu item 'G' : displays workout details
     * @param username String username
     * @param position String position
     * @param sc Scanner to read user inputs
     * @throws Exception catch exceptions
     */
    public static void generateWorkoutPlan(String username,String position,Scanner sc) throws Exception {

        // Retrieve user data from users.txt file, which includes skill level, goals, position, frequency, and duration
        String[] user = Data.getUserData("users.txt",username);

        // Ensure user data is not null before proceeding
        assert user != null;

        // Extract relevant user details from the retrieved array
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String duration = user[5];

        // Display workout plan header
        System.out.println("--------------------------------------------------------------------");
        System.out.println("GENERATE WORKOUT PLAN >>"+position);
        System.out.println("--------------------------------------------------------------------");

        // Show frequency of exercises
        System.out.println(frequency+" Exercises");

        // Retrieve workout plans based on the user's position
        String[] workOutPlans = Data.getSkillAreas().get(userPosition);

        // Display available skill areas along with the number of training sets
        for (int i = 0; i < workOutPlans.length; i++) {
            int trainingSetSize = Data.getWorkoutPlan().get(workOutPlans[i]).length;
            System.out.println("    [" + (i+1) + "] " + workOutPlans[i] + "  ( " + (trainingSetSize) + " training sets )");
        }

        int trainingSet;

        // Loop to handle user input for selecting a specific training set
        while (true){

            try{
                System.out.print("TYPE ANY NUMBER BETWEEN 1 AND 7 TO EXPAND A PARTICULAR TRAINING SET OR -1 TO VIEW THE MENU: ");
                sc.nextLine(); // consumes EOL
                trainingSet = sc.nextInt();

                // Check if the option entered is within a valid range
                if(trainingSet <=7 && trainingSet >= 1){
                    // Retrieve the selected skill area based on user input
                    String skillToExpand = Data.getSkillAreas().get(userPosition)[trainingSet-1];

                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("GENERATE WORKOUT PLAN >>"+position+" >>"+skillToExpand);
                    System.out.println("--------------------------------------------------------------------");

                    displayList(Data.getWorkoutPlan().get(skillToExpand),duration); // Show the training exercises and duration

                    // Allow user to return to the previous menu
                    System.out.print("Type '<' to go back: ");
                    String back = sc.next();

                    while (!(back.equals("<"))) {
                        System.out.println("Type '<' to go back: <");
                        back = sc.next();
                    }

                    // Recursively call the function to regenerate the workout plan menu
                    generateWorkoutPlan(username,position,sc);
                    break;
                }
                // If user chooses -1, return to the main menu
                else if (trainingSet == -1){
                    menuFunctionality(username,userPosition,sc);
                    break;
                } else {
                    // Handle invalid input outside the expected range
                    System.out.println("[!] INVALID INPUT. NUMBER MUST BE BETWEEN 1 AND 7.");
                }
            } catch (InputMismatchException e) {
                System.out.println("[!] INVALID INPUT. MAYBE YOU ARE MISSING A NUMBER?");
            }
        }
    }

    /**
     * Tracks the user's fitness goal and adjusts their workout accordingly
     * @param username The name of the user whose goal is being tracked.
     * @param sc The Scanner object for user input.
     * @param filePath The file path where user goals are stored.
     */
    public static void trackUserProgress(String username, Scanner sc, String filePath) throws Exception {
        String[] fetchedData = Data.getUserData("users.txt",username);
        assert fetchedData != null;
//        try {
//            // Retrieve the user's goal level from the stored data
//            String goalLevel = Data.getUserGoal(filePath, username);
//
//            // Check the goal level and adjust the workout accordingly
//            if (goalLevel.equalsIgnoreCase("Intermediate")) {
//                // Calls the method to adjust the workout for an intermediate-level goal
//                adjustWorkoutForIntermediateGoal( username, sc);
//            } else if (goalLevel.equalsIgnoreCase("Advanced")) {
//                // Calls the method to adjust the workout for an advanced-level goal
//                adjustWorkoutForAdvancedGoal( username, sc);
//            } else {
//                // If no valid goal is found, notify the user
//                System.out.println("No goal was found.");
//            }
//
//        } catch (Exception e) {
//            // Handle any exceptions that may occur during goal tracking
//            System.out.println("An error occurred while tracking user goal: " + e.getMessage());
//
//            //  Prints the full error stack trace for debugging
//            e.printStackTrace();
//        }
    }



    /**
     * Displays the training history for a user based on their position
     * @param username String representing the user's username
     * @param position String representing the user's position
     */
    public static void trackUserTrainingHistory(String username,String position) throws Exception {
        System.out.println("--------------------------------------------------------------------");
        System.out.println("View Training History >> "+position);
        System.out.println("--------------------------------------------------------------------");
        displayList(Data.getSkillAreas().get(position)); // Retrieve the list of skill areas for the given position
        Data.modifyUserInfo(username,"Test123","users.txt",false);
    }

    /**
     * Displays the main menu and allows the user to select options, go back, or exit
     * @param username String representing the user's username
     * @param position String representing the user's position
     * @param sc Scanner object for reading user inputs
     * @throws Exception Handles any exceptions that may occur during execution
     */
    public static void menuFunctionality(String username,String position,Scanner sc) throws Exception {

        // Display the centered menu interface
        displayCenteredMenu();

        // Define an array of valid menu options
        String[] acceptableMenuOption = {"g", "l","r","-1"};

        // Prompt the user to choose a menu option
        System.out.print("CHOOSE A MENU OPTION ABOVE : ");
        String menuOption = sc.next().toLowerCase();

        // Loop to handle invalid menu selections
        while (!(Arrays.asList(acceptableMenuOption).contains(menuOption))) {
            System.out.println("[!] Invalid input");

            // Re-display the menu for clarity
            displayCenteredMenu();

            // Ask for input again
            System.out.print("CHOOSE A MENU OPTION ABOVE : ");
            menuOption = sc.next();
            System.out.println();  // Add a newline for better readability
        }

        // switch handles menu selection, menu options are case in-sensitive
        switch (menuOption){
            case "g":
                generateWorkoutPlan(username,position,sc); // Generate workout plan
                break;
            case "l":
                logWorkoutProgress(username, sc);// calls track workout progress when L or l is entered
                break;
            case "t":
                trackUserProgress(username,sc,"users.txt"); // Track training history
                break;
            case "v":
                trackUserTrainingHistory(username,position); // Track training history
            case "r":
                System.out.println(Data.generateUserReport(username));
                break;
            case "-1": // Exit case: closes the entire program and prints an exit message
                System.out.println("                 --------------------------------------------");
                System.out.println("                 |             EXITED SUCCESSFULLY!         |");
                System.out.println("                 --------------------------------------------");
                break;

        }
    }

    public static void logWorkoutProgress(String username, Scanner sc) throws Exception {
        String[] user = Data.getUserData("users.txt", username);
        String userPosition = user[3];
        int duration = Integer.parseInt(user[5].replaceAll("[^0-9]", ""));
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Log Workout Progress >> "+userPosition);
        System.out.println("--------------------------------------------------------------------");
        String[] skills = Data.getSkillAreas().get(userPosition);
        displayList(skills);

        int logProgressChoice;

        while(true){
            try{
                System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU :");
                logProgressChoice = sc.nextInt();
                if (logProgressChoice >=1 && logProgressChoice <=7) {
                    break;
                } else if (logProgressChoice == -1) {
                    menuFunctionality(userPosition,userPosition,sc);
                } else {
                    System.out.println("[!] Invalid input");
                }
            } catch (Exception e) {
                System.out.println("[!] Invalid input");
            }

        }

        System.out.println("--------------------------------------------------------------------");
        System.out.println("Log Workout Progress >> "+userPosition+" >> "+skills[logProgressChoice-1]);
        System.out.println("--------------------------------------------------------------------");
        String[] exercises = Data.getWorkoutPlan().get(skills[logProgressChoice-1]);
        displayList(exercises);

        String logExerciseprogress;

        while(true){
            try{
                System.out.print("Choose the exercise to log progress or '<' to go back: ");
                sc.nextLine();
                logExerciseprogress = sc.nextLine();
                if (Integer.parseInt(logExerciseprogress) >= 1 && Integer.parseInt(logExerciseprogress) <= 5) {
                    break;
                } else if(logExerciseprogress.equals("<")) {
                    menuFunctionality(userPosition,userPosition,sc);
                }
            } catch (Exception e) {
                System.out.println("[!] Invalid input");
            }
        }

        System.out.println("--------------------------------------------------------------------");
        System.out.println("logging [ "+exercises[logProgressChoice-1]+" ] PROGRESS");
        System.out.println("--------------------------------------------------------------------");
        int durationProgression;
        while(true){
            try{
                System.out.println("ENTER THE NUMBER OF MINUTES COMPLETED FOR "+exercises[logProgressChoice-1]);
                durationProgression = sc.nextInt();
                if (durationProgression >= 10 && durationProgression <= 60) {
                    double percentage = ((double) durationProgression /duration)*100;
                    LocalDate localDate = LocalDate.now();
                    String formattedDurationProgression = exercises[logProgressChoice-1]+": "+percentage + "%, " +"Date: "+localDate;
                    Data.modifyUserInfo(username,formattedDurationProgression,"users.txt",false);
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Logged successfully :: "+percentage+"% "+exercises[logProgressChoice-1]+" | "+localDate+" | ");
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("[*] Worked "+durationProgression+" / "+duration+" minutes today. Keep up the grind!!! ");
                    break;
                } else {
                    System.out.println("[!] Invalid input");
                }
            }catch(Exception e){
                System.out.println("[!] Invalid input");
            }
        }
        /*
        int answer2;
        // this loop asks the user for the amount of the workout they have completed so that we can use this as the numerator to divide by duration
        System.out.println(" out of " + duration +  " minutes, how long have you done your workout for");
        while (true){

              if (sc.hasNextInt()) {
              answer2 = sc.nextInt();
              sc.nextLine();

              if (answer2 <= duration && answer2 >= 0) {
                  break;
              }
              }else {
                  sc.nextLine();
                  System.out.println("Error: Invalid entry. (enter an integer less than or equal to "+duration+")");
              }
              System.out.println("---------------------------------------");


          }
      // this calculates the percentage the user has of the workout and allows them to continue checking their progress or go back to menu
      while (true){
          double final_answer = ((double)answer2 / duration) * 100;
          System.out.println("--------------------------------------------");
          System.out.println(" you have comepleted " + final_answer + "% of your workout.");
          System.out.println("press 'r' to restart, 's' to stop, '<' to go back to menu or ENTER to update progress" );
          System.out.println("--------------------------------------------");
          System.out.println("what is your choice?");
          String choice = sc.nextLine().trim().toLowerCase();
          if (choice.equals("s")) {
              System.out.println("workout tracking stopped, Good job");
              Menu. menuFunctionality(username, userPosition, sc);
          }else if (choice.equals("r")) {
              System.out.println("restarting workout progress tracking...\n");
              trackWorkoutProgress(username, sc);

          }else if (choice.isEmpty()) {
              System.out.println("enter additional minutes completed: ");
              if (sc.hasNextInt()) {
                  int additional = sc.nextInt();
                  sc.nextLine();
                  if (answer2 + additional <= duration ) {
                      answer2 += additional;
                  }
              }

          }else if (choice.equals("<")) {
              System.out.println("enjoy your day ");
              Menu.menuFunctionality(username, userPosition, sc);

          }else {
              System.out.println("error, must be less than duration");
          }

      }

    */
    }

    /**
     * Adjusts the workout plan for a user aiming to reach an intermediate goal level.
     * The method retrieves user data, adjusts the workout duration and frequency,
     * and provides guidance based on their current and target fitness levels.
     * @param username   The username of the user whose workout plan is being adjusted.
     * @param sc         A Scanner object to read user input from the console.
     * @param filePath  The file path where user data is stored.
     * @throws Exception If there is an issue retrieving user data from the file.
     */
    public static void adjustWorkoutForIntermediateGoal( String username, Scanner sc, String filePath) throws Exception {
        String[] user = Data.getUserData(filePath, username);
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String durationstr = user[5];
        System.out.println("-------------------------------------");
        System.out.println("USERNAME :" + username );
        System.out.println("START LEVEL :" + startLevel );
        System.out.println("GOAL LEVEL :" + goalLevel );
        System.out.println("USER POSITION :" + userPosition );
        System.out.println("-------------------------------------");
        System.out.println("to achieve your goal level of  " + goalLevel + " from " + startLevel);


        int duration = 25;// initialize the duration incase we don't get a duration
        try {// convert the duration that we got from the text file to an int so we can use it for calculation
            duration = Integer.parseInt(durationstr.replaceAll("[^0-9]", ""));
        }catch (NumberFormatException e){
            System.out.println("Error: Duration data is missing.");
        }
        double new_duration = duration + 10;
        System.out.println("your new duration is " + new_duration + " minutes");
        if (frequency.equals("Weekly")) {
            frequency = "Daily";
            System.out.println("your new frequency to get to your goal is " + frequency);
        } else if (frequency.equals("Bi-weekly")) {
            String new_frequency = "Weekly";
            System.out.println("your new frequency to get to your goal is " + new_frequency);
        }else if (frequency.equals("Daily")) {
            String new_daily = "Daily";
            System.out.println("your new frequency to get to your goal is " + new_daily);
        }

        System.out.println("to return to menu enter '<' to end the progrom press 's' ");
        System.out.println("what is your choice ");
        while (true) {
            String answer = sc.nextLine().toLowerCase().trim();
            if (answer.isEmpty()) {
                continue;
            }

            if (answer.equals("s")) {
                System.out.println("enjoy your day");
                return;
            } else if (answer.equals("<")) {
                Menu.menuFunctionality(username, userPosition, sc);
                return;


            }else {
                System.out.println("Invalid answer. Try again.");
            }
            System.out.println("---------------------------------------");
        }


    }
    // this function uses getuserdata to get the data of the user and from that specific user it goes to the index of user and returns the value from that index
    // this information is then used to adjust the duration and frequency
    // in simple terms if the user has a goal of advance the need to train more often and for longer
    // this function then gives the user the option to end the system or go back to menu

    /**
     * Adjusts the workout plan for a user aiming to reach an advanced goal level.
     * The method retrieves user data, adjusts the workout duration and frequency,
     *  and provides guidance based on their current and target fitness levels.
     * @param username   The username of the user whose workout plan is being adjusted.
     * @param sc         A Scanner object to read user input from the console.
     * @param filePath  The file path where user data is stored.
     * @throws Exception If there is an issue retrieving user data from the file.
     */
    public static void adjustWorkoutForAdvancedGoal( String username, Scanner sc, String filePath) throws Exception {
        String[] user = Data.getUserData(filePath, username);
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String durationstr = user[5];
        System.out.println("-------------------------------------");
        System.out.println("USERNAME :" + username );
        System.out.println("START LEVEL :" + startLevel );
        System.out.println("GOAL LEVEL :" + goalLevel );
        System.out.println("USER POSITION :" + userPosition );
        System.out.println("-------------------------------------");
        System.out.println("to achieve your goal level of  " + goalLevel + " from "+ startLevel);


        int duration = 25;// initialize the duration incase we don't get a duration
        try {// convert the duration that we got from the text file to an int so we can use it for calculation
            duration = Integer.parseInt(durationstr.replaceAll("[^0-9]", ""));
        }catch (NumberFormatException e){
            System.out.println("Error: Duration data is missing.");
        }
        double new_duration = duration + 20;
        System.out.println("your new duration is " + new_duration + " minutes");
        if (frequency.equals("Weekly")) {
            frequency = "Daily";
            System.out.println("your new frequency to get to your goal of " + goalLevel+ " is " + frequency );
        }else if (frequency.equals("Bi-weekly")) {
            String new_frequency = "Weekly";
            System.out.println("your new frequency to get to your goal of " + goalLevel+ " is " + new_frequency);
        }else if (frequency.equals("Daily")) {
            String new_daily = "Daily";
            System.out.println("your new frequency to get to your goal of " + goalLevel + " is " + new_daily);
        }


        System.out.println("to return to menu enter '<' to end the progrom press 's' ");
        System.out.println("what is your choice ");

        while (true) {
            String answer = sc.nextLine().toLowerCase().trim();
            if (answer.isEmpty()){
                continue;
            }

            if (answer.equals("s")) {
                System.out.println("enjoy your day");
                return;
            } else if (answer.equals("<")) {
                Menu.menuFunctionality(username, userPosition, sc);
                return;


            }else {
                System.out.println("Invalid answer. Try again.");
                System.out.println("---------------------------------------");
            }

        }

    }

    // -------------------------------------------------------------

    // this works the same as advancedworkout goals but just adds 10 instead
    // this function uses getuserdata to get the data of the user and from that specific user it goes to the index of user and returns the value from that index
    // this information is then used to adjust the duration and frequency
    // in simple terms if the user has a goal of advance the need to train more often and for longer
    // this function then gives the user the option to end the system or go back to menu
    public static void adjustWorkoutForIntermediateGoal( String username, Scanner sc) throws Exception {
        String[] user = Data.getUserData("users.txt", username);
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String durationstr = user[5];
        System.out.println("-------------------------------------");
        System.out.println("USERNAME :" + username );
        System.out.println("START LEVEL :" + startLevel );
        System.out.println("GOAL LEVEL :" + goalLevel );
        System.out.println("USER POSITION :" + userPosition );
        System.out.println("-------------------------------------");
        System.out.println("to achieve your goal level of  " + goalLevel + " from " + startLevel);


        int duration = 25;// initialize the duration incase we don't get a duration
        try {// convert the duration that we got from the text file to an int so we can use it for calculation
            duration = Integer.parseInt(durationstr.replaceAll("[^0-9]", ""));
        }catch (NumberFormatException e){
            System.out.println("Error: Duration data is missing.");
        }
        double new_duration = duration + 10;
        System.out.println("your new duration is " + new_duration + " minutes");
        if (frequency.equals("Weekly")) {
            frequency = "Daily";
            System.out.println("your new frequency to get to your goal is " + frequency);
        }
        if (frequency.equals("Bi-weekly")) {
            String new_frequency = "Weekly";
            System.out.println("your new frequency to get to your goal is " + new_frequency);
        }else {
            if (frequency.equals("Daily")) {
                String new_daily = "Daily";
                System.out.println("your new frequency to get to your goal is " + new_daily);
            }
        }

        while (true) {
            System.out.println("to return to menu enter '<' to end the progrom press 's' ");
            System.out.println("what is your choice ");
            String answer = sc.nextLine().toLowerCase().trim();

            if (answer.equals("s")) {
                System.out.println("enjoy your day");
                return;
            } else if (answer.equals("<")) {
                Menu.menuFunctionality(username, userPosition, sc);
                return;


            }else {
                System.out.println("Invalid answer. Try again.");
            }
            System.out.println("---------------------------------------");
        }

    }




    // this function uses getuserdata to get the data of the user and from that specific user it goes to the index of user and returns the value from that index
    // this information is then used to adjust the duration and frequency
    // in simple terms if the user has a goal of advance the need to train more often and for longer
    // this function then gives the user the option to end the system or go back to menu
    public static void adjustWorkoutForAdvancedGoal( String username, Scanner sc) throws Exception {
        String[] user = Data.getUserData("users.txt", username);
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String durationstr = user[5];
        System.out.println("-------------------------------------");
        System.out.println("USERNAME :" + username );
        System.out.println("START LEVEL :" + startLevel );
        System.out.println("GOAL LEVEL :" + goalLevel );
        System.out.println("USER POSITION :" + userPosition );
        System.out.println("-------------------------------------");
        System.out.println("to achieve your goal level of  " + goalLevel + " from "+ startLevel);


        int duration = 25;// initialize the duration incase we don't get a duration
        try {// convert the duration that we got from the text file to an int so we can use it for calculation
            duration = Integer.parseInt(durationstr.replaceAll("[^0-9]", ""));
        }catch (NumberFormatException e){
            System.out.println("Error: Duration data is missing.");
        }
        double new_duration = duration + 20;
        System.out.println("your new duration is " + new_duration + " minutes");
        if (frequency.equals("Weekly")) {
            frequency = "Daily";
            System.out.println("your new frequency to get to your goal of " + goalLevel+ " is " + frequency );
        }
        if (frequency.equals("Bi-weekly")) {
            String new_frequency = "Weekly";
            System.out.println("your new frequency to get to your goal of " + goalLevel+ " is " + new_frequency);
        }else {
            if (frequency.equals("Daily")) {
                String new_daily = "Daily";
                System.out.println("your new frequency to get to your goal of " + goalLevel+ " is " + new_daily);
            }
        }

        while (true) {
            System.out.println("to return to menu enter '<' to end the progrom press 's' ");
            System.out.println("what is your choice ");
            String answer = sc.nextLine().toLowerCase().trim();

            if (answer.equals("s")) {
                System.out.println("enjoy your day");
                return;
            } else if (answer.equals("<")) {
                Menu.menuFunctionality(username, userPosition, sc);
                return;


            }else {
                System.out.println("Invalid answer. Try again.");
            }
            System.out.println("---------------------------------------");
        }

    }
}

