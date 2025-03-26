package workout;

import data.*;
import menu.*;
import user.*;

import java.time.LocalDate;
import java.util.Scanner;
// logWorkout extends workout.WorkOutPlan and is responsible for logging the user's workout progress
public class LogWorkout extends WorkOutPlan {
    private final Scanner scanner = new Scanner(System.in);// scanner used for user input
    private final DataStorage dataStorage = new DataStorage("data/users.txt");// responsible for handling the file operations/storing data
    private final String username;// username of user that is logged in
    private String password;// password of user that is logged in
// this constructor initializes workout.LogWorkout method with all necessary data
    public LogWorkout(String username, String password, String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
        this.password = password;

    }

    //TODO: implement this method @geffery
    @Override
    public void logWorkout() throws Exception {
        Scanner sc = new Scanner(System.in);
        // Create an instance of data.DataStorage
        DataStorage dataStorage = new DataStorage("data/users.txt");

        // Retrieve user data as an object
        User user = dataStorage.getUserData(username);

        // Extract user details using getter methods instead of array indexing
        String userPosition = user.getPosition();
        int duration = Integer.parseInt(user.getWorkoutDuration().replaceAll("[^0-9]", ""));

        System.out.println("--------------------------------------------------------------------");
        System.out.println("Log workout.Workout Progress >> " + userPosition);
        System.out.println("--------------------------------------------------------------------");

        // Retrieve skills for the user's position
        //TODO you can implement WorkOut class here
        String[] skills = PlayerPositions.skillNames(userPosition);
        MenuFunctions.displayList(skills);

        int logProgressChoice;

        while(true){
            try{
                System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU :");
                logProgressChoice = sc.nextInt();
                if (logProgressChoice >=1 && logProgressChoice <=7) {
                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Log workout.Workout Progress >> "+userPosition+" >> "+skills[logProgressChoice-1]);
                    System.out.println("--------------------------------------------------------------------");
                    String[] exercises = Skills.valueOf(skills[logProgressChoice-1]).getExercises();
                    MenuFunctions.displayList(exercises);

                    int durationProgression;

                    // we want to loop here
                    LocalDate localDate = LocalDate.now();
                    sc.nextLine(); // consumes EOL
                    double percentage = 0;
                    for(String exercise : exercises){
                        durationProgression = MenuFunctions.getValidIntegerInRange(sc,"Log progress for "+exercise+" :",0,duration);
                        //TODO you can implement WorkOut class here
                        System.out.println("[*] Logged "+durationProgression+" / "+duration+" minutes for "+exercise);

                        percentage += ((double) durationProgression /duration)*100;

                    }

                    percentage = percentage / exercises.length;
                    String formattedDurationProgression = skills[logProgressChoice-1]+": "+ String.format("%.2f",percentage) + "% "+localDate;

                    // Use the retrieved password in the modifyUserInfo() call
                    dataStorage.modifyUserInfo(username, user.getPassword(), formattedDurationProgression, "data/users.txt", false);


                    System.out.println("--------------------------------------------------------------------");
                    System.out.println("Logged successfully :: "+String.format("%.2f",percentage)+"% "+skills[logProgressChoice-1]+" | "+localDate+" | ");
                    System.out.println("--------------------------------------------------------------------");

                    break;
                } else if (logProgressChoice == -1) {
                    MenuFunctions.menuFunctionality(userPosition,userPosition,sc);
                } else {
                    System.out.println("[!] Invalid input");
                }
            } catch (Exception e) {
                System.out.println("[!] Invalid input");
            }
        }
//        data.Skills[] skills = getPlayerSkills(); // get the skills based on the position of the user (inherited from workoutPlan)
//        int duration = getDuration();// get the duration of the exercise (inherited from workoutPlan)
//        data.Frequency frequency = getFrequency();// needed to initialize parent class
//        LocalDateTime date = LocalDateTime.now();// get the current date and time
//
//        // basic menu display
//        System.out.println("--------------------------------------------------------------------");
//        System.out.println("Log workout.Workout Progress >> " + getPosition().getPositionName());
//        System.out.println("--------------------------------------------------------------------");
//        for (int i = 0; i < skills.length; i++) {
//            System.out.println("[" + (i + 1) + "] " + skills[i].getSkillName());// list of workouts
//        }
//        // user either picks a skill or exits
//        System.out.println(username + " Please select a skill to log (1-" + skills.length + ") or -1 to exit:");
//        int answer = menu.MenuFunctions.getValidIntegerInRange(scanner,"",-1, skills.length);// inputs can be integers from -1 to 3
//
//
//        if (answer == -1) {
//            return;// exit if the user chooses to cancel
//        }
//        if (answer < 1 || answer > skills.length) {
//
//            return;
//        }
//        data.Skills answerskill = skills[answer-1];//
//        workout.Workout workout = generateWorkOutRep(duration, answerskill);
//        String[] exercises = answerskill.getExercises();
//
//        for (String exercise : exercises) {
//            int logtime = menu.MenuFunctions.getValidIntegerInRange(scanner, "Log minutes for " + exercise +  " (0- "+duration+"): ", 0,duration);
//            workout.setExerciseDuration(exercise, logtime);
//            System.out.println("[*] Logged " + logtime + " / " + duration + " minutes");
//            System.out.println();
//        }
//        workout.updateWorkoutProgress();
//        double logtotal = workout.getWorkoutProgress() * 100;// percent of completion
//        String logentry = String.format("%s: %.2f%% %s", answerskill.getSkillName(), logtotal, date);// formatting of entry
//
//        try {
//            dataStorage.modifyUserInfo(username, password, logentry, "users.txt", false);// store user data
//            System.out.println("----------------------------------------------------------------------------------------------------------------------");
//            System.out.println(" logged successfully: " + answerskill.getSkillName() + ": " + String.format("%.2f", logtotal) + "% " + date);
//            // print skill name, log total, current date and current time
//            System.out.println("----------------------------------------------------------------------------------------------------------------------");
//
//
//        }catch (Exception e) {
//            System.out.println("failed to log: " + logentry);
//        }


    }
    // private helper method to get a valid integer in range

    // leave this blank for now.
    @Override
    public void generateReport() {}
}
