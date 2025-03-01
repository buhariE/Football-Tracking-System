import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.io.*;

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

        Data.storeDataToFile("src/test_users.txt", "Brad11", "Beginner","");

        assertTrue(Data.checkDuplicateUsername("src/test_users.txt", "BRad11")); // Duplicate Username
        assertFalse(Data.checkDuplicateUsername("src/test_users.txt", "Bradiee")); // New Username
    }

    @Test
    void testAddUser() throws Exception {

        assertTrue(Data.addUser("src/test_users.txt","Messi", "Intermediate",""));
        assertFalse(Data.addUser("src/test_users.txt","Messi", "Advanced",""));
    }

}
