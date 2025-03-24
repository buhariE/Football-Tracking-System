import java.time.LocalDate;
import java.util.HashMap;
import java.util.Scanner;

public class GenerateReport extends WorkOutPlan {
    private final String username;
    private final DataStorage dataStorage;

    public GenerateReport(String username,String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
        this.username = username;
        this.dataStorage = new DataStorage("users.txt");
    }

    // Leave this blank for now
    @Override
    public void logWorkout() {

    }

    //TODO: implement this method @geffery
    @Override
    public void generateReport() {
        try {
            HashMap<String, String> userData = Data.getUserDatahashMap("users.txt", username);

            if (userData == null) {
                System.out.println("[!] USER NOT FOUND. CANNOT GENERATE REPORT.");
                return;
            }

            System.out.println("\n=============================================================");
            System.out.println("                      USER TRAINING REPORT                    ");
            System.out.println("=============================================================");
            System.out.printf("%-18s: %s%n", "Username", username);
            System.out.printf("%-18s: %s%n", "Starting Level", getSkillLevel());
            System.out.printf("%-18s: %s%n", "Goal Level", getGoalLevel());
            System.out.printf("%-18s: %s%n", "Workout Plan", getPosition().getPositionName());
            System.out.printf("%-18s: %s%n", "Frequency", getFrequency().name());
            System.out.printf("%-18s: %s%n", "Duration", getDuration());

            System.out.println("\n====================== TRAINING HISTORY ======================");
            System.out.printf("%-23s | %-20s | %-15s%n", "DATE RANGE", "WORKOUT", "COMPLETION %");
            System.out.println("--------------------------------------------------------------");
            String positionName = getPosition().getPositionName();
            String properCasePositionName = positionName.charAt(0) + positionName.substring(1).toLowerCase();
            String[] skillAreas = Data.getSkillAreas().get(properCasePositionName);
            if (skillAreas == null) {
                System.out.println("[!] no skills found for this position.");
                return;
            }

            for (String skill : skillAreas) {
                String fetchedUserData = Data.getUserDirect("users.txt", username, skill);
                if (!fetchedUserData.equals("N/A")) {
                    String percentage = fetchedUserData.split(" ")[0];
                    String date = fetchedUserData.split(" ")[1];

                    System.out.printf("%-20s | %-20s | %-15s%n", date + " - " + LocalDate.now(), skill, percentage);
                }
            }

            System.out.println("\n=============================================================");


        } catch (Exception e) {
            System.out.println("[!] ERROR GENERATING REPORT " + e.getMessage());
        }
    }
}
