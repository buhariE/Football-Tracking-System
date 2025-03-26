package workout;
import data.*;
import menu.*;
import user.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Scanner;

/**
 * The LogWorkout class extends WorkOutPlan and is responsible for managing and logging a user's workout progress for a selected skill area.
 */
public class LogWorkout extends WorkOutPlan {

    private final String username; // Username of user that is currently logged-in

    /**
     * Constructs a LogWorkout object by passing the necessary user workout data to the parent WorkOutPlan constructor.
     *
     * @param username   the username of the user
     * @param position   the selected position
     * @param skillLevel the user's current skill level
     * @param goalLevel  the user's goal skill level
     * @param duration   the workout duration in minutes (as a string)
     * @param frequency  the workout frequency string
     */
    public LogWorkout(String username, String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
    }

    /**
     * Prompts the user to select a skill area, log workout progress for each exercise, and update their completion percentage for that skill.
     *
     * @throws Exception if there is a failure in reading/writing user data
     */
    @Override
    public void logWorkout(String userFile) throws Exception {
        Scanner sc = new Scanner(System.in);

        DataStorage dataStorage = new DataStorage(userFile);

        // Retrieve user data as an object
        User user = dataStorage.getUserData(username);

        String userPosition = user.getPosition();
        int duration = Integer.parseInt(user.getWorkoutDuration().replaceAll("[^0-9]", ""));

        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOG WORKOUT PROGRESS >> " + userPosition);
        System.out.println("--------------------------------------------------------------------");

        // Retrieve the list of skill areas for the user's position
        String[] skills = PlayerPositions.skillNames(userPosition);
        MenuFunctions.displayList(skills); // Display all skill options to the user

        while(true){
            try{
                System.out.println();
                System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU: ");

                String logProgressChoice = sc.nextLine();

                // Input validation loop that accepts only -1 or 1 through 7
                while(logProgressChoice.isEmpty() ||
                        !logProgressChoice.matches("^-1|[1-7]$"))
                {
                    System.out.println("INVALID INPUT!");
                    System.out.print("CHOOSE THE SKILL AREA TO LOG PROGRESS OR '-1' TO GO MENU: ");

                    logProgressChoice = sc.nextLine();
                }

                // Check if user chooses to go back to menu
                if (logProgressChoice.equals("-1")){
                    menu.MenuFunctions.menuFunctionality(username, userPosition, userFile, sc);
                }

                // Get the selected skill based on user input
                String selectedSkill = skills[Integer.parseInt(logProgressChoice) - 1];
                // check if user logged this skill already
                boolean skillAlreadyLogged = DataStorage.userDataExists(userFile, username, selectedSkill);
                String warning = String.format("""
                        
                        [!] Averaging %s log for today (1)Yes,(2)No? :\s
                        """,selectedSkill);
                LocalDate today = LocalDate.now();
                double prevProgress = 0;
                if (skillAlreadyLogged){
                    String dateLogged = Objects.requireNonNull(DataStorage.getUserDirect(userFile, username, selectedSkill)).split(" ")[1];
                    prevProgress = Double.parseDouble(Objects.requireNonNull(DataStorage.getUserDirect(userFile, username, selectedSkill)).split(" ")[0].replaceAll("[^0-9]", ""));
                    LocalDate lastLoggedDate = LocalDate.parse(dateLogged);
                    if(today.isEqual(lastLoggedDate)){
                        int answer = MenuFunctions.getValidIntegerInRange(sc,warning,1,2,true);
                        if (answer != 1){
                            logWorkout(userFile);
                            break;
                        }

                    }
                }
                logProcess(userFile,username,selectedSkill,duration,userPosition,today.toString(),sc,prevProgress);
                break; // Exit loop after logging one skill

            } catch (Exception e) {
                // Handle any unexpected input or logic error
                System.out.println("[!] SOMETHING WENT WRONG.");
                System.out.println(e.getMessage());
                sc.nextLine();
            }
        }
    }

    private void logProcess(String userFile, String username, String selectedSkill,int duration,String userPosition,String today,Scanner sc,double prevProgress) throws Exception {
        Workout workout = new Workout(duration,Skills.valueOf(selectedSkill),getFrequency());
        String[] exercises = Skills.valueOf(selectedSkill).getExercises();


        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOG WORKOUT PROGRESS >> " + userPosition + " >> " + selectedSkill);
        System.out.println("--------------------------------------------------------------------");

        MenuFunctions.displayList(exercises);  // Show exercises under the selected skill

        int durationProgression;
        double percentage = 0;
        int cumulativePercentage = 0;

        // Loop through each exercise and log duration
        for(String exercise : exercises){
            System.out.println();
            durationProgression = MenuFunctions.getValidIntegerInRange(sc,
                    "LOG PROGRESS FOR "+ exercise.toUpperCase()+" ",
                    0,duration
            );

            System.out.println("[*] LOGGED "+durationProgression+"/"+duration+" MINUTES FOR "+exercise.toUpperCase());

            // Convert to percentage for the specific exercise
            workout.setExerciseDuration(exercise, durationProgression);
            percentage += (workout.calculateExerciseDuration(exercise))/exercises.length;
            // Calculate average percentage across all exercises in the skill
//            if(prevProgress!=0){
//                cumulativePercentage = (int)(percentage+prevProgress)/2;
//                workout.setExerciseDuration(exercise, ((cumulativePercentage/100)*10));
//                percentage = workout.calculateExerciseDuration(exercise);
//            }
            workout.updateWorkoutProgress();
        }



        // Format and store the skill log with its completion percentage and date
        String formattedDurationProgression = workout.toString()+" "+today;

        // Write the updated progress to the data file
        //DataStorage.modifyUserInfo(username, formattedDurationProgression, userFile, false);

        DataStorage.updateUserInfo(username,formattedDurationProgression,userFile,selectedSkill);

        System.out.println("--------------------------------------------------------------------");
        System.out.println("LOGGED SUCCESSFULLY: "+String.format("%.2f",percentage)+"% "+selectedSkill+" | "+today+" | ");
        System.out.println("--------------------------------------------------------------------");
    }



    // leave this blank for now.
    @Override
    public void generateReport(String userFile) {}
}
