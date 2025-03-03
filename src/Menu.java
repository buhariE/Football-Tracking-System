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


        boolean success = Data.addUser("users.txt",userName, levels[0],levels[1]);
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

    /**
     * @param sc scanner to accept input
     * @param username string username entered during registration
     * @param levels array of strings length 2, to store start and goal level
     * @throws Exception
     */
    // Helper function to capture user workout related data
    public static void captureWorkoutData(Scanner sc,String username, String[] levels) throws Exception {

        // Start by asking the user to enter position
        System.out.println("--------------------------------------------------------------------");
        System.out.println("CHOOSE YOUR POSITION");
        System.out.println("--------------------------------------------------------------------");

        // gets an array string from Data class containing pre-defined values of position
        // getSkillArea is a hashmap in Data.java, the keys are predefined positions and the keys are corresponding
        // skill areas for each position.
        // we extract just the keys and display them as options for user to choose from

        String[] positions = Data.getSkillAreas().keySet().toArray(new String[0]);

        // helper method to display position options to user
        displayList(positions);

        // initialize position variable that stores the user input
        int position;
        // condition to check if the option chosen is valid
        while (true) {
            try {
                // loop till user selects right choice
                System.out.print("CHOOSE A VALID POSITION (1, 2 or 3): ");
                position = Integer.parseInt(sc.nextLine()); // Use nextLine() to avoid Scanner issues

                // Check if input is valid
                if (position >= 1 && position <= 3) {
                    // Exit loop if valid
                    break;
                } else {
                    System.out.println("[!] Invalid input. Please enter 1, 2, or 3.");
                }

            } catch (NumberFormatException e) {
                // Catch invalid non-integer input
                System.out.println("[!] Invalid input. Please enter a number.");
            }
        }






        // Depending on the position chosen display workout areas for that position
        // call getSkillAreas and pass the stored value of levelName which is the string returned from passing
        // int position into the arrays of keys retrieved from getSkillArea key sets
        String levelName = positions[position - 1]; //*
        String[] workSets = Data.getSkillAreas().get(levelName);
        System.out.println("--------------------------------------------------------------------");
        System.out.println(levelName);
        System.out.println("--------------------------------------------------------------------");
        System.out.println("[ ] Your position has the following workout Set");
        displayList(workSets);

        // option to expand workout areas to see their respective sets
        String expandWorkSet;

        while (true) {
            try {
                // gives users 2 options e - to expand skill areas and see the respective exercises in each skill area
                System.out.print("[ ] Type 'e' to expand skill areas or 'c' to continue, then press ENTER: ");
                expandWorkSet = sc.nextLine(); // Use nextLine() to avoid Scanner issues

                if (expandWorkSet.equals("e")){
                    // expanding skill areas,
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println(levelName);
                    System.out.println("--------------------------------------------------------------------");

                    // calls a helper function to properly format expended skill areas
                    displayExpandedList(workSets);
                    break;
                } else if (expandWorkSet.equals("c")){
                    // else just continue to picking frequency and duration
                    break;
                } else {
                    System.out.println("[!] Invalid input. Please enter either 'c' or 'e' to continue.");
                }

            } catch (NumberFormatException e) { // Catch invalid non-integer input
                System.out.println("[!] Invalid input");
            }
        }




        // get the frequency and duration for  workout from user
        System.out.println("--------------------------------------------------------------------");
        System.out.println("FREQUENCY FOR WORKOUTS");
        System.out.println("--------------------------------------------------------------------");

        // call getfrequency method in Data.java, it has an array of predefined options displayed to the user
        String[] frequency = Data.getfrequency();

        // call helper function to display option in formatted form
        displayList(frequency);
        // initialize variable to store option selected
        int workoutFrequency;

        // conditions to ensure valid frequency option is selected
        // conditions to ensure valid frequncy option is selected
        while (true) {
            try {
                System.out.print("CHOOSE A FREQUENCY FOR WORKOUTS (1, 2 or 3): ");
                workoutFrequency = Integer.parseInt(sc.nextLine());
                // option has to be between 1 and 3, there are 3 options to select from.
                if (workoutFrequency >= 1 && workoutFrequency <= 3) {
                    break;
                } else {
                    // input is out of range
                    System.out.println("[!] Invalid input. Please enter a number between 1 and 3.");
                }
            }catch(NumberFormatException e){
                // catch invalid inputs
                System.out.println("[!] Invalid input, please enter a number.");
            }
        }

        // initialize variable to store duration input
        int duration;
         // handle invalid  duration characters
        while (true) {
            try{
                System.out.print("Enter number of minutes per Frequency (min: 10, Max: 60): ");
                duration = Integer.parseInt(sc.nextLine());
                // checks if duration entered is between 10 or 60 mins
                if (duration >= 10 && duration <= 60) {
                    // if duration is valid, break out of loop and continue program
                    break;
                } else {
                    // invalid range is entered advice user on valid inputs
                    System.out.println("[!] Invalid input, duration must be between 10 and 60 mins");

                }

            } catch (NumberFormatException e) {
                // catch other invalid inputs
                System.out.println("[!] Invalid input");
            }
        }




        // milestone ! the user has successfully stored a goal !
        System.out.println("                 ------------------------------");
        System.out.println("                 |    GOAL SET SUCCESSFULLY!  |");
        System.out.println("                 ------------------------------");

        // update user info in users.txt to reflect stored goal
        // first format the information in text friendly manner
        String newinfo = Data.formatTrainigData(username,levels[0],levels[1],positions[position-1],frequency[workoutFrequency-1],duration);
        // then write to users.txt file to store data.
        Data.modifyUserInfo(username,newinfo,"users.txt");

        menuFunctionality(username,positions[position-1],sc);
    }

    /**
     * display helper functions: they display a 2d array in a formatted form
     * @param list  1D String array
     */
    // display helper functions: they display a 2d array in a formatted form
    public static void displayList(String[] list){
        for (int i = 0; i < list.length; i++) {
            System.out.println("["+(i+1)+"] "+list[i]);
        }
    }

    /**
     * over load this function to display another list with duration
     * @param list 1D String array
     * @param duration String duration
     */
    // over load this function to display another list with duration
    public static void displayList(String[] list, String duration){
        for (int i = 0; i < list.length; i++) {
            System.out.println(" - "+list[i]+"("+duration+")");
        }
    }

    /**
     * display list in an inline format
     * @param list 1D String array
     */
    // display list in an inline format
    public static void displayInlineList(String[] list){
        System.out.println("   >>> "+ Arrays.toString(list));
    }

    /**
     * display list in an expanded form
     * @param list 1D String array
     */
    // display list in an expanded form
    public static void displayExpandedList(String[] list){
        for (int i = 0; i < list.length; i++) {
            System.out.println("["+(i+1)+"] "+list[i]);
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
     * helper function to validate spelling and format of input level
     * @param validSkillSet Hashmaps of valid levels
     * @param sc Scanner to read inputs
     * @return String array
     */
    // helper function to validate spelling and format of input level
    public static String[] levelChecker(HashSet<String> validSkillSet,Scanner sc){
        int count = 0; // Counter to store the number of times the user attempts to input Skill Level
        String skillLevel;
        String goalLevel;
        while(true){
            System.out.print("ENTER YOUR CURRENT SKILL LEVEL\n[Beginner, Intermediate, Advanced] : ");
            skillLevel = sc.nextLine().trim();

            if (validSkillSet.contains(skillLevel)){
                break;
            }
            else{
                System.out.println();
                System.out.println("Invalid Skill Level.");
            }

            count++;

            // Check of the user fails to correctly input the Skill Level 3 consecutive times and display a message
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
        if (!checkCurentLevel(skillLevel).isEmpty()) {
            System.out.print(checkCurentLevel(skillLevel));
            goalLevel = sc.nextLine().trim();

        } else {
            goalLevel = "N/A";
        }
        return new String[]{skillLevel,goalLevel};
    }

    // displays a centered menu item
    public static void displayCenteredMenu(){
        System.out.println();
        System.out.println("------------------------------------------------");
        System.out.println("|                      MENU                    |");
        System.out.println("------------------------------------------------");
        System.out.println("| [G]  Generate Workout Plan                   |");
        System.out.println("| [L]  Log Workout Progress                    |");
        System.out.println("| [T]  Track Progress                          |");
        System.out.println("| [V]  View Training History                   |");
        System.out.println("| [-1] Exit                                    |");
        System.out.println("------------------------------------------------");
        System.out.println();


    }

    /**
     * menu item 'G' : displays workout details
     * @param username String username
     * @param position String position
     * @param sc Scanner to read user inputs
     * @throws Exception catch exceptions
     */
    // menu item 'G' : displays workout details
    public static void generateWorkoutPlan(String username,String position,Scanner sc) throws Exception {
        // call getuserData from Data class, it reads users.txt for user and return an Array of strings
        String[] user = Data.getuserData("users.txt",username);
        // ensure user is not null
        assert user != null;
        // decompose this Array into useful variables
        String startLevel = user[1];
        String goalLevel = user[2];
        String userPosition = user[3];
        String frequency = user[4];
        String duration = user[5];

        System.out.println("--------------------------------------------------------------------");
        System.out.println("GENERATE WORKOUT PLAN >>"+position);
        System.out.println("--------------------------------------------------------------------");

        // Print the skill areas and training sets in each with the frequency at the top
        System.out.println(frequency+" Exercises");
        String[] workOutPlans = Data.getSkillAreas().get(userPosition);
        for (int i = 0; i < workOutPlans.length; i++) {
            int trainingsetSize = Data.getWorkoutPlan().get(workOutPlans[i]).length;
            System.out.println("    ["+(i+1)+"] "+workOutPlans[i]+"  ( "+(trainingsetSize)+" training sets )");
        }

        // this part allow user to expand each skill area and see the trainings and duration for each
        int trainingSet;
        // handle error catching and invalid inputs
        while (true){
            try{
                System.out.print("Type 1 through 7 to expand a particular training set or -1 to view Menu: ");
                sc.nextLine(); // consumes EOL
                trainingSet = sc.nextInt();
                // check if the option typed in is in range
                if(trainingSet <=7 && trainingSet >= 1){
                    // expand based on selection
                    String skilltoExpand = Data.getSkillAreas().get(userPosition)[trainingSet-1];
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("GENERATE WORKOUT PLAN >>"+position+" >>"+skilltoExpand);
                    System.out.println("--------------------------------------------------------------------");
                    displayList(Data.getWorkoutPlan().get(skilltoExpand),duration);
                    // allow user to go back to menu before
                    System.out.println("Type '<' to go back: <");
                    String back = sc.next();
                    while (!(back.equals("<"))) {
                        System.out.println("Type '<' to go back: <");
                        back = sc.next();
                    }
                    // going back to work out menu
                    generateWorkoutPlan(username,position,sc);
                    break;
                } else if (trainingSet == -1){ // exit to main menu condition
                    menuFunctionality(username,userPosition,sc);
                    break;
                } else {
                    // catch any other invalid inputs
                    System.out.println("[!] Invalid input. Enter a number between 1 and 7.");
                }
            } catch (InputMismatchException e) {
                System.out.println("[!] Invalid input.");
            }
        }



    }
    // all this function does is track the user goals so if this function is called it
    //starts by storing the goal level the user input as a string and then
    // basicaly if the goal is intermediate it calls intermediate goal function but if its advanced it calls the advanced goal function
    // if somehow no goal was added then it shows no goal was found
    // catch expection catchs the error and gives an option for debugging
    public static void trackUserGoal(String username,  Scanner sc, String FILE_PATH) {
        try {
            String goalLevel = Data.getUserGoal(FILE_PATH, username);

            if (goalLevel.equalsIgnoreCase("Intermediate")) {
                Data.adjustWorkoutForIntermediateGoal( username, sc);
            } else if (goalLevel.equalsIgnoreCase("Advanced")) {
                Data.adjustWorkoutForAdvancedGoal( username, sc);
            } else {
                System.out.println("No goal was found.");
            }

        } catch (Exception e) {
            System.out.println("An error occurred while tracking user goal: " + e.getMessage());
            e.printStackTrace(); //  Prints the full error stack trace for debugging
        }
    }



    /**
     * @param username String username
     * @param position String position
     */
    // Track History
    public static void trackUserTrainingHistory(String username, String position) {
        System.out.println("--------------------------------------------------------------------");
        System.out.println("View Training History >> " + position);
        System.out.println("--------------------------------------------------------------------");
        displayList(Data.getSkillAreas().get(position));
    }

    /**
     * displays menu and allow user to select options, go back or exit menu
     * @param username String username
     * @param position String position
     * @param sc Scanner to read user inouts
     * @throws Exception catches exceptions
     */
    // displays menu and allow user to select options, go back or exit menu
    public static void menuFunctionality(String username,String position,Scanner sc) throws Exception {
        // displays centered menu by calling helper function
        displayCenteredMenu();
        // an array of acceptable menu options
        String[] acceptableMenuOption = {"g", "l", "t","v","G","L","T","V","-1"};
        System.out.print("CHOOSE A MENU OPTION ABOVE : ");
        String menuOption = sc.next();

        // handles invalid inputs
        while (!(Arrays.asList(acceptableMenuOption).contains(menuOption))) {
            // will run loop as far as the input is not in acceptableMenuOption
            System.out.println("[!] Invalid input");
            displayCenteredMenu();
            System.out.print("CHOOSE A MENU OPTION ABOVE : ");
            menuOption = sc.next();
            System.out.println();
        }

        // switch handles menu selection, menu options are case in-sensitive
        switch (menuOption){
            case "g":
            case "G":
                generateWorkoutPlan(username,position,sc);
                break;
            case "t":
            case "T":
                trackUserTrainingHistory(username,position);
                break;
            case "l":
                case "L":

                    Data.trackworkoutprogress(username, sc);// calls track workout progress when L or l is entered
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


}