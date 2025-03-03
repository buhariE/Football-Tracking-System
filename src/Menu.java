
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Menu {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("WELCOME TO SOCCER TRAINING SYSTEM! (PRESS ENTER)");
        String initial = sc.nextLine();

        // Make sure that the system doesn't load before the user presses ENTER
        while (!(initial.isEmpty())) {
            System.out.print("PRESS ENTER TO CONTINUE");
            initial = sc.nextLine();
        }

        System.out.println("--------------------------------------------------------------------");
        System.out.println("LET'S CREATE A USERNAME");
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Username Requirements:");
        System.out.println("1. Must not be empty.");
        System.out.println("2. Must not start with a number.");
        System.out.println("3. Must only have letters, numbers, and underscores.");
        System.out.println("4. Must be at least 4 characters long.");
        System.out.println("--------------------------------------------------------------------");


        System.out.print("ENTER YOUR USERNAME: ");
        String userName = sc.nextLine().trim().toLowerCase(); // Removes whitespace at the beginning and the end of the input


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
                case 5:
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Username can not be all numbers.");
                    break;
            }
            System.out.print("ENTER YOUR USERNAME: ");
            userName = sc.nextLine().trim().toLowerCase();
        }

        // Check for duplicate username
        while (Data.checkDuplicateUsername("users.txt", userName)) {
            System.out.println("--------------------------------------------------------------------");
            System.out.println("Username already exists.");
            System.out.print("ENTER YOUR USERNAME: ");
            userName = sc.nextLine().trim();
        }
        System.out.println("--------------------------------------------------------------------");

        // Implement a Hash Set to store the valid Skill Set
        HashSet<String> validSkillSet = new HashSet<>();
        validSkillSet.add("Beginner");
        validSkillSet.add("Intermediate");
        validSkillSet.add("Advanced");

        // store user level
        String[] levels = levelChecker(validSkillSet, sc);


        boolean success = Data.addUser("users.txt", userName, levels[0], levels[1]);
        if (success) {
            System.out.println("                 ------------------------------");
            System.out.println("                 |  REGISTERED SUCCESSFULLY!  |");
            System.out.println("                 ------------------------------");


            // Captures user's goal data and store in users.txt file
            captureWorkoutData(sc, userName, levels);

        } else {
            System.out.println("--------------------------------------------");
            System.out.println("|  THERE WAS SOME ERROR STORING THE DATA.  |");
            System.out.println("--------------------------------------------");
        }
    }

    // Helper function to validate username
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

    // Helper function to capture user workout related data
    public static void captureWorkoutData(Scanner sc, String username, String[] levels) throws Exception {

        // Start by asking the user to enter position
        System.out.println("--------------------------------------------------------------------");
        System.out.println("CHOOSE YOUR POSITION");
        System.out.println("--------------------------------------------------------------------");

        // gets an array string from Data class containing pre-defined values of position
        String[] positions = Data.getSkillAreas().keySet().toArray(new String[0]);
        displayList(positions); // helper method to display position options to user

        int position;
        // condition to check if the option chosen is valid
        while (true) {
            try {
                System.out.print("CHOOSE A VALID POSITION (1, 2 or 3): ");
                position = Integer.parseInt(sc.nextLine()); // Use nextLine() to avoid Scanner issues

                if (position >= 1 && position <= 3) { // Check if input is valid
                    break; // Exit loop if valid
                } else {
                    System.out.println("[!] Invalid input. Please enter 1, 2, or 3.");
                }

            } catch (NumberFormatException e) { // Catch invalid non-integer input
                System.out.println("[!] Invalid input. Please enter a number.");
            }
        }


        // Depending on the position chosen display workout areas for that position
        String levelName = Data.getSkillAreas().keySet().toArray()[position - 1].toString();
        String[] worksets = Data.getSkillAreas().get(levelName);
        System.out.println("--------------------------------------------------------------------");
        System.out.println(levelName);
        System.out.println("--------------------------------------------------------------------");
        System.out.println("[ ] Your position has the following workout Set");
        displayList(worksets);

        // option to expand workout areas to see their respective sets
        String workoutSet;

        while (true) {
            try {
                System.out.print("[ ] Type 'e' to expand workout set or 'c' to continue, then press ENTER: ");
                workoutSet = sc.nextLine(); // Use nextLine() to avoid Scanner issues

                if (workoutSet.equals("e")) {
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println(levelName);
                    System.out.println("--------------------------------------------------------------------");
                    displayExpandedList(worksets);
                    break;
                } else if (workoutSet.equals("c")) {
                    break;
                } else {
                    System.out.println("[!] Invalid input");
                }

            } catch (NumberFormatException e) { // Catch invalid non-integer input
                System.out.println("[!] Invalid input");
            }
        }


        // get the frequency and duration for  workout from user
        System.out.println("--------------------------------------------------------------------");
        System.out.println("FREQUENCY FOR WORKOUTS");
        System.out.println("--------------------------------------------------------------------");
        String[] frequency = Data.getfrequency();
        displayList(frequency);
        int workoutFrequency;

        // conditions to ensure valid frequncy option is selected
        while (true) {
            try {
                System.out.print("CHOOSE A FREQUENCY FOR WORKOUTS (1, 2 or 3): ");
                workoutFrequency = Integer.parseInt(sc.nextLine());
                if (workoutFrequency >= 1 && workoutFrequency <= 3) {
                    break;
                } else {
                    System.out.println("[!] Invalid input. Please enter a number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input");
            }
        }


        int duration;    // stored as an int
        // handle invalid  duration characters
        while (true) {
            try {
                System.out.print("Enter number of minutes per Frequency (min: 10, Max: 60): ");
                duration = Integer.parseInt(sc.nextLine());
                if (duration >= 10 && duration <= 60) {
                    break;
                } else {
                    System.out.println("[!] Invalid input");

                }

            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input");
            }
        }


        // milestone !
        System.out.println("                 ------------------------------");
        System.out.println("                 |    GOAL SET SUCCESSFULLY!   |");
        System.out.println("                 ------------------------------");

        String newinfo = Data.formatTrainigData(username, levels[0], levels[1], positions[position - 1], frequency[workoutFrequency - 1], duration);
        Data.modifyUserInfo(username, newinfo, "users.txt");

        menuFunctionality(username, positions[position - 1], sc);
    }

    // display helper functions: they display a 2d array in a formatted form
    public static void displayList(String[] list) {
        for (int i = 0; i < list.length; i++) {
            System.out.println("[" + (i + 1) + "] " + list[i]);
        }
    }

    public static void displayList(String[] list, String duration) {
        for (int i = 0; i < list.length; i++) {
            System.out.println(" - " + list[i] + "(" + duration + ")");
        }
    }

    public static void displayInlineList(String[] list) {
        System.out.println("   >>> " + Arrays.toString(list));
    }

    public static void displayExpandedList(String[] list) {
        for (int i = 0; i < list.length; i++) {
            System.out.println("[" + (i + 1) + "] " + list[i]);
            displayInlineList(Data.getWorkoutPlan().get(list[i]));
        }
    }

    // checks starting level and determines what to display next
    public static String checkCurentLevel(String level) {
        String outputMessage = "";
        switch (level) {
            case "Beginner":
                outputMessage = "ENTER YOUR GOAL SKILL LEVEL\n[Intermediate, Advanced] : ";
                break;
            case "Intermediate":
                outputMessage = "ENTER YOUR GOAL SKILL LEVEL\n[Advanced] : ";
                break;
        }
        return outputMessage;
    }

    // helper function to validate spelling and format of input level
    public static String[] levelChecker(HashSet<String> validSkillSet, Scanner sc) {
        int count = 0; // Counter to store the number of times the user attempts to input Skill Level
        String skillLevel;
        String goalLevel;
        while (true) {
            System.out.print("ENTER YOUR CURRENT SKILL LEVEL\n[Beginner, Intermediate, Advanced] : ");
            skillLevel = sc.nextLine().trim();

            if (validSkillSet.contains(skillLevel)) {
                break;
            } else {
                System.out.println();
                System.out.println("Invalid Skill Level.");
            }

            count++;

            // Check of the user fails to correctly input the Skill Level 3 consecutive times and display a message
            if (count % 3 == 0) {
                System.out.println("--------------------------------------------------------------------");
                System.out.println("You have already attempted " + count + " times.\n" +
                        "\nPLEASE MAKE SURE:" +
                        "\nThe Skill Level starts with a Capital Letter, " +
                        "\nThe spelling is correct, and " +
                        "\nIt is one of the three Skill Sets mentioned.");
                System.out.println("--------------------------------------------------------------------");
            }
        }
        if (!checkCurentLevel(skillLevel).isEmpty()) {
            System.out.print(checkCurentLevel(skillLevel));
            goalLevel = sc.nextLine().trim();

        } else {
            goalLevel = "N/A";
        }
        return new String[]{skillLevel, goalLevel};
    }

    // displays a centered menu item
    public static void displayCenteredMenu(Scanner sc) {
        System.out.println();
        System.out.println();

        System.out.println("                        |    MENU   |");
        System.out.println("                 [G] Generate Workout Plan");
        System.out.println("                 [L] Log Workout Progress");
        System.out.println("                 [T] Track Progress");
        System.out.println("                 [V] View Training History");
        System.out.println("                [-1] Exit");
        System.out.println();


    }

    // menu item 'G' : displays workout details
    public static void generateWorkoutPlan(String username, String position, Scanner sc) throws Exception {
        String[] user = Data.getUserData("users.txt", username);
        assert user != null;
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String duration = user[5];

        System.out.println("--------------------------------------------------------------------");
        System.out.println("GENERATE WORKOUT PLAN >>" + position);
        System.out.println("--------------------------------------------------------------------");

        // if user just logged in
        System.out.println(frequency + " Exercises");
        String[] workOutPlans = Data.getSkillAreas().get(userPosition);
        for (int i = 0; i < workOutPlans.length; i++) {
            int trainingsetSize = Data.getWorkoutPlan().get(workOutPlans[i]).length;
            System.out.println("    [" + (i + 1) + "] " + workOutPlans[i] + "  ( " + (trainingsetSize) + " training sets )");
        }
        System.out.print("Type 1 through 7 to expand a particular training set or -1 to view Menu: ");
        int trainingSet = sc.nextInt();
        while (trainingSet <= 7 && trainingSet >= 1) {

            String skilltoExpand = Data.getSkillAreas().get(userPosition)[trainingSet - 1];
            System.out.println("--------------------------------------------------------------------");
            System.out.println("GENERATE WORKOUT PLAN >>" + position + " >>" + skilltoExpand);
            System.out.println("--------------------------------------------------------------------");
            displayList(Data.getWorkoutPlan().get(skilltoExpand), duration);
            System.out.println("Type '<' to go back: <");
            String back = sc.next();
            while (!(back.equals("<"))) {
                System.out.println("Type '<' to go back: <");
                back = sc.next();
            }
            trainingSet = -1;
            generateWorkoutPlan(username, userPosition, sc);
        }

        if (trainingSet == -1) {
            menuFunctionality(username, userPosition, sc);
        } else {
            System.out.print("Type 1 through 7 to expand a particular training set or -1 to view Menu: ");
            trainingSet = sc.nextInt();

        }

        // user persistent data

    }
    // all this function does is track the user goals so if this function is called it
    //starts by storing the goal level the user input as a string and then
    // basicaly if the goal is intermediate it calls intermediate goal function but if its advanced it calls the advanced goal function
    // if somehow no goal was added then it shows no goal was found
    // catch expection catchs the error and gives an option for debugging

    /**
     *  Tracks the user's goal level and adjusts their workout plan accordingly.
     *  If the goal level is "Intermediate" or "Advanced," the appropriate
     *   workout adjustment method is called. If no goal is found, an error message is displayed.
     * @param username   The username of the user whose goal is being tracked.
     * @param sc         A Scanner object to read user input from the console.
     * @param FILE_PATH  The file path where user data is stored.
     */
    public static void trackUserGoal(String username,  Scanner sc, String FILE_PATH) {
        try {
            String goalLevel = Data.getUserGoal(FILE_PATH, username);

            if (goalLevel.equalsIgnoreCase("Intermediate")) {
                adjustWorkoutForIntermediateGoal( username, sc, FILE_PATH);
            } else if (goalLevel.equalsIgnoreCase("Advanced")) {
                adjustWorkoutForAdvancedGoal( username, sc,FILE_PATH);
            } else {
                System.out.println("No goal was found.");
            }

        } catch (Exception e) {
            System.out.println("An error occurred while tracking user goal: " + e.getMessage());
            e.printStackTrace(); //  Prints the full error stack trace for debugging
        }
    }



    // Track History
    public static void trackUserTrainingHistory(String username, String position) {
        System.out.println("--------------------------------------------------------------------");
        System.out.println("View Training History >> " + position);
        System.out.println("--------------------------------------------------------------------");
        displayList(Data.getSkillAreas().get(position));
    }

    // displays menu and allow user to select options, go back or exit menu
    public static void menuFunctionality(String username, String position, Scanner sc) throws Exception {
        displayCenteredMenu(sc);
        String[] acceptableMenuOption = {"g", "l", "t", "v", "G", "L", "T", "V", "-1"};
        System.out.print("CHOOSE A MENU OPTION ABOVE : ");
        String menuOption = sc.next();
//        System.out.println();
        while (!(Arrays.asList(acceptableMenuOption).contains(menuOption))) {
            System.out.println("[!] Invalid input");
            displayCenteredMenu(sc);
            System.out.print("CHOOSE A MENU OPTION ABOVE : ");
            menuOption = sc.next();
            System.out.println();
        }

        switch (menuOption) {
            case "g":
            case "G":
                generateWorkoutPlan(username, position, sc);
                break;
            case "t":
            case "T":
                trackUserGoal(username,sc, "users.txt");// still needs some work
                break;
            case "l":
                case "L":

                    Data.trackWorkoutProgress(username, sc);// calls track workout progress when L or l is entered
                    break;
            case "-1":
                System.out.println("                 ------------------------------");
                System.out.println("                 |             EXIT !         |");
                System.out.println("                 ------------------------------");
                break;
            default:
                System.out.println("___");
                break;
        }
    }

    /**
     * Adjusts the workout plan for a user aiming to reach an intermediate goal level.
     * The method retrieves user data, adjusts the workout duration and frequency,
     * and provides guidance based on their current and target fitness levels.
     * @param username   The username of the user whose workout plan is being adjusted.
     * @param sc         A Scanner object to read user input from the console.
     * @param FILE_PATH  The file path where user data is stored.
     * @throws Exception If there is an issue retrieving user data from the file.
     */
    public static void adjustWorkoutForIntermediateGoal( String username, Scanner sc, String FILE_PATH) throws Exception {
        String[] user = Data.getUserData(FILE_PATH, username);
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
     * @param FILE_PATH  The file path where user data is stored.
     * @throws Exception If there is an issue retrieving user data from the file.
     */
    public static void adjustWorkoutForAdvancedGoal( String username, Scanner sc, String FILE_PATH) throws Exception {
        String[] user = Data.getUserData(FILE_PATH, username);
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
}

