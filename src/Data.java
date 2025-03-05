import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class Data {
    private static final HashMap<String, String> formatedUserData = new HashMap<>();
    public static HashMap<String, HashMap<String, String>> userInformation = new HashMap<>();

    private static final HashMap<String, String[]> skillAreas = new HashMap<>();
    private static final HashMap<String, String[]> workoutPlan = new HashMap<>();
    private static final String[] workoutFrequency  = {"DAILY", "WEEKLY", "BI-WEEKLY", "CUSTOM"};
    private static final String[] customFrequency  = {"WEEKLY", "BI-WEEKLY", "MONTHLY"};


    // hash maps to store skills
    public static HashMap<String, String[]> getSkillAreas() {
        skillAreas.put("Attacking", new String[] { "Stamina", "Speed", "Shooting","Aerial","Ball control","Dribbling","Passing" });
        skillAreas.put("Defending", new String[] { "Agility", "Speed", "Crossing","Aerial","Ball control","Tackling","Passing" });
        skillAreas.put("Goal keeping", new String[] { "Agility", "Distribution", "Crossing","Diving","Ball control","Reflex","Passing" });
        return skillAreas;
    };

    // array of frequency of workout
    public static String[] getFrequency() {
        return workoutFrequency;
    }

    public static String[] getCustomFrequency(){
        return customFrequency;
    }


    // store user goal information
    public static String formatTrainingData(String username, String startLevel, String goalLevel, String workoutPLan, String workoutFrequency, int duration) {
        // might not need this later om
        formatedUserData.put("StartingLevel", startLevel);
        formatedUserData.put("GoalLevel", goalLevel);
        formatedUserData.put("WorkoutPlan[ "+workoutPLan+" ]","("+" "+Arrays.toString(skillAreas.get(workoutPLan))+", "+workoutFrequency+", "+duration+")");
        userInformation.put(username, formatedUserData);
        return "UserName: "+username+", StartingLevel: "+startLevel+", GoalLevel: "+goalLevel+", WorkoutPlan: "+workoutPLan+", WorkoutFrequency: "+workoutFrequency+", Duration: "+duration+" minutes";
    };

    public static String generateRecommendedWorkoutPlan(String username,String workoutPlan) {
        return userInformation.get(username).get("WorkoutPlan[ "+workoutPlan+" ]");
    }


    /**
     * @return HashMap of training sets for each skill
     */
    // hash maps to store workouts for skill area
    public static HashMap<String, String[]> getWorkoutPlan() {
        HashSet<String> processedSkills = new HashSet<>();

        for (String[] skills : skillAreas.values()) {
            for (String skill : skills) {
                if (!processedSkills.contains(skill)) {
                    processedSkills.add(skill);

                    switch (skill) {
                        case "Stamina":
                            workoutPlan.put(skill, new String[]{"Interval Running", "Shuttle Runs", "Endurance Drills", "Sprints with Ball", "Agility Ladder"});
                            break;
                        case "Speed":
                            workoutPlan.put(skill, new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"});
                            break;
                        case "Shooting":
                            workoutPlan.put(skill, new String[]{"Finishing Drills", "One-Touch Shooting", "Long-Range Shots", "Penalty Kicks", "Volleys"});
                            break;
                        case "Aerial":
                            workoutPlan.put(skill, new String[]{"Jump Training", "Heading Drills", "Aerial Challenges", "Chest Control", "Timed Jumps"});
                            break;
                        case "Ball control":
                            workoutPlan.put(skill, new String[]{"Cone Dribbling", "First Touch Drills", "Close Control Dribbling", "Juggling", "Wall Passing"});
                            break;
                        case "Dribbling":
                            workoutPlan.put(skill, new String[]{"1v1 Dribbling", "Cone Weaving", "Speed Dribbling", "Dribble and Shoot", "Change of Direction"});
                            break;
                        case "Passing":
                            workoutPlan.put(skill, new String[]{"Short Passing Drills", "Long Ball Practice", "One-Touch Passing", "Through Ball Training", "Wall Passing"});
                            break;
                        case "Agility":
                            workoutPlan.put(skill, new String[]{"Lateral Hops", "Speed Ladder", "Cone Drills", "Quick Turns", "Explosive Starts"});
                            break;
                        case "Crossing":
                            workoutPlan.put(skill, new String[]{"Crossing Under Pressure", "Timed Crosses", "Cut-back Crosses", "Long Ball Accuracy", "Driven Crosses"});
                            break;
                        case "Tackling":
                            workoutPlan.put(skill, new String[]{"Standing Tackles", "Slide Tackles", "Interception Drills", "One-on-One Defense", "Shoulder Challenges"});
                            break;
                        case "Distribution":
                            workoutPlan.put(skill, new String[]{"Throwing Accuracy", "Goal Kicks", "Punt Practice", "Quick Passes", "Rolling Distribution"});
                            break;
                        case "Diving":
                            workoutPlan.put(skill, new String[]{"Low Dive Saves", "High Dive Saves", "Angle Blocking", "One-Handed Saves", "Diving Reflex Drills"});
                            break;
                        case "Reflex":
                            workoutPlan.put(skill, new String[]{"Reaction Ball Drills", "Rapid Shot Stops", "Reflex Training Lights", "Fast Hand-Eye Coordination", "Close-Range Saves"});
                            break;
                        default:
                            break;
                    }
                }
            }
        }
        return workoutPlan;
    };


    /**
     * Adds a new user to the file if the username does not already exist.
     *
     * @param filename The name of the file where user data is stored.
     * @param userName The username to be added.
     * @param skillLevel The skill level of the user.
     * @param goalSkill The skill goal of the user.
     * @return true if the user was successfully added, false if the username already exists.
     * @throws Exception If an error occurs during file operations.
     */
    public static boolean addUser (String filename, String userName, String skillLevel,String goalSkill) throws Exception {
        // Check if the username already exists in the file
        if (checkDuplicateUsername(filename, userName)){
            return false;
        }

        // Store the user data in the file if the username does not exist
        storeDataToFile(filename,userName, skillLevel,goalSkill);
        return true; // Return true indicating successful addition of the user
    }


    /**
     * Reads the specified file and checks if a given username already exists.
     *
     * @param filename The name of the file containing user data.
     * @param inputUsername The username to check for duplicates.
     * @return true if the username already exists, false otherwise.
     * @throws Exception
     */
    // Read the file user.txt and checks for any Duplicate username
    public static boolean checkDuplicateUsername(String filename, String inputUsername) throws Exception {

        FileReader file = new FileReader(filename);
        BufferedReader br = new BufferedReader(file);

        String line = br.readLine();

        while(line != null) {
            String [] separation = line.split(",");

            if (separation.length >= 2) {
                String userName = separation[0].split(" ")[1];

                if (userName.equals(inputUsername.toLowerCase())){
                    br.close();
                    return true;
                }

            }
            line = br.readLine();
        }
        br.close();
        return false;
    }

    // Appends data to the file
    public static void storeDataToFile(String filename, String userName, String skillLevel, String goalLevel) throws Exception {
        try {
            File file = new File(filename);
            FileWriter userInfo = new FileWriter(file, true);
            userInfo.write("Username: "+userName.toLowerCase() + ", " +"StartingLevel: "+ skillLevel + ", " +"GoalLevel: "+ goalLevel +"\n");
            userInfo.close();
        }
        catch (Exception e){
            System.out.println("Error writing user data to file: "+ e);

        }
    }

    /**
     * @param username String username to locate user on file
     * @param newInfo String formatted information to be added to user
     * @param filePath String relative file path of file to be written to
     * @throws Exception catches exception
     */
    //modify user data
    public static void modifyUserInfo(String username, String newInfo, String filePath, boolean overWrite) throws Exception {
        List<String> lines;

        try {
            // Read all lines from the file
            lines = Files.readAllLines(Paths.get(filePath));

            boolean userFound = false;
            if(overWrite){
                for (int i = 0; i < lines.size(); i++) {
                    String[] parts = lines.get(i).split(": ", 2); // Split at first ': '
                    if (parts[1].contains(username)) { // fixed user repetition storage bug
                        lines.set(i, newInfo); // Overwrite line
                        userFound = true;
                        break;
                    }
                }
            } else {
                for (int i = 0; i < lines.size(); i++) {
                    String[] parts = lines.get(i).split(": ", 2); // Split at first ': '
                    if (parts[1].contains(username)) { // fixed user repetition storage bug
                        lines.set(i, lines.get(i)+", "+newInfo);
                        userFound = true;
                        break;
                    }
                }
            }


            if (!userFound) {
                System.out.println("User not found. Adding new entry.");
                lines.add(newInfo);
            }

            // Write the modified lines back to the file
            Files.write(Paths.get(filePath), lines, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("User information updated successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * @param filePath String relative path of file to be read
     * @param username String username used to locate user
     * @return String array of user information or null if user no-existent
     * @throws Exception catches exception
     */
    public static String[] getUserData(String filePath, String username) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("UserName: " + username + ",")) { // Check if line starts with given username
                    return extractUserInfo(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * @param line String line read from a filer
     * @return String array of read data from file
     */
    public static String[] extractUserInfo(String line) {
        String[] keyValuePairs = line.split(", ");
        String[] values = new String[keyValuePairs.length];
        for (int i = 0; i < keyValuePairs.length; i++) {
            values[i] = keyValuePairs[i].split(": ")[1]; // Extract values after colon
        }
        return values;
    }


    // this function reads user.txt and finds the user by matching username with the name
    // it then converts the users ine into a hashmap <string, string>
    // it then returns the users workout details if they are found
    // i use this for retrieving user details in adjustworkoutgoalsAdvanced and intermediate

    /**
     * Retrieves user data from a file and stores it in a HashMap.
     *
     * @param FILE_PATH The file path where user data is stored.
     * @param username The username of the user whose data is being retrieved.
     * @return A HashMap containing key-value pairs of user data, or null if the user is not found.
     */
    public static HashMap<String, String> getUserDatahashMap(String FILE_PATH, String username) {
        HashMap<String, String> userDataMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.toLowerCase().startsWith("username: " + username.toLowerCase() + ",")) {
                    // Convert the line into a HashMap
                    String[] keyValuePairs = line.split(", ");
                    for (String pair : keyValuePairs) {
                        String[] entry = pair.split(": ", 2); // Split only at the first ": "
                        if (entry.length == 2) {
                            userDataMap.put(entry[0].trim(), entry[1].trim()); // Store key-value pair
                        }
                    }
                    return userDataMap; // Return user data as HashMap
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }


        return null; // Return null if user is not found
    }
    // Get a specific (value) from the user's HashMap
    // instead of going through all the text.txt file it just looks for the value requested
    // returns "n/a" if value does not exist
    // uses getusermap to get all the details


    /**
     * Retrieves a specific field value for a user from a data file.
     *
     * @param FILE_PATH The file path where user data is stored.
     * @param username The username of the user whose data is being retrieved.
     * @param fieldKey The key for the specific field to retrieve.
     * @return The field value if found, "N/A" if missing, or "User not found" if the username does not exist.
     *  */

    public static String getUserDirect(String FILE_PATH, String username, String fieldKey) {
        HashMap<String, String> userData = getUserDatahashMap(FILE_PATH, username);
        if (userData != null) {
            return userData.getOrDefault(fieldKey, "N/A"); // Return the field value or "N/A" if missing
        }
        return "User not found"; // If username is not found
    }

    // Get only the user's Goal Level
    // uses getuserdirect to go to that specific line in user.txt and gets the value of GoalLevel

    /**
     * Retrieves the goal level of a specific user from a data file.
     *
     * @param FILE_PATH The file path where user data is stored.
     * @param username The username of the user whose goal level is being retrieved.
     * @return The goal level of the specified user as a string.
     */
    public static String getUserGoal(String FILE_PATH, String username) {
        return getUserDirect(FILE_PATH, username, "GoalLevel");
    }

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
    // this function tracksworkoutprogress by first reading the text file and looking for the duration they have already entered
    // it then asks the user how much of the workout they have completed and then calculates the percentage
    // the user can then continue to check there progess for the workout, or they can go back to main menu
    public static void trackWorkoutProgress(String username,  Scanner sc) throws Exception {
        String[] user = Data.getUserData("users.txt", username);
      // get the userposition and duration from text file
        String userPosition = user[3];
        String durationstr = user[5];
        int duration = 10;
        try {// convert the duration that we got from the text file to an int so we can use it for calculation
            duration = Integer.parseInt(durationstr.replaceAll("[^0-9]", ""));
        }catch (NumberFormatException e){
            System.out.println("Error: Duration data is missing.");
        }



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
          System.out.println(" you have completed " + final_answer + "% of your workout.");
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


    }

    public static String generateUserReport(String username) {
        HashMap<String, String> userData = getUserDatahashMap("users.txt", username);

        if (userData == null) {
            return "[!] USER NOT FOUND. CANNOT GENERATE REPORT";
        }

        String report = "";
        report += "-------------------------------------------------\n";
        report += "               USER TRAINING REPORT              \n";
        report += "-------------------------------------------------\n";
        report += "Username       :" + username + "\n";
        report += "Starting Level :" + userData.getOrDefault("StartingLevel", "N/A") + "\n";
        report += "Goal Level     :" + userData.getOrDefault("GoalLevel", "N/A") + "\n";
        report += "Workout Plan   :" + userData.getOrDefault("WorkoutPlan", "N/A") + "\n";
        report += "Frequency      :" + userData.getOrDefault("WorkoutFrequency", "N/A") + "\n";
        report += "Duration       :" + userData.getOrDefault("Duration", "N/A")+ "\n";

        // Retrieve Progress Data
        String progress = getUserDirect("users.txt", username, "Progress");
        if (progress.equals("N/A")) {
            report += "Progress       :Not Available\n";
        } else {
            report += "Progress       :" + progress + "%\n";
        }

        // Retrieve Training History
        report += "\nTRAINING HISTORY:\n";
        report += "Workout: Dribbling Basics, Date: 2025-02-14";

        return report;
    }

}
