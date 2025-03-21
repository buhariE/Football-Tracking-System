import java.util.HashMap;

public class WorkOutPlan {
    private String position;

    private String skillLevel;
    private String goalLevel;
    private String duration;
    private String frequency;

    private PlayerPositions userPositionData;
    private Skills[] skillSet;

    // constructor for workout plan
    public WorkOutPlan(String position, String skillLevel, String goalLevel, String duration, String frequency) {
        this.position = position;
        this.skillLevel = skillLevel;
        this.goalLevel = goalLevel;
        this.duration = duration;
        this.frequency = frequency;
        this.userPositionData = getPosition();
        this.skillSet = getSkills();
    }


    /**
     * Loops through the Player positions Enum class to find position for player
     * @return PlayerPositions object with appropriate Skills
     */
    private PlayerPositions getPosition(){
        for(PlayerPositions p : PlayerPositions.values()){
            if(this.position.equals(p.getPositionName())){
                return p;
            }
        }
        return null;
    }

    /**
     * Uses the getSkills() method in PlayerPosition objects to return an Array of Skills
     * @return  Array of Skills
     */
    private Skills[] getSkills(){
        return this.userPositionData.getSkillSets();
    }

    /**
     *
     * @return
     */
    // get skill names from enum class
    public HashMap<String,String[]> getSkillAreas(){
        HashMap<String,String[]> expandedSkills = new HashMap<>();
        String[] skills = new String[skillSet.length];
        int i = 0;
        for(Skills s : skillSet){
            skills[i] = s.getSkillName();
            i++;
        }
        expandedSkills.put(position, skills);
        return expandedSkills;
    }

    /**
     * @return
     */
    public HashMap<String,String[]> getWorkoutPlan(){
        HashMap<String,String[]> expandedWorkouts = new HashMap<>();
        String[] skills;
        for(Skills s : skillSet){
            skills = s.getExercises();
            expandedWorkouts.put(s.getSkillName(), skills);
        }
        return expandedWorkouts;
    }




}
