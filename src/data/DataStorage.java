package data;

import user.User;
import user.ValidateUser;
import java.io.*;
import java.nio.file.*;
import java.util.*;


/**
 * The data.DataStorage class handles user data storage and retrieval.
 */
public class DataStorage {

    /** The file path where user data is stored. */
    private String userFile;

    private static final HashMap<String, String> formatedUserData = new HashMap<>();
    public static HashMap<String, HashMap<String, String>> userInformation = new HashMap<>();

    /**
     * Constructs a data.DataStorage instance with a specified file path.
     *
     * @param userFile The path to the file where user data will be stored.
     */
    public DataStorage(String userFile) {
        this.userFile = userFile;
    }

    /**
     * Adds a new user to the storage file if the username does not already exist.
     *
     * @param user The workout.GenerateReport.user.User object containing user details.
     * @return true if the user was successfully added, false if the username already exists.
     * @throws Exception If an error occurs while validating or writing to the file.
     */
    public boolean addUser(User user) throws Exception {
        // Check if the username is already taken
        if (ValidateUser.checkDuplicateUsername(userFile, user.getUsername())) {
            return false; // Username already exists
        }

        // Store the user data in the file
        storeDataToFile(user);
        return true;
    }

    /**
     * Appends a new user entry to the storage file.
     *
     * @param user The workout.GenerateReport.user.User object containing user details to be saved.
     */
    private void storeDataToFile(User user){

        // Write in the specified file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(userFile, true))) {
            writer.write(user.toFileFormat() + "\n"); // Write user data in file format
        }
        catch (Exception e) {
            System.out.println("Error writing user data to file: " + e);
        }
    }

    /**
     * Modifies or updates a user's information in the specified file.
     * - If the user exists, updates their details without modifying the username.
     * - If the user is not found, a new entry is created with the provided info.
     *
     * @param username  The username to locate in the file.
     * @param newInfo   The new formatted user data (should NOT contain `UserName`)
     * @param userFile  The relative path to the file where user data is stored.
     * @param overWrite A boolean flag to determine whether to overwrite (`true`) or append (`false`) the user's data.
     * @throws Exception If an error occurs while reading or writing the file.
     */
    public static void modifyUserInfo(String username, String newInfo, String userFile, boolean overWrite) throws Exception {
        // Read all lines from the file into a list
        List<String> lines = Files.readAllLines(Paths.get(userFile));
        boolean userFound = false;

        // Iterate over file lines to locate the user entry
        for (int i = 0; i < lines.size(); i++) {

            if (lines.get(i).startsWith("UserName: " + username + ",")) {  // Locate the user entry in the file
//                String[] userDetails = lines.get(i).split(", "); // Split user data into separate fields

                // Ensure `newInfo` does not contain `UserName` to prevent redundancy
                if (newInfo.startsWith("UserName")) {
                    newInfo = newInfo.substring(newInfo.indexOf(",") + 2); // Remove redundant fields
                }

                // Update user data based on the overWrite flag
                if (overWrite) {
                    // Replace the entire entry, keeping username unchanged
                    lines.set(i, "UserName: " + username + ", " + newInfo);
                } else {
                    // Append new data to the existing entry
                    lines.set(i, lines.get(i) + ", " + newInfo);
                }

                userFound = true; // Mark user as found
                break; // Break after finding the user
            }
        }

        // If the user is not found, create a new entry with the given details
        if (!userFound) {
            lines.add("UserName: " + username + ", " + newInfo);
        }

        // Write the updated list of user data back to the file, replacing the existing content
        Files.write(Paths.get(userFile), lines, StandardOpenOption.TRUNCATE_EXISTING);
    }


    public static void updateUserInfo(String username,String newInfo,String userFile,String key) throws Exception {
        List<String> lines = Files.readAllLines(Paths.get(userFile));
        for(String line:lines){
            if(line.contains(username) && line.contains(key)){
                int tarI = line.indexOf(key);
                int tarI2 = line.indexOf(",",tarI)!=-1?line.indexOf(",",tarI):line.length();
                int i = lines.indexOf(line);
                StringBuilder sb = new StringBuilder(line);
                line = sb.replace(tarI,tarI2,newInfo).toString();
                lines.set(i, line);
            } else if(line.contains(username)){
                lines.set(lines.indexOf(line), line+", "+newInfo);
            }
        }
        Files.write(Paths.get(userFile), lines, StandardOpenOption.TRUNCATE_EXISTING);

    }


    /**
     * Retrieves user data from the storage file based on the provided username.
     *
     * @param username The username of the user whose data is being retrieved.
     * @return A workout.GenerateReport.user.User object containing the retrieved user details, or null if not found.
     * @throws Exception If an error occurs while reading the file.
     */
    public User getUserData(String username) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;

            // Read each line of the file until a match is found
            while ((line = br.readLine()) != null) {
                // Check if the line contains the target username
                if (line.startsWith("UserName: " + username + ",")) {
                    return extractUserInfo(line); // Convert the line into a User object
                }
            }
        }
        return null; // Return null if no matching user is found
    }


    /**
     * Parses a line from the storage file and extracts user information.
     *
     * @param line A single line of text from the file containing user details.
     * @return A workout.GenerateReport.user.User object populated with the extracted data.
     */
    private static User extractUserInfo(String line) {
        // Split the user data into key-value pairs based on ", " separator
        String[] details = line.split(", ");
        // added if-else condition to retrieve data if more data has been added to user
        if(details.length > 4) {
            User user = new User(
                    details[0].split(": ")[1],  // Username
                    details[1].split(": ")[1],  // Skill Level
                    details[2].split(": ")[1]   // Goal Skill
            );
            user.setPosition(details[3].split(": ")[1]);
            user.setWorkoutFrequency(details[4].split(": ")[1]);
            user.setDuration(details[5].split(": ")[1]);
            return user;
        } else {
            // Extract individual attributes and construct a new workout.GenerateReport.user.User object
            return new User(
                    details[0].split(": ")[1],  // Username
                    details[1].split(": ")[1],  // Skill user.Level
                    details[2].split(": ")[1]   // Goal Skill
            );

        }
    }
    /**
     * Retrieves all user data fields for a specific user from the given file and stores them in a key-value map.
     *
     * @param userFile the path to the file containing user data
     * @param username the username to search for (case-insensitive)
     * @return a HashMap where keys are field names and values are their corresponding data
     */
    public static HashMap<String, String> getUserDatahashMap(String userFile, String username) {
        HashMap<String, String> userDataMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("UserName: " + username.toLowerCase() + ",")) {
                    // Split the line into key-value pairs using comma
                    String[] keyValuePairs = line.split(", ");
                    for (String pair : keyValuePairs) {
                        String[] entry = pair.split(": ", 2); // Split only at the first ": "
                        if (entry.length == 2) {
                            userDataMap.put(entry[0].trim(), entry[1].trim());
                        }
                    }
                    return userDataMap; // Return as soon as match is found
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Return empty map if user not found
        return userDataMap;
    }

    /**
     * Retrieves a specific value from a user's data by key.
     *
     * @param userFile the path to the file containing user data
     * @param username the username whose data is being retrieved
     * @param userKey  the specific field to retrieve
     * @return the value associated with the provided key, or "N/A" if the key is missing
     */
    public static String getUserDirect(String userFile, String username, String userKey) {
        HashMap<String, String> userData = getUserDatahashMap(userFile, username);
        if (userData != null) {
            return userData.getOrDefault(userKey, "N/A");
        }
        return null;
    }

    public static boolean userDataExists(String userFile, String username, String userKey) {
        return getUserDatahashMap(userFile, username).containsKey(userKey);
    }

    /**
     * Formats and stores a user's workout training data in memory.
     *
     * @param username         the user's name
     * @param startLevel       the user's current skill level
     * @param goalLevel        the user's target skill level
     * @param workoutPlan      the selected player position
     * @param workoutFrequency the chosen frequency
     * @param duration         the duration of each workout in minutes
     * @return a formatted string ready to be written to file, representing the user's workout configuration
     */
    public static String formatTrainingData(String username, String startLevel, String goalLevel, String workoutPlan, String workoutFrequency, int duration) {
        String[] skills = PlayerPositions.skillNames(workoutPlan.replace(" ", "").toUpperCase());

        formatedUserData.put("StartingLevel", startLevel);
        formatedUserData.put("GoalLevel", goalLevel);
        formatedUserData.put("WorkoutPlan[ " + workoutPlan + " ]", "(" + " " + Arrays.toString(skills) + ", " + workoutFrequency + ", " + duration + ")");
        userInformation.put(username, formatedUserData);

        return "UserName: " + username +
                ", StartingLevel: " + startLevel +
                ", GoalLevel: " + goalLevel +
                ", WorkoutPlan: " + workoutPlan +
                ", WorkoutFrequency: " + workoutFrequency +
                ", Duration: " + duration + " minutes";
    }

    public static void sortUserData(String userFile){
        List<String> userDatafile = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;
            while ((line = br.readLine()) != null && !line.trim().isEmpty()) {
                userDatafile.add(line);
            }

            // Sort lines by extracted username
            userDatafile.sort(Comparator.comparing(DataStorage::sorter));

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(userFile))) {
                for (String user : userDatafile) {
                    bw.write(user);
                    bw.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static String sorter(String line) {
        int start = line.indexOf("UserName:") + 9;
        int end = line.indexOf(",", start);
        if (start >= 0 && end > start) {
            return line.substring(start, end).trim();
        }
        return "";
    }
}
