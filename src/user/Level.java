package user;

public enum Level {

    BEGINNER(0,55),
    INTERMEDIATE(1,75),
    ADVANCED(2,95);

    // this enum class user.Level will track user progress and level them up appropriately
    private final int ID; // unique id for each level
    private final int milestone; // progress value before player level can change
    private int cumulativeProgress = 0;

    Level(int id, int milestone) {
        this.ID = id;
        this.milestone = milestone;
    }
    // setters and getters
    public int getID() {return this.ID;}

    public int getMilestone() {return this.milestone;}

    public int getCumulativeProgress() {return this.cumulativeProgress;}

    public void setCumulativeProgress(int cumulativeProgress) {
        this.cumulativeProgress = cumulativeProgress;
    }
    public void resetCumulativeProgress() {
        this.cumulativeProgress = 0;
    }

    public static String[] getNames(){
        String[] names = new String[Level.values().length];
        for(int i = 0; i < Level.values().length; i++){
            names[i] = Level.values()[i].name();
        }
        return names;
    }

}
