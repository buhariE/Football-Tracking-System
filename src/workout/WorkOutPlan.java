package workout;

import data.*;
import java.util.HashMap;

/**
 * Abstract class representing a workout plan configuration.
 * Holds core data such as position, skill levels, frequency, and duration.
 */
public abstract class WorkOutPlan {

    private String position;
    private String skillLevel;
    private String goalLevel;
    private String duration;
    private String frequency;

    private PlayerPositions userPositionData;

    /**
     * Constructor for workout plan configuration.
     *
     * @param position    the player's position
     * @param skillLevel  the current skill level of the user
     * @param goalLevel   the target skill level of the user
     * @param duration    the workout duration string
     * @param frequency   the frequency of the workout
     */
    public WorkOutPlan(String position, String skillLevel, String goalLevel, String duration, String frequency) {

        this.position = position;
        this.skillLevel = skillLevel;
        this.goalLevel = goalLevel;
        this.duration = duration;
        this.frequency = frequency;
        this.userPositionData = resolvePosition(position);

        if (this.userPositionData == null) {
            throw new IllegalArgumentException("INVALID POSITION " + position);
        }
    }

    /**
     * Returns the core effect associated with the player’s position.
     *
     * @return the core skill effect as a String
     */
    public String getCoreEffect(){
        if(userPositionData.name().equals("ATTACKING")){
            return "Finesse";
        } else if (userPositionData.name().equals("DEFENDING")){
            return "Strength";
        } else {
            return "Dexterity";
        }
    }

    /**
     * Retrieves the player's position as a PlayerPositions enum object.
     *
     * @return PlayerPositions enum representing the position
     */
    public PlayerPositions getPosition(){
        return this.userPositionData;
    }

    /**
     * @return the user's current skill level
     */
    public String getSkillLevel(){return skillLevel;}


    /**
     * @return the user's goal skill level
     */
    public String getGoalLevel(){return goalLevel;}

    /**
     * Retrieves the array of skill enums associated with the user's position.
     *
     * @return array of Skills enums
     */
    public Skills[] getPlayerSkills(){
        return this.userPositionData.getSkillSets();
    }

    /**
     * Gets a hashmap of position to an array of skill names.
     *
     * @return hashmap of position to skill names
     */
    public HashMap<String, String[]> getSkillAreas() {

        HashMap<String, String[]> expandedSkills = new HashMap<>();
        Skills[] skills = getPlayerSkills();

        String[] skillNames = new String[skills.length];
        for (int i = 0; i < skills.length; i++) {
            skillNames[i] = skills[i].getSkillName();
        }

        expandedSkills.put(position, skillNames);
        return expandedSkills;
    }

    /**
     * Gets a hashmap of skill name to its array of exercises.
     *
     * @return hashmap of skill name to exercises
     */
    public HashMap<String, String[]> getWorkoutPlan() {

        HashMap<String, String[]> expandedWorkouts = new HashMap<>();

        for (Skills s : getPlayerSkills()) {
            expandedWorkouts.put(s.getSkillName(), s.getExercises());
        }
        return expandedWorkouts;
    }

    /**
     * Converts the frequency string into a Frequency enum object.
     *
     * @return Frequency enum
     */
    public Frequency getFrequency(){

        Frequency output = null; // Initialize frequency enum to null

        if(this.frequency.endsWith(")")){

            String[] split = this.frequency.split(" ");
            output = Frequency.valueOf(split[0].replace("(", ""));
            output.setDays(Integer.parseInt(split[1]));

        } else {
            output = Frequency.valueOf(this.frequency);
        }
        return output;
    }

    /**
     * Parses and returns the numeric portion of the duration string.
     *
     * @return integer duration in minutes
     */
    public int getDuration(){
        String[] split = this.duration.split(" ");
        return Integer.parseInt(split[0]);
    }

    /**
     * Utility to create a new Workout object based on a skill and duration.
     *
     * @param duration the duration for the workout
     * @param skill    the skill to associate the workout with
     * @return Workout object
     */
    public Workout generateWorkOutRep(int duration, Skills skill){
        return new Workout(duration,skill,getFrequency());
    }

    // Abstract methods to be implemented by subclasses
    public abstract void logWorkout(String userFile) throws Exception;

    public abstract void generateReport(String userFile);

    /**
     * Resolves a string-based position into a valid PlayerPositions enum.
     *
     * @param exactPosition the position string from user input
     * @return corresponding PlayerPositions enum, or null if not found
     */
    private PlayerPositions resolvePosition(String exactPosition) {
        String normalizedInput = exactPosition.replaceAll("\\s", " ").toLowerCase();

        for (PlayerPositions p : PlayerPositions.values()) {
            String normalizedEnum = p.getPositionName().replaceAll("\\s", " ").toLowerCase();
            if (normalizedInput.equals(normalizedEnum)) {
                return p;
            }
        }
        return null;
    }
}
