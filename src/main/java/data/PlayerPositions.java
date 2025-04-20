package data;

/**
 * The PlayerPositions enum represents different player positions in the training system.
 */
public enum PlayerPositions {
    //Enum class for Player position
    ATTACKING(new Skills[]{Skills.STAMINA,Skills.SPEED,Skills.SHOOTING,Skills.AERIAL,Skills.BALL_CONTROL,Skills.DRIBBLING,Skills.PASSING}),
    DEFENDING(new Skills[]{Skills.AGILITY,Skills.SPEED,Skills.CROSSING,Skills.AERIAL,Skills.BALL_CONTROL,Skills.TACKLING,Skills.PASSING}),
    GOALKEEPING(new Skills[]{Skills.AGILITY,Skills.DISTRIBUTION,Skills.CROSSING,Skills.DIVING,Skills.BALL_CONTROL,Skills.REFLEX,Skills.PASSING});

    private final Skills[] skill;

    // Constructor that takes an Array of Skills
    PlayerPositions(Skills[] skillsPassed){
        this.skill = skillsPassed;
    }

    /**
     * Get position name
     *
     * @return String name of class
     */
    public String getPositionName(){
        return this.name();
    }

    /**
     * Get array of type Skill
     *
     * @return array of data.Skills in position
     */
    public Skills[] getSkillSets(){
        return this.skill;
    }

    /**
     * Returns the names of all skills associated with a given player position.
     *
     * @param position The name of the player position
     * @return An array of skill names assigned to the specified position
     * @throws IllegalArgumentException if the provided position name is invalid
     */
    public static String[] skillNames(String position) {
        // Create an array to hold the skill names for the given position
        String[] skills = new String[PlayerPositions.valueOf(position).getSkillSets().length];

        // Loop through each skill in the skill set of the given position
        for (int i = 0; i < PlayerPositions.valueOf(position).getSkillSets().length; i++) {
            // Get the enum name of the skill and store it in the array
            skills[i] = PlayerPositions.valueOf(position).getSkillSets()[i].name();
        }

        // Return the array of skill names
        return skills;
    }


    /**
     * Returns the names of all available player positions defined in the enum.
     *
     * @return An array of position names
     */
    public static String[] positionNames() {
        // Create an array to hold the names of all PlayerPositions enum values
        String[] positions = new String[PlayerPositions.values().length];

        // Loop through each enum value and store its name in the array
        for (int i = 0; i < PlayerPositions.values().length; i++) {
            positions[i] = PlayerPositions.values()[i].name(); // Get enum name as a String
        }

        // Return the array of position names
        return positions;
    }

}
