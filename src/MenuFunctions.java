import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class MenuFunctions  {
    public static void loadUpSequence()throws Exception{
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
            handleLogin(sc);

        }

        else if (login.equalsIgnoreCase("S")){

            // Call handleSignup() that takes care of the signup process
            handleSignup(sc);
        }
    }

    /**
     * Handles user login by prompting for credentials and verifying them against stored data.
     * If login is successful, the user is directed to the main menu.
     *
     * @param sc The Scanner object used for user input.
     * @throws Exception If an error occurs during file reading or user validation.
     */
    public static void handleLogin(Scanner sc) throws Exception {

        // Prompt the user for their username
        System.out.print("USERNAME: ");
        String userName = sc.nextLine().trim().toLowerCase();

        // Ensure the username exists in the system
        while (!(ValidateUser.checkDuplicateUsername("users.txt", userName))) {
            System.out.println("USERNAME DOES NOT EXIST");
            System.out.print("USERNAME: ");
            userName = sc.nextLine().trim().toLowerCase();
        }

        // Prompt the user for their password
        System.out.print("PASSWORD: ");
        String password = sc.nextLine().trim();

        // Validate the password against stored credentials
        while (!(ValidateUser.checkPassword("users.txt", userName, password))) {
            System.out.println("INCORRECT PASSWORD");
            System.out.print("PASSWORD: ");
            password = sc.nextLine().trim();
        }

        // Login successful message
        System.out.println("--------------------------------------------------------------------");
        System.out.println("USER FOUND. LOGGING IN...");
        System.out.println("--------------------------------------------------------------------");

        // Retrieve the user's position from the data file
        String userPosition = DataStorage.getUserDirect("users.txt", userName, "WorkoutPlan");

        // Direct the user to the main menu
        menuFunctionality(userName, userPosition, sc);
    }

    /**
     * Handles user signup by prompting for a username and password, validating the input, and storing the user data in `users.txt`.
     * After registration, the user is directed to set up their skill levels.
     *
     * @param sc The Scanner object used for user input.
     * @throws Exception If an error occurs while storing user data.
     */
    public static void handleSignup(Scanner sc) throws Exception{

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

        // Prompt the user to create a username
        System.out.print("CREATE A USERNAME: ");
        String userName = sc.nextLine().trim().toLowerCase(); // Trims spaces and converts to lowercase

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
            System.out.print("CREATE A USERNAME: ");
            userName = sc.nextLine().trim().toLowerCase();
        }

        // Check for duplicate username to make sure that each username is unique
        while (ValidateUser.checkDuplicateUsername("users.txt", userName)) {
            System.out.println("--------------------------------------------------------------------");
            System.out.println("Username already exists.");
            System.out.print("CREATE A USERNAME: "); // Prompt user for a new username if the username entered already exists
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

        // Register the user by storing their username in `users.txt`
        // At this point, we do not yet have their skill levels, so we store `"N/A"` as placeholders
        // These will be updated later after the user selects their skill levels

        // Create a DataStorage object
        DataStorage dataStorage = new DataStorage("users.txt");

        // Create a GenerateReport.User object
        User newUser = new User(userName, password, "N/A", "N/A");

        // Attempt to add the user
        boolean success = dataStorage.addUser(newUser);

        if (success) {
            System.out.println("                 ------------------------------");
            System.out.println("                 |  REGISTERED SUCCESSFULLY!  |");
            System.out.println("                 ------------------------------");


            // Now that the user is successfully registered, we prompt them to select their skill levels
            // Call `levelChecker()` to ensure the user picks a valid skill level.
            Level[] levels = levelChecker(sc);

            // Once the user has set their skill levels, we collect their workout goals and store this data in `users.txt`.
            captureWorkoutData(sc, userName, levels);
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
    public static void captureWorkoutData(Scanner sc,String username, Level[] levels) throws Exception {

        String password = DataStorage.getUserDirect("users.txt", username, "Password");

        // Start by asking the user to choose a position
        System.out.println("--------------------------------------------------------------------");
        System.out.println("CHOOSE YOUR POSITION");
        System.out.println("--------------------------------------------------------------------");


        // Get the list of available positions from the Data class.
        // These positions are stored as keys in a hash map, where each position has a set of skill areas.
        // We extract only the position names and display them as options for the user.
        String[] positions = PlayerPositions.positionNames();
        displayList(positions);

        // Ensure the user selects a valid position (1, 2, or 3)
        int position; // Initialize position variable that stores the user input
        position = getValidIntegerInRange(sc, "CHOOSE A VALID POSITION ", 1, 3);


        // Store the selected position and display available workout sets
        String levelName = positions[position - 1]; // Get the position name based on user input
        String[] workSets = PlayerPositions.skillNames(levelName);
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

        // implementing enum Frequency class to Retrieve predefined workout frequency options
        String[] frequencyNames = Frequency.getFrequencyNames();
        Frequency[] frequencies = Frequency.values();
        System.out.println();


        displayList(frequencyNames); // Display available workout frequency options in a formatted list
        System.out.println();
        int workoutFrequency = getValidIntegerInRange(sc, "CHOOSE A FREQUENCY FOR WORKOUTS ", 1, 4);
        // capture frequency here
        String selectedFrequencyEnum = frequencies[workoutFrequency - 1].name();

        int workoutDays = 0;
        // switch statement to check if frequency is anything other than DAILY
        switch (workoutFrequency){
            case 2:
                // prompt
                System.out.println("--------------------------------------------------------------------");
                // prompting user for custom days
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT "+selectedFrequencyEnum + "? ",1, frequencies[workoutFrequency - 1].getDays());
                selectedFrequencyEnum += "( "+ workoutDays + " days )";
                break;
            case 3:
                System.out.println("--------------------------------------------------------------------");
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequencyEnum + "? ", 1, frequencies[workoutFrequency - 1].getDays());
                selectedFrequencyEnum += "( "+ workoutDays + " days )";
                break;
            case 4:
                System.out.println("--------------------------------------------------------------------");
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequencyEnum + "? ", 1, frequencies[workoutFrequency - 1].getDays());
                selectedFrequencyEnum += "( "+ workoutDays + " days )";
                break;

        }

        System.out.println("--------------------------------------------------------------------");
        int duration; // Initialize variable to store duration of each workout
        duration = getValidIntegerInRange(sc, "ENTER THE NUMBER OF MINUTES PER EXERCISE ", 5, 30);


        // Milestone! The user has successfully set their workout goal!
        String mileStoneMessage = """
                 ------------------------------
                 |    GOAL SET SUCCESSFULLY!  |
                 ------------------------------
                """;
        System.out.println();
        System.out.println(mileStoneMessage);

        // Update user info in users.txt to reflect the newly stored goal
        // Format the information in a text-friendly format
        String newInfo = DataStorage.formatTrainingData(
                username,// The user's name
                levels[0].name()+"["+levels[0].getCumulativeProgress()+"]", // Current skill level
                levels[1].name(), // Goal skill level
                positions[position-1], // The selected position
                selectedFrequencyEnum, // The chosen workout frequency
                duration); // The chosen duration in minutes

        // Write the formatted user data to the `users.txt` file to save their workout plan
        DataStorage.modifyUserInfo(username, password, newInfo,"users.txt",true);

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
            displayInlineList(Skills.valueOf(list[i]).getExercises());
        }
    }

    /**
     * checks starting level and determines what to display next
     * @param level String start level
     * @return outputMessage a string that shows options to select
     */
    // checks starting level and determines what to display next
    public static String checkCurrentLevel(String level){
        return switch (level) {
            case "Beginner" -> "ENTER YOUR GOAL SKILL LEVEL\n[Intermediate, Advanced] : ";
            case "Intermediate" -> "ENTER YOUR GOAL SKILL LEVEL\n[Advanced] : ";
            default -> "";
        };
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
     * @param sc scanner for user input
     * @return Level array
     */
    public static Level[] levelChecker(Scanner sc){
        int choice1, choice2; // choice1 is to record user choice for starting level, while choice2 is for goal level
        String[] levels = Level.getNames(); // get the names of enums Levels to display as options

        displayList(levels); // display as list of options
        System.out.println();
        choice1 = getValidIntegerInRange(sc, "SELECT YOUR CURRENT SKILL LEVEL", 1, 3);
        if (choice1 == 1) {
            displayList(Arrays.copyOfRange(levels,choice1,levels.length));
            System.out.println();
            choice2 = getValidIntegerInRange(sc, "SELECT YOUR CURRENT GOAL LEVEL", 1, 2)+1;
        } else if (choice1 == 2) {
            displayList(Arrays.copyOfRange(levels,choice1,levels.length));
            System.out.println();
            choice2 = getValidIntegerInRange(sc, "SELECT YOUR CURRENT GOAL LEVEL [1]: ", 1, 1)+2;
        } else {
            choice2 = choice1;
        }

        Level skillLevel = Level.valueOf(levels[choice1-1]);
        Level goalLevel = Level.valueOf(levels[choice2-1]);
        return new Level[] { skillLevel, goalLevel };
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


        // Create an instance of DataStorage
        DataStorage dataStorage = new DataStorage("users.txt");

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

        // create an instance of DisplayWorkoutPlan
        DisplayWorkoutPlan workoutPlan = new DisplayWorkoutPlan(userPosition.toUpperCase(),startLevel,goalLevel,duration,frequency);
        // call the displayWorkout method
        workoutPlan.displayWorkout();
        // display the prompt to return back to menu
        returnToMenu(sc,username,userPosition);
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
            menuOption = sc.next().toLowerCase();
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
            case "r":
                generateUserReport(sc, username, position);
                break;
            case "-1": // Exit case: closes the entire program and prints an exit message
                System.out.println("                 --------------------------------------------");
                System.out.println("                 |             EXITED SUCCESSFULLY!         |");
                System.out.println("                 --------------------------------------------");
                break;

        }
    }
    //TODO implement OOP here, use functions in LogWorkout Class here @geffery
    public static void logWorkoutProgress(String username, Scanner sc) throws Exception {

        // Create an instance of DataStorage
        DataStorage dataStorage = new DataStorage("users.txt");

        // Retrieve user data as an object
        User user = dataStorage.getUserData(username);

        // Extract user details using getter methods instead of array indexing
        String userPosition = user.getPosition();
        int duration = Integer.parseInt(user.getWorkoutDuration().replaceAll("[^0-9]", ""));

        System.out.println("--------------------------------------------------------------------");
        System.out.println("Log Workout Progress >> " + userPosition);
        System.out.println("--------------------------------------------------------------------");

        // Retrieve skills for the user's position
        //TODO you can implement WorkOut class here
        String[] skills = PlayerPositions.skillNames(userPosition);
        displayList(skills);

        int logProgressChoice;

        while(true){
            try{
                System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU :");
                logProgressChoice = sc.nextInt();
                if (logProgressChoice >=1 && logProgressChoice <=7) {
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Log Workout Progress >> "+userPosition+" >> "+skills[logProgressChoice-1]);
                    System.out.println("--------------------------------------------------------------------");
                    String[] exercises = Skills.valueOf(skills[logProgressChoice-1]).getExercises();
                    displayList(exercises);

                    int durationProgression;

                    // we want to loop here
                    LocalDate localDate = LocalDate.now();
                    sc.nextLine(); // consumes EOL
                    double percentage = 0;
                    for(String exercise : exercises){
                        durationProgression = getValidIntegerInRange(sc,"Log progress for "+exercise+" :",0,duration);
                        //TODO you can implement WorkOut class here
                        System.out.println("[*] Logged "+durationProgression+" / "+duration+" minutes for "+exercise);

                        percentage += ((double) durationProgression /duration)*100;

                    }

                    percentage = percentage / exercises.length;
                    String formattedDurationProgression = skills[logProgressChoice-1]+": "+ String.format("%.2f",percentage) + "% "+localDate;

                    // Use the retrieved password in the modifyUserInfo() call
                    dataStorage.modifyUserInfo(username, user.getPassword(), formattedDurationProgression, "users.txt", false);


                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Logged successfully :: "+String.format("%.2f",percentage)+"% "+skills[logProgressChoice-1]+" | "+localDate+" | ");
                    System.out.println("--------------------------------------------------------------------");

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

        returnToMenu(sc, username, userPosition);

    }
    //TODO implement OOP here, use functions in GenerateReport Class here @geffery
    public static void generateUserReport(Scanner sc, String username, String position) throws Exception {
        HashMap<String, String> userData = DataStorage.getUserDatahashMap("users.txt", username);

        if (userData == null) {
            System.out.println("[!] USER NOT FOUND. CANNOT GENERATE REPORT.");
            return;
        }

        System.out.println("\n=============================================================");
        System.out.println("                      USER TRAINING REPORT                    ");
        System.out.println("=============================================================");
        System.out.printf("%-18s: %s%n", "Username", username);
        System.out.printf("%-18s: %s%n", "Starting Level", DataStorage.getUserDirect("users.txt", username, "StartingLevel"));
        System.out.printf("%-18s: %s%n", "Goal Level", DataStorage.getUserDirect("users.txt", username, "GoalLevel"));
        System.out.printf("%-18s: %s%n", "Workout Plan", DataStorage.getUserDirect("users.txt", username, "WorkoutPlan"));
        System.out.printf("%-18s: %s%n", "Frequency", DataStorage.getUserDirect("users.txt", username, "WorkoutFrequency"));
        System.out.printf("%-18s: %s%n", "Duration", DataStorage.getUserDirect("users.txt", username, "Duration"));

        System.out.println("\n====================== TRAINING HISTORY ======================");
        System.out.printf("%-23s | %-20s | %-15s%n", "DATE RANGE", "WORKOUT", "COMPLETION %");
        System.out.println("--------------------------------------------------------------");

        String[] skillAreas = PlayerPositions.skillNames(position);

        for (String skill : skillAreas) {
            String fetchedUserData = DataStorage.getUserDirect("users.txt", username, skill);
            if (!fetchedUserData.equals("N/A")) {
                String percentage = fetchedUserData.split(" ")[0];
                String date = fetchedUserData.split(" ")[1];

                System.out.printf("%-20s | %-20s | %-15s%n", date + " - " + LocalDate.now(), skill, percentage);
            }
        }

        System.out.println("\n=============================================================");

        returnToMenu(sc, username, position);
    }

    public static void returnToMenu(Scanner sc, String username, String position) throws Exception {
        while (true) {
            System.out.print("\n[?] ENTER '-1' TO RETURN TO MENU: ");
            int choice = sc.nextInt();

            if (choice == -1) {
                menuFunctionality(username, position, sc);
                return;
            } else {
                System.out.println("[!] INVALID INPUT. PLEASE ENTER '-1' TO RETURN TO MENU.");
            }
        }
    }
}
