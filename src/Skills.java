public enum Skills {
    // Enum class for Skill type and corresponding exercises
    STAMINA(new String[]{"Interval Running", "Shuttle Runs", "Endurance Drills", "Sprints with Ball", "Agility Ladder"}),
    SPEED(new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"}),
    SHOOTING(new String[]{"Sprint Drills", "Resistance Running", "Plyometric Jumps", "Speed Ladder", "Acceleration Drills"}),
    AERIAL(new String[]{"Jump Training", "Heading Drills", "Aerial Challenges", "Chest Control", "Timed Jumps"}),
    BALL_CONTROL(new String[]{"Cone Dribbling", "First Touch Drills", "Close Control Dribbling", "Juggling", "Wall Passing"}),
    DRIBBLING(new String[]{"1v1 Dribbling", "Cone Weaving", "Speed Dribbling", "Dribble and Shoot", "Change of Direction"}),
    PASSING(new String[]{"Short Passing Drills", "Long Ball Practice", "One-Touch Passing", "Through Ball Training", "Wall Passing"}),
    AGILITY(new String[]{"Lateral Hops", "Speed Ladder", "Cone Drills", "Quick Turns", "Explosive Starts"}),
    CROSSING(new String[]{"Crossing Under Pressure", "Timed Crosses", "Cut-back Crosses", "Long Ball Accuracy", "Driven Crosses"}),
    TACKLING(new String[]{"Standing Tackles", "Slide Tackles", "Interception Drills", "One-on-One Defense", "Shoulder Challenges"}),
    DIVING(new String[]{"Low Dive Saves", "High Dive Saves", "Angle Blocking", "One-Handed Saves", "Diving Reflex Drills"}),
    DISTRIBUTION(new String[]{"Throwing Accuracy", "Goal Kicks", "Punt Practice", "Quick Passes", "Rolling Distribution"}),
    REFLEX(new String[]{"Reaction Ball Drills", "Rapid Shot Stops", "Reflex Training Lights", "Fast Hand-Eye Coordination", "Close-Range Saves"});

    // constructor takes an Array of String(exercise)
    final String[] exercises;
    Skills(String[] workOutSets){
        this.exercises = workOutSets;
    }

    /**
     * Gets skill name
     *
     * @return String Skill name
     */
    public String getSkillName(){return this.name();}

    /**
     * Gets exercises for the Skill
     *
     * @return Array of exercises
     */
    public String[] getExercises(){return this.exercises;}
}
