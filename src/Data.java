import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class Data {
    private static HashMap<String, String> formatedUserData = new HashMap<>();
    public static HashMap<String, HashMap<String, String>> userInformation = new HashMap<>();

    private static HashMap<String, String[]> skillAreas = new HashMap<>();
    private static HashMap<String, String[]> workoutplan = new HashMap<>();
    private static String[] workoutFrequency  = {"Daily", "Weekly", "Bi-weekly"};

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


    // store user goal information
    public static String formatTrainingData(String username, String startLevel, String goalLevel, String workoutPLan, String workoutFrequency, int duration) {
        // might not need this later om
        formatedUserData.put("StartingLevel", startLevel);
        formatedUserData.put("GoalLevel", goalLevel);
        formatedUserData.put("WorkoutPlan[ "+workoutPLan+" ]","("+" "+Arrays.toString(skillAreas.get(workoutPLan))+", "+workoutFrequency+", "+duration+")");
        userInformation.put(username, formatedUserData);
        return "UserName: "+username+", StartingLevel: "+startLevel+", GoalLevel: "+goalLevel+", WorkoutPlan: "+workoutPLan+", WorkoutFrequency: "+workoutFrequency+", Duration: "+duration+" mins";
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
                            workoutplan.put(skill, new String[]{"Interval Running", "Shuttle Runs", "Endurance Drills", "Sprints with Ball", "Agility Ladder"});
                            break;
                        case "Speed":
                            workoutplan.put(skill, new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"});
                            break;
                        case "Shooting":
                            workoutplan.put(skill, new String[]{"Finishing Drills", "One-Touch Shooting", "Long-Range Shots", "Penalty Kicks", "Volleys"});
                            break;
                        case "Aerial":
                            workoutplan.put(skill, new String[]{"Jump Training", "Heading Drills", "Aerial Challenges", "Chest Control", "Timed Jumps"});
                            break;
                        case "Ball control":
                            workoutplan.put(skill, new String[]{"Cone Dribbling", "First Touch Drills", "Close Control Dribbling", "Juggling", "Wall Passing"});
                            break;
                        case "Dribbling":
                            workoutplan.put(skill, new String[]{"1v1 Dribbling", "Cone Weaving", "Speed Dribbling", "Dribble and Shoot", "Change of Direction"});
                            break;
                        case "Passing":
                            workoutplan.put(skill, new String[]{"Short Passing Drills", "Long Ball Practice", "One-Touch Passing", "Through Ball Training", "Wall Passing"});
                            break;
                        case "Agility":
                            workoutplan.put(skill, new String[]{"Lateral Hops", "Speed Ladder", "Cone Drills", "Quick Turns", "Explosive Starts"});
                            break;
                        case "Crossing":
                            workoutplan.put(skill, new String[]{"Crossing Under Pressure", "Timed Crosses", "Cut-back Crosses", "Long Ball Accuracy", "Driven Crosses"});
                            break;
                        case "Tackling":
                            workoutplan.put(skill, new String[]{"Standing Tackles", "Slide Tackles", "Interception Drills", "One-on-One Defense", "Shoulder Challenges"});
                            break;
                        case "Distribution":
                            workoutplan.put(skill, new String[]{"Throwing Accuracy", "Goal Kicks", "Punt Practice", "Quick Passes", "Rolling Distribution"});
                            break;
                        case "Diving":
                            workoutplan.put(skill, new String[]{"Low Dive Saves", "High Dive Saves", "Angle Blocking", "One-Handed Saves", "Diving Reflex Drills"});
                            break;
                        case "Reflex":
                            workoutplan.put(skill, new String[]{"Reaction Ball Drills", "Rapid Shot Stops", "Reflex Training Lights", "Fast Hand-Eye Coordination", "Close-Range Saves"});
                            break;
                        default:
                            break;
                    }
                }
            }
        }
        return workoutplan;
    };







    public static boolean addUser (String filename, String userName, String skillLevel,String goalSkill) throws Exception {
        // Check if the username already exists
        if (checkDuplicateUsername(filename, userName)){
            return false;
        }

        // Add username if it does not exist
        storeDataToFile(filename,userName, skillLevel,goalSkill);
        return true;
    }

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
//                System.out.println(userName);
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
     * @param FILE_PATH String relative file path of file to be written to
     * @throws Exception catches exception
     */
    //modify user data
    public static void modifyUserInfo(String username, String newInfo, String FILE_PATH) throws Exception {
        List<String> lines;

        try {
            // Read all lines from the file
            lines = Files.readAllLines(Paths.get(FILE_PATH));

            boolean userFound = false;
            for (int i = 0; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(": ", 2); // Split at first ': '
                if (parts[1].contains(username)) { // fixed user repetition storage bug
                    lines.set(i, newInfo); // Overwrite line
                    userFound = true;
                    break;
                }
            }

            if (!userFound) {
                System.out.println("User not found. Adding new entry.");
                lines.add(newInfo);
            }

            // Write the modified lines back to the file
            Files.write(Paths.get(FILE_PATH), lines, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("User information updated successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * @param FILE_PATH String relative path of file to be read
     * @param username String username used to locate user
     * @return String array of user information or null if user no-existent
     * @throws Exception catches exception
     */
    public static String[] getuserData(String FILE_PATH,String username) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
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

}
