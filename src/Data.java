import java.io.*;
import java.util.*;


public class Data {

    private static final HashMap<String, String> formatedUserData = new HashMap<>();
    public static HashMap<String, HashMap<String, String>> userInformation = new HashMap<>();

    private static final HashMap<String, String[]> skillAreas = new HashMap<>();
    private static final HashMap<String, String[]> workoutPlan = new HashMap<>();
    private static final String[] workoutFrequency  = {"DAILY", "WEEKLY", "BI-WEEKLY", "MONTHLY"};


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
     * Retrieves user data from a file and stores it in a HashMap.
     *
     * @param filePath The file path where user data is stored.
     * @param username The username of the user whose data is being retrieved.
     * @return A HashMap containing key-value pairs of user data, or null if the user is not found.
     */
    public static HashMap<String, String> getUserDatahashMap(String filePath, String username) {
        HashMap<String, String> userDataMap = new HashMap<>();

        try{
            BufferedReader br = new BufferedReader(new FileReader(filePath));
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
                    // Return user data as HashMap
                    return userDataMap;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Return an empty hashmap if no user found
        return userDataMap;
    }


    /**
     * Retrieves a specific field value for a user from a data file.
     *
     * @param filePath The file path where user data is stored.
     * @param username The username of the user whose data is being retrieved.
     * @param userKey The key for the specific field to retrieve.
     * @return The field value if found, "N/A" if missing, or "User not found" if the username does not exist.
     *  */
    public static String getUserDirect(String filePath, String username, String userKey) {
        HashMap<String, String> userData = getUserDatahashMap(filePath, username);

        if (userData != null) {
            System.out.println(userData.get(userKey));
            return userData.getOrDefault(userKey, "N/A"); // Return the field value or "N/A" if missing
        }
        return null; // If username is not found
    }

}
