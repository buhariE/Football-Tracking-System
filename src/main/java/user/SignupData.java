package user;

/**
 * The SignupData class temporarily holds user signup information across multiple signup screens.
 * This class is designed to accumulate user input step-by-step and provide a unified interface for accessing
 * and clearing signup-related data before account creation.
 */
public class SignupData {

    /** The username entered by the user (stored in lowercase for normalization). */
    private static String username;

    /** The hashed version of the user's password. */
    private static String hashedPassword;

    /** The user's selected current training level. */
    private static Level currentLevel;

    /** The user's selected goal training level. */
    private static Level goalLevel;

    /**
     * Sets the username for the user in the signup flow.
     *
     * @param username The raw username input.
     */
    public static void setUsername(String username) {
        SignupData.username = username;
    }

    /**
     * Hashes and sets the password securely for the user.
     *
     * @param rawPassword The raw password input.
     * @throws Exception If hashing fails.
     */
    public static void setHashedPassword(String rawPassword) throws Exception {
        SignupData.hashedPassword = ValidateUser.hashPassword(rawPassword);
    }

    /**
     * Sets the user's current skill level.
     *
     * @param currentLevel The level selected as the user's current level.
     */
    public static void setCurrentLevel(Level currentLevel) {
        SignupData.currentLevel = currentLevel;
    }

    /**
     * Sets the user's goal skill level.
     *
     * @param goalLevel The level selected as the user's target level.
     */
    public static void setGoalLevel(Level goalLevel) {
        SignupData.goalLevel = goalLevel;
    }

    /**
     * Gets the stored username.
     *
     * @return The username as a String.
     */
    public static String getUsername() {
        return username;
    }

    /**
     * Gets the stored hashed password.
     *
     * @return The hashed password.
     */
    public static String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Gets the stored current training level.
     *
     * @return The user's current level.
     */
    public static Level getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Gets the stored goal training level.
     *
     * @return The user's goal level.
     */
    public static Level getGoalLevel() {
        return goalLevel;
    }

    /**
     * Clears all stored data from the signup session.
     * This should be called after signup is completed or canceled.
     */
    public static void clear() {
        username = null;
        hashedPassword = null;
        currentLevel = null;
        goalLevel = null;
    }
}
