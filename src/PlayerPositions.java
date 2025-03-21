public enum PlayerPositions {
    //Enum class for Player position
    ATTACKING(new Skills[]{Skills.STAMINA,Skills.SPEED,Skills.SHOOTING,Skills.AERIAL,Skills.BALL_CONTROL,Skills.DRIBBLING,Skills.PASSING}),
    DEFENDING(new Skills[]{Skills.AGILITY,Skills.SPEED,Skills.CROSSING,Skills.AERIAL,Skills.BALL_CONTROL,Skills.TACKLING,Skills.PASSING}),
    GOALKEEPING(new Skills[]{Skills.AGILITY,Skills.DISTRIBUTION,Skills.CROSSING,Skills.DIVING,Skills.BALL_CONTROL,Skills.REFLEX,Skills.PASSING});

    private final Skills[] skill;
    // constructor takes an Array of Skills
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
     * @return array of Skills in position
     */
    public Skills[] getSkillSets(){return this.skill;}
}
