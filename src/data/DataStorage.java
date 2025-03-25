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
    private String filePath;

    private static final HashMap<String, String> formatedUserData = new HashMap<>();
    public static HashMap<String, HashMap<String, String>> userInformation = new HashMap<>();

    /**
     * Constructs a data.DataStorage instance with a specified file path.
     *
     * @param filePath The path to the file where user data will be stored.
     */
    public DataStorage(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Adds a new user to the storage file if the username does not already exist and the password meets validation criteria.
     *
     * @param user The workout.GenerateReport.user.User object containing user details.
     * @return true if the user was successfully added, false if the username already exists or the password is invalid.
     * @throws Exception If an error occurs while validating or writing to the file.
     */
    public boolean addUser(User user) throws Exception {
        // Check if the username is already taken
        if (ValidateUser.checkDuplicateUsername(filePath, user.getUsername())) {
            return false; // Username already exists
        }

        // Validate password before storing the user
        if (ValidateUser.validatePassword(user.getPassword()) != 0) {
            return false; // Password validation failed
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
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(user.toFileFormat() + "\n"); // Write user data in file format
        }
        catch (Exception e) {
            System.out.println("Error writing user data to file: " + e);
        }
    }

    /**
     * Modifies or updates a user's information in the specified file while preserving the password.
     * - If the user exists, updates their details without modifying the username or password.
     * - If the user is not found, a new entry is created with the provided password and info.
     *
     * @param username  The username to locate in the file.
     * @param password  The password of the user (used when adding a new user if not found).
     * @param newInfo   The new formatted user data (should NOT contain `UserName` or `Password`).
     * @param filePath  The relative path to the file where user data is stored.
     * @param overWrite A boolean flag to determine whether to overwrite (`true`) or append (`false`) the user's data.
     * @throws Exception If an error occurs while reading or writing the file.
     */
    public static void modifyUserInfo(String username, String password, String newInfo, String filePath, boolean overWrite) throws Exception {
        // Read all lines from the file into a list
        List<String> lines = Files.readAllLines(Paths.get(filePath));
        boolean userFound = false;

        // Iterate over file lines to locate the user entry
        for (int i = 0; i < lines.size(); i++) {

            if (lines.get(i).startsWith("UserName: " + username + ",")) {  // Locate the user entry in the file
                String[] userDetails = lines.get(i).split(", "); // Split user data into separate fields

                // Extract and preserve the existing password to ensure it is not overwritten
                String storedPassword = userDetails[1].split(": ")[1]; // Extract password from user data

                // Ensure `newInfo` does not contain `UserName` or `Password` to prevent redundancy
                if (newInfo.startsWith("UserName") || newInfo.startsWith("Password")) {
                    newInfo = newInfo.substring(newInfo.indexOf(",") + 2); // Remove redundant fields
                }

                // Update user data based on the overWrite flag
                if (overWrite) {
                    // Replace the entire entry, keeping username and password unchanged
                    lines.set(i, "UserName: " + username + ", Password: " + storedPassword + ", " + newInfo);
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
            lines.add("UserName: " + username + ", Password: " + password + ", " + newInfo);
        }

        // Write the updated list of user data back to the file, replacing the existing content
        Files.write(Paths.get(filePath), lines, StandardOpenOption.TRUNCATE_EXISTING);
    }

    // overload modifyUserInfo method
    // used by logger
    public static void modifyUserInfo(String username) {
        //  find user
        // add data to end of string
    }


    /**
     * Retrieves user data from the storage file based on the provided username.
     *
     * @param username The username of the user whose data is being retrieved.
     * @return A workout.GenerateReport.user.User object containing the retrieved user details, or null if not found.
     * @throws Exception If an error occurs while reading the file.
     */
    public User getUserData(String username) throws Exception {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            // Read each line of the file until a match is found
            while ((line = br.readLine()) != null) {
                // Check if the line contains the target username
                if (line.startsWith("UserName: " + username + ",")) {
                    return extractUserInfo(line); // Convert the line into a workout.GenerateReport.user.User object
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
                    details[1].split(": ")[1],  // Password
                    details[2].split(": ")[1],  // Skill user.Level
                    details[3].split(": ")[1]   // Goal Skill
            );
            user.setPosition(details[4].split(": ")[1]);
            user.setWorkoutFrequency(details[5].split(": ")[1]);
            user.setDuration(details[6].split(": ")[1]);
            return user;
        } else {
            // Extract individual attributes and construct a new workout.GenerateReport.user.User object
            return new User(
                    details[0].split(": ")[1],  // Username
                    details[1].split(": ")[1],  // Password
                    details[2].split(": ")[1],  // Skill user.Level
                    details[3].split(": ")[1]   // Goal Skill
            );

        }
    }
    /**
     * Retrieves all user data fields for a specific user from the given file and stores them in a key-value map.
     *
     * @param filePath the path to the file containing user data
     * @param username the username to search for (case-insensitive)
     * @return a HashMap where keys are field names and values are their corresponding data
     */
    public static HashMap<String, String> getUserDatahashMap(String filePath, String username) {
        HashMap<String, String> userDataMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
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
     * @param filePath the path to the file containing user data
     * @param username the username whose data is being retrieved
     * @param userKey  the specific field to retrieve
     * @return the value associated with the provided key, or "N/A" if the key is missing
     */
    public static String getUserDirect(String filePath, String username, String userKey) {
        HashMap<String, String> userData = getUserDatahashMap(filePath, username);
        if (userData != null) {
            return userData.getOrDefault(userKey, "N/A");
        }
        return null;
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


}
