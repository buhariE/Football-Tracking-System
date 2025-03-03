import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;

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

        Data.storeDataToFile("src/test_users.txt", "Username: Brad11", "StartingLevel: Beginner","GoalLevel: N/A");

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
        Data.modifyUserInfo("mike", newUser, "src/test_users.txt");

        // Read file to check if the new user was added
        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
        assertTrue(lines.contains(newUser), "New user should be added to file.");
    }

    @Test
    void testModifyUserInfo_UpdateExistingUser() throws Exception {
        // Update existing user's workout plan
        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt");

        // Read file to check if the existing user's data was updated
        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
        assertTrue(lines.contains(updatedUserInfo), "Existing user info should be updated.");
        assertFalse(lines.contains("UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Bi-Weekly, Duration: 20"),
                "Old user data should be replaced.");
    }

    @Test
    void testGetUserData_ValidUser() throws Exception {
        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt");
        String[] userData = Data.getuserData("src/test_users.txt", "john");
        assertNotNull(userData, "User data should not be null.");
        assertArrayEquals(new String[]{"john", "Intermediate", "Advanced", "Attacking", "Daily", "25"}, userData, "User data should match expected values.");
    }

    @Test
    void testGetUserData_UserNotFound() throws Exception {
        String[] userData = Data.getuserData("src/test_users.txt", "unknownUser");
        assertNull(userData, "Should return null for a user that does not exist.");
    }

    @Test
    void testExtractUserInfo() {
        String sampleLine = "UserName: alice, StartingLevel: Beginner, GoalLevel: Intermediate, WorkoutPlan: Attacking, WorkoutFrequency: Weekly, Duration: 30";
        String[] extractedData = Data.extractUserInfo(sampleLine);

        assertArrayEquals(new String[]{"alice", "Beginner", "Intermediate", "Attacking", "Weekly", "30"},
                extractedData, "Extracted data should match expected values.");
    }
    private static final String TEST_FILE_PATH = "src/test_users.txt";
    private void createTestFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEST_FILE_PATH))){
            writer.write("username: testuser, email: test@example.com, age: 25, country: Canada\n");
            writer.write("username: anotheruser, email: another@example.com, age: 30, country: USA\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Test
    public void testgetuserdatahashmapvaliduser() {
        createTestFile();
        HashMap<String, String> result = Data.getUserDatahashMap(TEST_FILE_PATH, "testuser");
        assertNotNull(result);
        assertEquals("testuser", result.get("username"));
        assertEquals("test@example.com", result.get("email"));
        assertEquals("25", result.get("age"));
        assertEquals("Canada", result.get("country"));
    }

}
