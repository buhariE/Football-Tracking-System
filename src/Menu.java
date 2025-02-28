import java.util.*;

public class Menu {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("ENTER YOUR USERNAME: ");
        String userName = sc.nextLine().trim(); // Removes whitespace at the beginning and the end of the input


        while(!(validateUsername(userName) == 0)) {
            switch (validateUsername(userName)) {
                case 1:
                    System.out.println("Username cannot be empty.");
                    break;
                case 2:
                    System.out.println("Username can not start with a number.");
                    break;
                case 3:
                    System.out.println("Username contains invalid characters.");
                    break;
                case 4:
                    System.out.println("Username has to be at least 4 characters long.");
                    break;
                case 5:
                    System.out.println("Username can not be all numbers.");
                    break;
            }
            System.out.print("ENTER YOUR USERNAME: ");
            userName = sc.nextLine().trim();
        }


        // Check for duplicate username
        while (Data.checkDuplicateUsername("src/users.txt", userName)) {
            System.out.println("Username already exists.");
            System.out.print("ENTER YOUR USERNAME: ");
            userName = sc.nextLine().trim();
        }
        System.out.println();


        String skillLevel;
        // Implement a Hash Set to store the valid Skill Set
        HashSet<String> validSkillSet = new HashSet<>();
        validSkillSet.add("Beginner");
        validSkillSet.add("Intermediate");
        validSkillSet.add("Advanced");


        int count = 0; // Counter to store the number of times the user attempts to input Skill Level

        while(true){
            System.out.print("ENTER YOUR CURRENT SKILL LEVEL\n[Beginner, Intermediate, Advanced] : ");
            skillLevel = sc.nextLine().trim();

            if (validSkillSet.contains(skillLevel)){
                break;
            }
            else{
                System.out.println();
                System.out.println("Invalid Skill Level.");
            }

            count++;

            // Check of the user fails to correctly input the Skill Level 3 consecutive times and display a message
            if (count % 3 == 0){
                System.out.println("\nYou have already attempted "+ count +" times. " +
                        "\nPlease make sure:" +
                        "\nThe Skill Level starts with a Capital Letter, " +
                        "\nthe spelling is correct, and " +
                        "\nit is one of the three Skill Sets mentioned.");
                System.out.println();
            }
        }

        boolean success = Data.addUser("src/users.txt",userName, skillLevel);
        if (success) {
            System.out.println("\nUser registered successfully!");

            // Ask the user for their goal level.
        }
        else {
            System.out.println("\nError: Could not store user data.");
        }

        // insert helper function here
    }

    // Helper function to validate username
    public static int validateUsername(String username) {
        if (username.isEmpty()) {
            return 1; // Empty username
        }
        if (Character.isDigit(username.charAt(0))) {
            return 2; // Starts with a number
        }
        if (!username.matches("[a-zA-Z0-9_]+")) {
            return 3; // Contains invalid characters
        }
        if (username.length() < 4) {
            return 4; // Too short
        }
        return 0; // Valid username
    }

    // Helper function to get all workout details


}