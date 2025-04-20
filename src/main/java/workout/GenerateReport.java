package workout;

/**
 * GenerateReport is a subclass of WorkOutPlan responsible for generating a formatted training report for a user.
 */
public class GenerateReport extends WorkOutPlan {

    private final String username; // Username of the user for whom the report is generated

    /**
     * Constructs a GenerateReport object with all necessary workout details.
     */
    private final String frequency;
    public GenerateReport(String username,String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
        this.frequency = frequency;
    }

    public String getRawFrequency() {
        return frequency;
    }

    // Leave this blank for now
    @Override
    public void logWorkout(String userFile) {

    }

    /**
     * Generates and displays a training report for the user.
     */
    @Override
    public void generateReport(String userFile) {
    }

    public String getUsername() {
        return username;
    }
}
