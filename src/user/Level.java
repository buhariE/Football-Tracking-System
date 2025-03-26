package user;

/**
 * The Level enum represents user skill levels in the system.
 */
public enum Level {

    BEGINNER(0,55),
    INTERMEDIATE(1,75),
    ADVANCED(2,95);

    private final int ID; // Unique identifier for each level

    private final int milestone; // Required progress milestone to move to the next level

    private int cumulativeProgress = 0; // Tracks cumulative progress (can be updated during training)


    /**
     * Constructs a Level enum with a given ID and milestone.
     *
     * @param id        unique identifier for the level
     * @param milestone required milestone progress percentage
     */
    Level(int id, int milestone) {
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
    public int getMilestone() {
        return this.milestone;
    }

    /**
     * Returns the user's cumulative progress toward the milestone.
     *
     * @return current cumulative progress
     */
    public int getCumulativeProgress() {
        return this.cumulativeProgress;
    }

    /**
     * Sets the user's cumulative progress.
     *
     * @param cumulativeProgress the new cumulative progress value
     */
    public void setCumulativeProgress(int cumulativeProgress) {
        this.cumulativeProgress = cumulativeProgress;
    }

    /**
     * Resets the cumulative progress to 0.
     */
    public void resetCumulativeProgress() {
        this.cumulativeProgress = 0;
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

}
