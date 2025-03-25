package user;

/**
 * The User class represents a user in the system.
 * This class supports comparison based on username.
 */

public  class User implements Comparable<User> {

    /**
     * The username of the user (stored in lowercase for normalization). */
    private final String username;

    /**
     * The password associated with the user account. */
    private final String password;

    /**
     * The user's current skill level in training. */
    private String skillLevel;

    /**
     * The user's goal skill level they aim to achieve. */
    private String goalSkill;

    /**
     * The user's assigned position in training (e.g., Attacker, Defender). */
    private String position;

    /**
     * The frequency of the user's workout sessions. */
    private String workoutFrequency;

    /**
     * The duration of each workout session. */
    private String duration;

    /**
     * Constructs a User object with the provided details.
     *
     * @param username The user's chosen username.
     * @param password The user's password.
     * @param skillLevel The user's current skill level.
     * @param goalSkill The skill level the user aims to reach.
     */
    public User(String username, String password, String skillLevel, String goalSkill) {
        this.username = username.toLowerCase(); // Normalize username to lowercase
        this.password = password;
        this.skillLevel = skillLevel;
        this.goalSkill = goalSkill;
    }

    /**
     * Gets the username of the user.
     *
     * @return The username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the password of the user.
     *
     * @return The password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Gets the user's current skill level.
     *
     * @return The skill level as a string.
     */
    public String getSkillLevel() {
        return skillLevel;
    }

    /**
     * Gets the user's goal skill level.
     *
     * @return The goal skill level as a string.
     */
    public String getGoalSkill() {
        return goalSkill;
    }

    /**
     * Gets the user's assigned training position.
     *
     * @return The position in training.
     */
    public String getPosition() {
        return this.position;
    }


    /**
     * Sets the user's selected position.
     *
     * @param position the new position to assign
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * Gets the frequency of the user's workout sessions.
     *
     * @return The workout frequency.
     */
    public String getWorkoutFrequency() {
        return this.workoutFrequency;
    }

    /**
     * Sets the user's selected frequency
     *
     * @param workoutFrequency the new frequency to assign
     */
    public void setWorkoutFrequency(String workoutFrequency) {
        this.workoutFrequency = workoutFrequency;
    }

    /**
     * Gets the duration of each workout session.
     *
     * @return The workout duration in minutes.
     */
    public String getWorkoutDuration() {
        return this.duration;
    }

    /**
     * Sets the user's selected duration
     *
     * @param duration the new duration to assign
     */
    public void setDuration(String duration) {
        this.duration = duration;
    }

    /**
     * Formats the user object into a string representation suitable for file storage.
     *
     * @return A formatted string containing user details.
     */
    public String toFileFormat() {
        return "UserName: " + username + ", Password: " + password +
                ", StartingLevel: " + skillLevel + ", GoalLevel: " + goalSkill;
    }

    /**
     * Compares this workout.GenerateReport.user.User object with another object to determine equality.
     *
     * @param obj The object to be compared with this workout.GenerateReport.user.User.
     * @return true if the provided object is a workout.GenerateReport.user.User with the same username, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        // Check if the object references are the same
        if (this == obj) {
            return true;
        }

        // Check if obj is not an instance of workout.GenerateReport.user.User
        if (!(obj instanceof User)) {
            return false;
        }

        // Cast obj to a workout.GenerateReport.user.User object called otherUser
        User otherUser = (User) obj;

        // Compare usernames (case-insensitive)
        return this.username.equalsIgnoreCase(otherUser.username);
    }

    /**
     * Compares this workout.GenerateReport.user.User object with another workout.GenerateReport.user.User based on their usernames.
     *
     * @param obj The workout.GenerateReport.user.User object to be compared with this workout.GenerateReport.user.User.
     * @return A negative integer if this workout.GenerateReport.user.User's username comes before the other workout.GenerateReport.user.User's username,
     *         a positive integer if it comes after, and zero if they are equal.
     */
    @Override
    public int compareTo(User obj) {

        // Compare based on username length
        if (this.username.length() < obj.username.length()) {
            return -1; // This username is shorter, so it comes first
        }

        else if (this.username.length() > obj.username.length()) {
            return 1; // This username is longer, so it comes after
        }

        else {
            // If lengths are equal, compare character by character
            for (int i = 0; i < this.username.length(); i++) {
                if (this.username.charAt(i) < obj.username.charAt(i)) {
                    return -1; // This username comes first alphabetically
                }
                if (this.username.charAt(i) > obj.username.charAt(i)) {
                    return 1; // Other username comes first alphabetically
                }
            }
            return 0; // Usernames are identical
        }
    }
}
