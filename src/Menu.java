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
        String userPosition = Data.getUserDirect("users.txt", userName, "WorkoutPlan");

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

        // Create a User object
        User newUser = new User(userName, password, "N/A", "N/A");

        // Attempt to add the user
        boolean success = dataStorage.addUser(newUser);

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
        }
        else {
            // Display an appropriate message if the registration fails due to an error
            System.out.println("--------------------------------------------");
            System.out.println("|  THERE WAS SOME ERROR STORING THE DATA.  |");
            System.out.println("--------------------------------------------");
        }
    }


    // TODO: Optimize the codes from below according to relevant class files.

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

        String password = Data.getUserDirect("users.txt", username, "Password");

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
                workoutDays = getValidIntegerInRange(sc, "ENTER THE NUMBER OF DAYS THAT YOU WANT TO WORKOUT " + selectedFrequency + "? ", 1, 30);
                selectedFrequency += "( "+ workoutDays + " days )";
                break;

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
            displayInlineList(Data.getWorkoutPlan().get(list[i]));
        }
    }

    /**
     * checks starting level and determines what to display next
     * @param level String start level
     * @return outputMessage a string that shows options to select
     */
    // checks starting level and determines what to display next
    public static String checkCurrentLevel(String level){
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
        if (!checkCurrentLevel(skillLevel).isEmpty()) {
            System.out.print(checkCurrentLevel(skillLevel));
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
                        System.out.println("Type '<' to go back: ");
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
     * Displays the training history for a user based on their position
     * @param username String representing the user's username
     * @param position String representing the user's position
     */
    public static void trackUserTrainingHistory(String username,String position) throws Exception {

        String password = Data.getUserDirect("users.txt", username, "Password");

        System.out.println("--------------------------------------------------------------------");
        System.out.println("View Training History >> "+position);
        System.out.println("--------------------------------------------------------------------");
        displayList(Data.getSkillAreas().get(position)); // Retrieve the list of skill areas for the given position
        DataStorage.modifyUserInfo(username, password, "Test123","users.txt",false);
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
        String[] skills = Data.getSkillAreas().get(userPosition);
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
                    String[] exercises = Data.getWorkoutPlan().get(skills[logProgressChoice-1]);
                    displayList(exercises);

                    int durationProgression;

                    // we want to loop here
                    LocalDate localDate = LocalDate.now();
                    sc.nextLine(); // consumes EOL
                    double percentage = 0;
                    for(String exercise : exercises){
                        durationProgression = getValidIntegerInRange(sc,"Log progress for "+exercise+" :",0,duration);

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

    public static void generateUserReport(Scanner sc, String username, String position) throws Exception {
        HashMap<String, String> userData = Data.getUserDatahashMap("users.txt", username);

        if (userData == null) {
            System.out.println("[!] USER NOT FOUND. CANNOT GENERATE REPORT.");
            return;
        }

        System.out.println("\n=============================================================");
        System.out.println("                      USER TRAINING REPORT                    ");
        System.out.println("=============================================================");
        System.out.printf("%-18s: %s%n", "Username", username);
        System.out.printf("%-18s: %s%n", "Starting Level", Data.getUserDirect("users.txt", username, "StartingLevel"));
        System.out.printf("%-18s: %s%n", "Goal Level", Data.getUserDirect("users.txt", username, "GoalLevel"));
        System.out.printf("%-18s: %s%n", "Workout Plan", Data.getUserDirect("users.txt", username, "WorkoutPlan"));
        System.out.printf("%-18s: %s%n", "Frequency", Data.getUserDirect("users.txt", username, "WorkoutFrequency"));
        System.out.printf("%-18s: %s%n", "Duration", Data.getUserDirect("users.txt", username, "Duration"));

        System.out.println("\n====================== TRAINING HISTORY ======================");
        System.out.printf("%-23s | %-20s | %-15s%n", "DATE RANGE", "WORKOUT", "COMPLETION %");
        System.out.println("--------------------------------------------------------------");

        String[] skillAreas = Data.getSkillAreas().get(position);

        for (String skill : skillAreas) {
            String fetchedUserData = Data.getUserDirect("users.txt", username, skill);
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

