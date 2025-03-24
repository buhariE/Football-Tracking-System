

import java.time.LocalDateTime;
import java.util.Scanner;
// logWorkout extends WorkOutPlan and is responsible for logging the user's workout progress
public class LogWorkout extends WorkOutPlan {
    private final Scanner scanner = new Scanner(System.in);// scanner used for user input
    private final DataStorage dataStorage = new DataStorage("users.txt");// responsible for handling the file operations/storing data
    private final String username;// username of user that is logged in
    private String password;// password of user that is logged in
// this constructor initializes LogWorkout method with all necessary data
    public LogWorkout(String username, String password, String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
        this.password = password;

    }

    //TODO: implement this method @geffery
    @Override
    public void logWorkout() {
        Skills[] skills = getPlayerSkills(); // get the skills based on the position of the user (inherited from workoutPlan)
        int duration = getDuration();// get the duration of the exercise (inherited from workoutPlan)
        Frequency frequency = getFrequency();// needed to initialize parent class
        LocalDateTime date = LocalDateTime.now();// get the current date and time

        // basic menu display
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Log Workout Progress >> " + getPosition().getPositionName());
        System.out.println("--------------------------------------------------------------------");
        for (int i = 0; i < skills.length; i++) {
            System.out.println("[" + (i + 1) + "] " + skills[i].getSkillName());// list of workouts
        }
        // user either picks a skill or exits
        System.out.println(username + " Please select a skill to log (1-" + skills.length + ") or -1 to exit:");
        int answer = getValidIntegerInRange(scanner,"",-1, skills.length);// inputs can be integers from -1 to 3


        if (answer == -1) {
            return;// exit if the user chooses to cancel
        }
        if (answer < 1 || answer > skills.length) {

            return;
        }
        Skills answerskill = skills[answer-1];//
        Workout workout = generateWorkOutRep(duration, answerskill);
        String[] exercises = answerskill.getExercises();
        double logtotal = 0;
        for (String exercise : exercises) {
            int logtime = getValidIntegerInRange(scanner, "Log minutes for " + exercise +  " (0- "+duration+"): ", 0,duration);
            workout.setExerciseDuration(exercise, logtime);
            System.out.println("[*] Logged " + logtime + " / " + duration + " minutes");
            System.out.println();
        }
        workout.updateWorkoutProgress();
        logtotal = workout.getWorkoutProgress() * 100;// percent of completion
        String logentry = String.format("%s: %.2f%% %s", answerskill.getSkillName(), logtotal, date);// formatting of entry
        String fomatteddate = date.toLocalDate().toString();// seperated date from date
        String formattedtime = date.toLocalTime().toString();// seperated time from date
        try {
            dataStorage.modifyUserInfo(username, password, logentry, "users.txt", false);// store user data
            System.out.println("----------------------------------------------------------------------------------------------------------------------");
            System.out.println(" logged successfully: " + answerskill.getSkillName() + ": " + String.format("%.2f", logtotal) + "% " +"current date: "+ fomatteddate + " current time: " + formattedtime);
            // print skill name, log total, current date and current time
            System.out.println("----------------------------------------------------------------------------------------------------------------------");


        }catch (Exception e) {
            System.out.println("failed to log: " + logentry);
        }


    }
    // private helper method to get a valid integer in range
    private int getValidIntegerInRange(Scanner scanner, String message, int min, int max) {
        int value;
        while (true) {
            System.out.println(message);
            try {
                value = Integer.parseInt(scanner.nextLine());
                if (value >= min && value <= max) {
                    return value;
                }
            }catch (NumberFormatException ignored) {}
            System.out.println("invalid input must be between " + min + " and " + max);
        }
    }
    // leave this blank for now.
    @Override
    public void generateReport() {

    }
}
