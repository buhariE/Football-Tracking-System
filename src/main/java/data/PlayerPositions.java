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
    public String getPositionName(){return this.name();}

    /**
     * Get array of type Skill
     *
     * @return array of data.Skills in position
     */
    public Skills[] getSkillSets(){return this.skill;}

    /**
     * Returns the names of all skills associated with a given player position.
     *
     * @param position The name of the player position
     * @return An array of skill names assigned to the specified position
     * @throws IllegalArgumentException if the provided position name is invalid
     */
    public static String[] skillNames(String position) {
        String[] skills = new String[PlayerPositions.valueOf(position).getSkillSets().length];
        for (int i = 0; i < PlayerPositions.valueOf(position).getSkillSets().length; i++) {
            skills[i] = PlayerPositions.valueOf(position).getSkillSets()[i].name();
        }
        return skills;
    }

    /**
     * Returns the names of all available player positions defined in the enum.
     *
     * @return An array of position names
     */
    public static String[] positionNames() {
        String[] positions = new String[PlayerPositions.values().length];
        for (int i = 0; i < PlayerPositions.values().length; i++) {
            positions[i] = PlayerPositions.values()[i].name();
        }
        return positions;
    }
}
