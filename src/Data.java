import java.io.*;
import java.util.*;

public class Data {
    public static HashMap<String, String> userInformation = new HashMap<>();

    public static boolean addUser (String filename, String userName, String skillLevel) throws Exception {
        // Check if the username already exists
        if (checkDuplicateUsername(filename, userName)){
            return false;
        }

        // Add username if it does not exist
        storeDataToFile(filename,userName, skillLevel);
        return true;
    }

    // Read the file user.txt and checks for anyDuplicate username
    public static boolean checkDuplicateUsername(String filename, String inputUsername) throws Exception {

        FileReader file = new FileReader(filename);
        BufferedReader br = new BufferedReader(file);

        String line = br.readLine();

        while(line != null) {
            String [] separation = line.split(",");

            if (separation.length == 2) {
                String userName = separation[0];
                String skillLevel = separation[1];

                if (userName.equals(inputUsername)){
                    br.close();
                    return true;
                }
            }
            line = br.readLine();
        }
        br.close();
        return false;
    }

    // Appends data to the file
    public static void storeDataToFile(String filename, String userName, String skillLevel) throws Exception {
        try {
            File file = new File(filename);
            FileWriter userInfo = new FileWriter(file, true);
            userInfo.write(userName + "," + skillLevel+"\n");
            userInfo.close();
        }
        catch (Exception e){
            System.out.println("Error writing user data to file: "+ e);

        }
    }

}
