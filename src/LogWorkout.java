public class LogWorkout extends WorkOutPlan {
    // Notes for Geffery, delete when done
    // this class extends WorkoutPlan so it can call any public method from WorkOutPlan here(getters and setters)
    // Also see, class WorkOut, there are some useful function there too, you will need to create an object to use them.
    public LogWorkout(String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
    }
    // Below is an example of how user workout logs should look like
    // UserName: nhat, Password: RoomTwo.1, StartingLevel: Advanced, GoalLevel: N/A,
    // WorkoutPlan: Defending, WorkoutFrequency: WEEKLY( 5 days ), Duration: 15 minutes, SPEED[0.2.3]: 12.25%, STAMINA[0.1.4]: 10.65%
    // SPEED[0.2.3]: 12.25% means (NameOfSkill[exerciseIndex.exerciseIndex.exerciseIndex]: completion% "chat me up if you don't understand this part"

    //TODO: implement this method @geffery
    @Override
    public void logWorkout() {

    }
    // leave this blank for now.
    @Override
    public void generateReport() {

    }
}
