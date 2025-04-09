package user;

import java.io.*;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * The ValidateUser class provides validation utilities for user credentials.
 */
public  class ValidateUser {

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
     * Validates the given password based on specific rules.
     *
     * @param password The password entered by the user
     * @return An integer indicating the validation result:
     *         1 - Password is empty.
     *         2 - Password is too short (must be at least 8 characters long).
     *         3 - Password doesn't contain at least one Uppercase characters.
     *         4 - Password doesn't contain at least one Lowercase characters.
     *         5 - Password doesn't contain at least one number.
     *         6 - Password doesn't contain at least one special characters.
     *         0 - Password is valid.
     */
    public static int validatePassword(String password){
        if (password.isEmpty()){
            return 1; // Empty password
        }
        if (password.length() < 8 || password.length() > 20){
            return 2; // Short password
        }
        if (!(password.matches(".*[A-Z].*"))){
            return 3; // Password with no Uppercase letter
        }
        if (!(password.matches(".*[a-z].*"))){
            return 4; // Password with no lowercase letter
        }
        if (!(password.matches(".*[0-9].*"))){
            return 5; // Password without a number
        }
        if(!(password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))){
            return 6; // Password without a special characters
        }
        return 0; // Valid password
    }


    /**
     * Reads the specified file and checks if a given username already exists.
     *
     * @param userFile The name of the file containing user data.
     * @param inputUsername The username to check for duplicates.
     * @return true if the username already exists, false otherwise.
     * @throws Exception If any exception occurs.
     */
    public static boolean checkDuplicateUsername(String userFile, String inputUsername) throws Exception {

        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {

            String line; // Stores each line

            // Iterate through each line in the file until the end
            while ((line = br.readLine()) != null) {

                // Split the line by commas to separate different user attributes
                String[] separation = line.split(",");
                // Extract the stored username from the first element of the split array
                String userName = separation[0].split(" ")[1];

                // Use the overridden equals() method for comparison
                if (inputUsername.equalsIgnoreCase(userName)) {
                    return true; // Username already exists
                }
            }
        }
        return false; // Username does not exist in the file
    }


    /**
     * Hashes the given password using SHA-256 and encodes it in Base64.
     *
     * @param password The plain text password to hash.
     * @return A Base64-encoded SHA-256 hash of the password.
     * @throws Exception If SHA-256 algorithm is not available.
     */
    public static String hashPassword(String password) throws Exception {
        // Create SHA-256 digest object
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // Hash the password string as bytes
        byte[] hashedBytes = md.digest(password.getBytes());

        // Encode the hash in Base64 so it can be stored as text
        return Base64.getEncoder().encodeToString(hashedBytes);
    }

    /**
     * Stores a user's credentials (username and hashed password) into a file.
     *
     * @param username       The username to store.
     * @param password       The raw password to be hashed and stored.
     * @param userFile       The path to the credentials file.
     */
    public static void storeCredentials(String username, String password, String userFile){

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(userFile, true))) {
            // Hash before storing to ensure secure storage
            writer.write(username + ": "+ hashPassword(password) + "\n");
        }
        catch (Exception e) {
            System.out.println("ERROR WRITING USER CREDENTIALS TO THE FILE: " + e);
        }
    }

    /**
     * Validates user credentials by comparing input against stored data.
     *
     * @param username The username to validate.
     * @param password The password provided by the user (in plain text).
     * @param userFile The path to the file where credentials are stored.
     * @return true if the username and password match the stored credentials; false otherwise.
     */
    public static boolean validateCredentials(String username, String password, String userFile) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(userFile));
            String line;

            // Hash the input password for secure comparison
            String enteredHashedPassword = hashPassword(password);

            while ((line = br.readLine()) != null) {
                // Split each line into username and hashed password
                String[] parts = line.split(": ");
                if (parts.length == 2) {
                    String storedUsername = parts[0].trim();
                    String storedHashedPassword = parts[1].trim();

                    // Check if both username and hashed password match
                    if (storedUsername.equalsIgnoreCase(username) && storedHashedPassword.equals(enteredHashedPassword)) {
                        return true; // Match found
                    }
                }
            }
            br.close();
        } catch (Exception e) {
            System.out.println("ERROR READING THE FILE: " + e.getMessage());
        }

        return false; // No match
    }
}