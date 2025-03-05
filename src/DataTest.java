import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.Paths;
import java.util.*;
import org.junit.jupiter.api.Test;

public class DataTest {

    File testFile;

    @BeforeEach
    void setUp() throws IOException {
        testFile = new File("src/test_users.txt");
        testFile.delete(); // Deletes the file if it already exists
        testFile.createNewFile(); // Creates a new empty file for the Test
    }

    @Test
    void testValidateUsername() {
        assertEquals(1, Menu.validateUsername("")); // Empty username
        assertEquals(2, Menu.validateUsername("1EXAG")); // Starts with number
        assertEquals(3, Menu.validateUsername("Optimum@Tension")); // Contains invalid character
        assertEquals(4, Menu.validateUsername("Joe")); // Too short
        assertEquals(0, Menu.validateUsername("bulletin23")); // Valid username
    }

    @Test
    void testCheckDuplicateUsername() throws Exception {

        Data.storeDataToFile("src/test_users.txt", "Brad11", "Beginner","Advanced");

        assertTrue(Data.checkDuplicateUsername("src/test_users.txt", "BRad11")); // Duplicate Username
        assertFalse(Data.checkDuplicateUsername("src/test_users.txt", "Bradiee")); // New Username
    }

    @Test
    void testAddUser() throws Exception {

        assertTrue(Data.addUser("src/test_users.txt","Messi", "Intermediate",""));
        assertFalse(Data.addUser("src/test_users.txt","Messi", "Advanced",""));
    }

    @Test
    void testModifyUserInfo_AddNewUser() throws Exception {
        // New user entry
        String newUser = "UserName: mike, StartingLevel: Advanced, GoalLevel: N/A, WorkoutPlan: Defending, WorkoutFrequency: Daily, Duration: 15";
        Data.modifyUserInfo("mike", newUser, "src/test_users.txt",true);

        // Read file to check if the new user was added
        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
        assertTrue(lines.contains(newUser), "New user should be added to file.");
    }

    @Test
    void testModifyUserInfo_UpdateExistingUser() throws Exception {
        // Update existing user's workout plan
        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt",true);

        // Read file to check if the existing user's data was updated
        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
        assertTrue(lines.contains(updatedUserInfo), "Existing user info should be updated.");
        assertFalse(lines.contains("UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Bi-Weekly, Duration: 20"),
                "Old user data should be replaced.");
    }

    @Test
    void testGetUserData_ValidUser() throws Exception {
        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt",true);
        String[] userData = Data.getUserData("src/test_users.txt", "john");
        assertNotNull(userData, "User data should not be null.");
        assertArrayEquals(new String[]{"john", "Intermediate", "Advanced", "Attacking", "Daily", "25"}, userData, "User data should match expected values.");
    }

    @Test
    void testGetUserData_UserNotFound() throws Exception {
        String[] userData = Data.getUserData("src/test_users.txt", "unknownUser");
        assertNull(userData, "Should return null for a user that does not exist.");
    }

    @Test
    void testExtractUserInfo() {
        String sampleLine = "UserName: alice, StartingLevel: Beginner, GoalLevel: Intermediate, WorkoutPlan: Attacking, WorkoutFrequency: Weekly, Duration: 30";
        String[] extractedData = Data.extractUserInfo(sampleLine);

        assertArrayEquals(new String[]{"alice", "Beginner", "Intermediate", "Attacking", "Weekly", "30"},
                extractedData, "Extracted data should match expected values.");
    }

    @Test
    void logWorkoutProgressTest1() throws Exception {
        Data.addUser("src/test_users.txt", "john", "Intermediate","Advanced");
        String testNewInfo = "WorkoutPlan: Attacking, WorkoutFrequency: BI-WEEKLY( 10 days ), Duration: 10 minutes";
        Data.modifyUserInfo("john", testNewInfo, "src/test_users.txt",false);
        String formattedProgressData = "Stamina: 50.00% 2025-03-05";
        Data.modifyUserInfo("john", formattedProgressData, "src/test_users.txt",false);
        String[] expectedNewUserData = {"john","Intermediate","Advanced","Attacking","BI-WEEKLY( 10 days )","10 minutes","50.00% 2025-03-05"};
        String[] actualNewUserData = Data.getUserData("src/test_users.txt","john");
        System.out.println(Arrays.toString(actualNewUserData));
        assertArrayEquals(expectedNewUserData, actualNewUserData);

    }



}
