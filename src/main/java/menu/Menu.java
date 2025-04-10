package menu;

/**
 * The Menu class is the entry point that loads the program.
 */
public class Menu {

    /**
     * This method allows the program to accept command-line arguments for the user data and credentials files.
     *
     * @param args Command-line arguments (args[0] = user file, args[1] = credentials file)
     * @throws Exception Handles any unexpected input or file access issues
     */
    public static void main(String[] args) throws Exception {
        String userFile = "src/main/java/data/users.csv";
        String credentialFile = "src/main/java/data/credentials.csv";

        if (args.length > 0){
            userFile = args[0];
        }
        if (args.length > 1) {
            credentialFile = args[1];
        }

        MenuFunctions.loadUpSequence(userFile, credentialFile);
    }
}