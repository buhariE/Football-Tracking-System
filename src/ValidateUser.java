import java.io.*;

public class ValidateUser {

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
     * @param filename The name of the file containing user data.
     * @param inputUsername The username to check for duplicates.
     * @return true if the username already exists, false otherwise.
     * @throws Exception If any exception occurs.
     */
    public static boolean checkDuplicateUsername(String filename, String inputUsername) throws Exception {

        // Read the file specified
        BufferedReader br = new BufferedReader(new FileReader(filename));

        String line = br.readLine(); // Read the first line

        // Iterate through each line in the file until the end
        while (line != null) {
            // Split the line by commas to separate different user attributes
            String[] separation = line.split(",");

            // Ensure the line contains at least two elements
            if (separation.length >= 2) {
                // Extract the stored username from the first element of the split array
                String userName = separation[0].split(" ")[1];

                // Compare extracted username with the given inputUsername
                if (userName.equals(inputUsername.toLowerCase())) {
                    br.close(); // Close the reader before returning
                    return true; // Username already exists
                }
            }
            line = br.readLine(); // Read the next line
        }

        br.close(); // Close the BufferedReader after reading all lines
        return false; // Username does not exist in the file
    }


    /**
     * Verifies whether the given password matches the stored password for a specific user.
     *
     * @param filename The name of the file containing user credentials.
     * @param username The username whose password needs to be verified.
     * @param inputPassword The password provided by the user for authentication.
     * @return true if the provided password matches the stored password, false otherwise.
     */
    public static boolean checkPassword(String filename, String username, String inputPassword) {

        // Retrieve the stored password for the given username from the file
        String storedPassword = Data.getUserDirect(filename, username, "Password");

        // Check if the password is not found (null)
        if (storedPassword == null) {
            return false; // Password not found
        }

        // Compare stored and input passwords after trimming any leading/trailing spaces
        return storedPassword.trim().equals(inputPassword.trim());
    }
}
