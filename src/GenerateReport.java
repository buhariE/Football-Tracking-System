import java.io.BufferedReader;
import java.io.FileReader;

public class GenerateReport extends WorkOutPlan {
    // Notes for Geffery, delete when done
    // this class extends WorkoutPlan so it can call any public method from WorkOutPlan here(getters and setters)
    // Also see, class WorkOut, there are some useful function there too, you will need to create an object to use them.
    public GenerateReport(String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
    }
    // Leave this blank for now
    @Override
    public void logWorkout() {

    }
    //TODO: implement this method @geffery
    @Override
    public void generateReport() {

    }
}
