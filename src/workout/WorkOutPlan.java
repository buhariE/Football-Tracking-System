package workout;

import data.*;

import java.util.HashMap;

public abstract class WorkOutPlan {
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
        this.userPositionData = tester(position);
        if (this.userPositionData == null) {
            throw new IllegalArgumentException("invalid position" + position);
        }
        this.skillSet = getPlayerSkills();
    }

    /**
     * @return String core-effect
     */
    // allocate a core effect as per player's position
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
     * Loops through the Player positions Enum class to find position for player
     * @return data.PlayerPositions object with appropriate data.Skills
     */
    public PlayerPositions getPosition(){
        // loop through data.PlayerPositions enums for position enum equals to position string passed
       // for(data.PlayerPositions p : data.PlayerPositions.values()){
        //    if(this.position.equals(p.getPositionName())){
        //        return p;
         //   }
      //  }
      //  return null;
        return this.userPositionData;
    }

    /**
     * getter for skill level
     * @return String skill level
     */
    public String getSkillLevel(){return skillLevel;}


    /**
     * getter for goal level
     * @return String goal level
     */
    public String getGoalLevel(){return goalLevel;}

    /**
     * Uses the getSkills() method in PlayerPosition objects to return an Array of data.Skills
     * @return  Array of data.Skills
     */
    public Skills[] getPlayerSkills(){
        return this.userPositionData.getSkillSets();
    }

    /**
     * gets the skills and position as a hashmap
     * @return skillAreas as a hashmap of position and skills array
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
     * @return hashmap of skills and corresponding array of exercises
     */
    public HashMap<String,String[]> getWorkoutPlan(){
        HashMap<String,String[]> expandedWorkouts = new HashMap<>();
        String[] exers;
        for(Skills s : skillSet){
            exers = s.getExercises();
            expandedWorkouts.put(s.getSkillName(), exers);
        }
        return expandedWorkouts;
    }

    /**
     * converts frequency string to an enum type data.Frequency
     * @return data.Frequency enum type
     */
    // will convert string frequency value to enum type frequency
    public Frequency getFrequency(){
        // initialize frequency enum to null
        Frequency output = null;
        // if string frequency ends with a ')', then the frequency is not than daily e.g WEEKLY( 5 days )
        if(this.frequency.endsWith(")")){
            // split string by spaces
            String[] split = this.frequency.split(" ");
            // get first element, this will be the name if Enum data.Frequency
            output = Frequency.valueOf(split[0].replace("(", ""));
            output.setDays(Integer.parseInt(split[1]));
        } else {
            output = Frequency.valueOf(this.frequency);
        }
        return output;
    }

    /**
     * converts String duration to int
     * @return int duration
     */
    // get an int duration from string passed, e.g. 25 minutes return 25 as int
    public int getDuration(){
        String[] split = this.duration.split(" ");
        return Integer.parseInt(split[0]);
    }

    /**
     * @param duration duration of exercises
     * @param skill particular skill for workout
     * @return workout.Workout object
     */
    public Workout generateWorkOutRep(int duration, Skills skill){
        return new Workout(duration,skill,getFrequency());
    }

    // abstract methods
    public abstract void logWorkout() throws Exception;

    public abstract void generateReport();

    // tester to debug my code - geffery
    // used to remove all spaces from positions so it fits the criteria of the ENUM
    private PlayerPositions tester(String exactposition){
        String newposition = exactposition.replaceAll("\\s", " ").toLowerCase();

        for(PlayerPositions p : PlayerPositions.values()){
            String newenumname = p.getPositionName().replaceAll("\\s", " ").toLowerCase();

            if(newposition.equals(newenumname)){
                return p;
            }
        }
        return null;
    }



}
