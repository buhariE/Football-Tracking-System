package user;

/**
 * The Level enum represents user skill levels in the system.
 */
public enum Level {

    BEGINNER(0,500),
    INTERMEDIATE(1,1000),
    ADVANCED(2,1500);

    private final int ID; // Unique identifier for each level

    private final double milestone; // Required progress milestone to move to the next level

    private int hoursLogged = 0; // Tracks cumulative progress (can be updated during training)


    /**
     * Constructs a Level enum with a given ID and milestone.
     *
     * @param id        unique identifier for the level
     * @param milestone required milestone progress percentage
     */
    Level(int id, double milestone) {
        this.ID = id;
        this.milestone = milestone;
    }
    /**
     * Returns the unique identifier of the level.
     *
     * @return level ID
     */
    public int getID() {
        return this.ID;
    }

    /**
     * Returns the milestone value of the level.
     *
     * @return progress milestone
     */
    public double getMilestone() {
        return this.milestone;
    }

    /**
     * Returns the user's cumulative progress toward the milestone.
     *
     * @return current cumulative progress
     */
    public int getHoursLogged() {
        return this.hoursLogged;
    }

    /**
     * Sets the user's cumulative progress.
     *
     * @param hoursLogged the new cumulative progress value
     */
    public void setHoursLogged(int hoursLogged) {
        this.hoursLogged = hoursLogged;
    }

    /**
     * Resets the cumulative progress to 0.
     */
    public void resetHoursLogged() {
        this.hoursLogged = 0;
    }

    /**
     * Returns an array of all available level names as Strings.
     *
     * @return array of level names
     */
    public static String[] getNames(){
        String[] names = new String[Level.values().length];
        for(int i = 0; i < Level.values().length; i++){
            names[i] = Level.values()[i].name();
        }
        return names;
    }

    /**
     * Retrieves the corresponding `Level` object based on its specified ID.
     *
     * The mapping is as follows:
     * - 0: BEGINNER
     * - 1: INTERMEDIATE
     * - 2: ADVANCED
     *
     * @param id The ID of the level (0, 1, or 2).
     * @return The corresponding `Level` instance if the ID is valid; otherwise, returns `null`.
     */
    public static Level getLevelByID(int id) {
        // Use a switch expression to map the id to the corresponding Level object
        return switch (id) {
            case 0 -> BEGINNER;      // ID 0 maps to BEGINNER level
            case 1 -> INTERMEDIATE;  // ID 1 maps to INTERMEDIATE level
            case 2 -> ADVANCED;      // ID 2 maps to ADVANCED level
            default -> null;         // Return null for invalid IDs
        };
    }

    /**
     * Determines the next level based on the current level ID.
     *
     * If the next level ID exceeds or equals the highest level (ADVANCED),
     * the method will return `ADVANCED`. Otherwise, it retrieves the next level
     * using the `getLevelByID` method.
     *
     * @param currentLevelID The ID of the current level.
     * @return The next `Level` object. Returns `ADVANCED` if the current level is the highest.
     */
    public static Level nextLevel(int currentLevelID) {
        // Check if the next level ID exceeds or reaches the maximum level
        if (currentLevelID + 1 >= Level.values().length - 1) {
            return ADVANCED; // Return ADVANCED if the next level exceeds the maximum
        } else {
            // Retrieve the next level using the getLevelByID method
            return Level.getLevelByID(currentLevelID + 1);
        }
    }
}
