import java.time.LocalDate;
import java.util.HashMap;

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
            //String positionName = getPosition().getPositionName();
            //String properCasePositionName = positionName.charAt(0) + positionName.substring(1).toLowerCase();
           // String[] skillAreas = Data.getSkillAreas().get(properCasePositionName);
            Skills[] skillset = getPlayerSkills();


            for (Skills skill : skillset) {
                String skillname = skill.getSkillName();
                String fetchedUserData = Data.getUserDirect("users.txt", username, skillname);
                if ( fetchedUserData != null && !fetchedUserData.equals("N/A")) {
                    String[] parts = fetchedUserData.split(" ");
                    if (parts.length >= 2) {
                        String percentage = parts[0];
                        String date = parts[1];

                        System.out.printf("%-20s | %-20s | %-15s%n", date + " - " + LocalDate.now(), skillname, percentage);
                    }
                }
            }

            System.out.println("\n=============================================================");


        } catch (Exception e) {
            System.out.println("[!] ERROR GENERATING REPORT " + e.getMessage());
        }
    }
}
