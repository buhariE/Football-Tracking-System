package data;

/**
 * The Skills enum represents a collection of player skill types.
 * This enum is used to define skill areas relevant to player positions and training progress.
 */

public enum Skills {
    // Enum class for Skill type and corresponding exercises
    STAMINA(new String[]{"Interval Running", "Shuttle Runs", "Endurance Drills", "Sprints with Ball", "Agility Ladder"},"Strength"),
    SPEED(new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"},"Strength"),
    SHOOTING(new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"},"Strength"),

    AERIAL(new String[]{"Jump Training", "Heading Drills", "Aerial Challenges", "Chest Control", "Timed Jumps"},"Dexterity"),
    BALL_CONTROL(new String[]{"Cone Dribbling", "First Touch Drills", "Close Control Dribbling", "Juggling", "Wall Passing"},"Dexterity"),
    DRIBBLING(new String[]{"1v1 Dribbling", "Cone Weaving", "Speed Dribbling", "Dribble and Shoot", "Change of Direction"},"Finesse"),
    PASSING(new String[]{"Short Passing Drills", "Long Ball Practice", "One-Touch Passing", "Through Ball Training", "Wall Passing"},"Finesse"),

    AGILITY(new String[]{"Lateral Hops", "Speed Ladder", "Cone Drills", "Quick Turns", "Explosive Starts"},"Strength"),
    CROSSING(new String[]{"Crossing Under Pressure", "Timed Crosses", "Cut-back Crosses", "Long Ball Accuracy", "Driven Crosses"},"Tactics"),
    TACKLING(new String[]{"Standing Tackles", "Slide Tackles", "Interception Drills", "One-on-One Defense", "Shoulder Challenges"},"Tactics"),

    DIVING(new String[]{"Low Dive Saves", "High Dive Saves", "Angle Blocking", "One-Handed Saves", "Diving Reflex Drills"},"Strength"),
    DISTRIBUTION(new String[]{"Throwing Accuracy", "Goal Kicks", "Punt Practice", "Quick Passes", "Rolling Distribution"},"Tactics"),
    REFLEX(new String[]{"Reaction Ball Drills", "Rapid Shot Stops", "Reflex Training Lights", "Fast Hand-Eye Coordination", "Close-Range Saves"},"Dexterity");

    // Constructor that takes an Array of String(exercise)
    final String[] exercises;
    final double rating;
    final String effects;

    Skills(String[] workOutSets,String effects) {
        this.exercises = workOutSets;
        this.rating = 0.142857142;
        this.effects = effects;
    }



    /**
     * Gets skill name
     *
     * @return String Skill name
     */
    public String getSkillName(){
        return this.name();
    }

    /**
     * Gets exercises for the Skill
     *
     * @return Array of exercises
     */
    public String[] getExercises(){
        return this.exercises;
    }

    /**
     * @return rating of exercise used to calculate cumulative progress
     */
    public double getRating(){
        return this.rating;
    }

    /**
     * The effect indicates areas that are core for skill developments in players
     * Finesse : Attacking
     * Strength: Defending
     * Dexterity: Goalkeeping
     * @return String effects for each skill and exercises
     */
    public String getEffects(){
        return this.effects;
    }
}
