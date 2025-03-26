package test;

import static org.junit.jupiter.api.Assertions.*;
import data.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import workout.*;
import user.*;

public class DataTest {

// ==========================
//   Tests for WorkOutPlan
// ==========================

    class TestWorkOutPlan extends WorkOutPlan {

        /**
         * Constructor for workout plan configuration.
         *
         * @param position   the player's position
         * @param skillLevel the current skill level of the user
         * @param goalLevel  the target skill level of the user
         * @param duration   the workout duration string
         * @param frequency  the frequency of the workout
         */
        public TestWorkOutPlan(String position, String skillLevel, String goalLevel, String duration, String frequency) {
            super(position, skillLevel, goalLevel, duration, frequency);
        }

        @Override
        public void logWorkout(String userFile) throws Exception {

        }

        @Override
        public void generateReport(String userFile) {

        }
    }

    /**
     * Tests whether the correct PlayerPosition enum is returned based on the string input provided during initialization.
     */
    @Test
    void testGetPosition() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("GOALKEEPING", "BEGINNER", "INTERMEDIATE", "15", "BIWEEKLY");

        PlayerPositions expected = PlayerPositions.GOALKEEPING;
        PlayerPositions actual = plan.getPosition();

        assertEquals(expected, actual);
    }

    /**
     * Verifies that the user's current skill level is correctly returned as a Level enum from the plan.
     */
    @Test
    void testGetSkillLevel() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("ATTACKING", "INTERMEDIATE", "ADVANCED", "18", "MONTHLY");

        Level expected = Level.INTERMEDIATE;
        Level actual = Level.valueOf(plan.getSkillLevel());

        assertEquals(expected, actual);
    }

    /**
     * Confirms that the user's goal skill level is correctly interpreted and returned from the workout plan.
     */
    @Test
    void testGetGoalLevel() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("ATTACKING", "BEGINNER", "ADVANCED", "25", "MONTHLY");

        Level expected = Level.ADVANCED;
        Level actual = Level.valueOf(plan.getGoalLevel());

        assertEquals(expected, actual);
    }

    /**
     * Validates that the duration input string is correctly parsed and stored as an integer value.
     */
    @Test
    void testGetDuration() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("DEFENDING", "BEGINNER", "ADVANCED", "10", "DAILY");

        int expected = 10;
        int actual = plan.getDuration();

        assertEquals(expected, actual);
    }

    /**
     * Ensures that the frequency string input is correctly converted to the corresponding Frequency enum.
     */
    @Test
    void testGetFrequency() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("DEFENDING", "BEGINNER", "ADVANCED", "30", "WEEKLY");

        Frequency expected = Frequency.WEEKLY;
        Frequency actual = plan.getFrequency();

        assertEquals(expected, actual);
    }

    /**
     * Tests that the correct array of Skills enums is returned based on the selected player position.
     */
    @Test
    void testGetPlayerSkills() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("ATTACKING", "BEGINNER", "ADVANCED", "10", "DAILY");

        Skills[] expected = {
                Skills.STAMINA,
                Skills.SPEED,
                Skills.SHOOTING,
                Skills.AERIAL,
                Skills.BALL_CONTROL,
                Skills.DRIBBLING,
                Skills.PASSING
        };

        Skills[] actual = plan.getPlayerSkills();

        assertArrayEquals(expected, actual);
    }

    /**
     * Verifies that the workout plan correctly maps each skill to its corresponding list of exercises for the given position.
     */
    @Test
    void testGetWorkoutPlan() {
        WorkOutPlan plan = new DataTest.TestWorkOutPlan("GOALKEEPING", "BEGINNER", "ADVANCED", "15", "MONTHLY");

        HashMap<String, String[]> expected = new HashMap<>();
        expected.put("AGILITY", new String[]{"Lateral Hops", "Speed Ladder", "Cone Drills", "Quick Turns", "Explosive Starts"});
        expected.put("DISTRIBUTION", new String[]{"Throwing Accuracy", "Goal Kicks", "Punt Practice", "Quick Passes", "Rolling Distribution"});
        expected.put("CROSSING", new String[]{"Crossing Under Pressure", "Timed Crosses", "Cut-back Crosses", "Long Ball Accuracy", "Driven Crosses"});
        expected.put("DIVING", new String[]{"Low Dive Saves", "High Dive Saves", "Angle Blocking", "One-Handed Saves", "Diving Reflex Drills"});
        expected.put("BALL_CONTROL", new String[]{"Cone Dribbling", "First Touch Drills", "Close Control Dribbling", "Juggling", "Wall Passing"});
        expected.put("REFLEX", new String[]{"Reaction Ball Drills", "Rapid Shot Stops", "Reflex Training Lights", "Fast Hand-Eye Coordination", "Close-Range Saves"});
        expected.put("PASSING", new String[]{"Short Passing Drills", "Long Ball Practice", "One-Touch Passing", "Through Ball Training", "Wall Passing"});

        HashMap<String, String[]> actual = plan.getWorkoutPlan();

        assertEquals(expected.keySet(), actual.keySet());
    }

// ==========================
//   Tests for DataStorage
// ==========================

    File testFile; // Temporary file used for testing DataStorage functionality

    /**
     * Prepares a clean test file before each test.
     * Deletes any existing version and creates a fresh empty file.
     */
    @BeforeEach
    void setUp() throws IOException {
        testFile = new File("src/test/test_users.txt");

        // Always reset the file to a clean state
        if (testFile.exists()) {
            testFile.delete();
        }

        testFile.createNewFile(); // Create a new empty file for test data
    }

    /**
     * Tests whether getUserData(String username) successfully reads user information from the file and returns the expected username.
     */
    @Test
    void testGetUserData() throws Exception {
        // Sample user line written to the test file
        String line = "UserName: randomUser, StartingLevel: BEGINNER, GoalLevel: INTERMEDIATE, WorkoutPlan: ATTACKING, WorkoutFrequency: WEEKLY( 3 days ), Duration: 10 minutes";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
            writer.write(line);
        }

        // Create DataStorage using the test file path
        DataStorage storage = new DataStorage(testFile.getPath());

        // Call the method with the correct username
        String expected = "randomUser".toLowerCase(); // usernames are stored in lowercase
        User actual = storage.getUserData("randomUser");

        assertEquals(expected, actual.getUsername());
    }

    /**
     * Tests whether getUserDirect correctly retrieves the specified value for a given user and key from a formatted data line in the file.
     *
     * @throws Exception if file read/write operations fail
     */
    @Test
    void testGetUserDirect() throws Exception {

        // Prepare a sample user data line and write it to the test file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
            writer.write("UserName: geff13, StartingLevel: BEGINNER, GoalLevel: INTERMEDIATE, " +
                    "WorkoutPlan: ATTACKING, WorkoutFrequency: WEEKLY( 3 days ), Duration: 10 minutes, " +
                    "BALL_CONTROL: 100.00% 2025-03-25");
        }

        String filepath = testFile.getPath();

        // Assert that getUserDirect fetches the correct value for the "UserName" key
        assertEquals("geff13", DataStorage.getUserDirect(filepath, "geff13", "UserName"));
    }



// ==========================
//   Tests for Workout
// ==========================

    /**
     * Tests whether setExerciseDuration correctly records the time spent on a specific exercise and
     * whether calculateExerciseDuration returns the correct normalized value.
     */
    @Test
    void testSetExerciseDuration() {
        int totalDuration = 20; // Total time user allocated for the workout
        int duration = 10;      // Time spent on a specific exercise

        Frequency frequency = Frequency.DAILY;      // User works out daily
        Skills skills = Skills.DRIBBLING;           // Skill group selected: Dribbling

        // Create Workout instance for this user
        Workout workout = new Workout(totalDuration, skills, frequency);

        // Select the first exercise from the Dribbling skill set
        String exerciseName = skills.getExercises()[0];

        // Record the time spent on the selected exercise
        workout.setExerciseDuration(exerciseName, duration);

        // Calculate the percentage of total workout time spent on this exercise
        double actual = workout.calculateExerciseDuration(exerciseName);
        double expected = (double) duration / totalDuration;

        assertEquals(expected, actual);
    }


    /**
     * Tests whether the workout progress is correctly calculated across multiple exercises.
     */
    @Test
    void testCalculateExerciseProgress() {
        int duration = 20;                       // Total time user allocated for the workout
        Frequency frequency = Frequency.WEEKLY; // Weekly workout frequency
        Skills skills = Skills.SHOOTING;       // Skill group selected: Shooting

        // Create Workout instance
        Workout workout = new Workout(duration, skills, frequency);

        // Assign durations to three different shooting exercises
        String[] exercises = skills.getExercises();
        workout.setExerciseDuration(exercises[0], 10);
        workout.setExerciseDuration(exercises[1], 15);
        workout.setExerciseDuration(exercises[2], 5);

        // Update internal progress values
        workout.updateWorkoutProgress();

        // Calculate expected progress:
        double expected = ((10.0 / duration) + (15.0 / duration) + (5.0 / duration))
                / exercises.length
                / frequency.getDays();

        double actual = workout.getWorkoutProgress();

        assertEquals(expected, actual);
    }

// ==========================
//   Tests for ValidateUser
// ==========================

    /**
     * Tests whether the username is valid or not while signing up.
     */
    @Test
    void testValidateUsername_InvalidCharacters() {

        int expected = 3;
        int actual = ValidateUser.validateUsername("hello.kitty"); // Username contains invalid characters

        assertEquals(expected, actual);
    }

    /**
     * Tests validateUsername when the username is too short (less than 6 characters).
     */
    @Test
    void testValidateUsername_TooShort() {

        int expected = 4;
        int actual = ValidateUser.validateUsername("ab1"); // Username is too short

        assertEquals(expected, actual);
    }

    /**
     * Tests whether the password is valid or not while signing up.
     */
    @Test
    void testValidatePassword_TooShort() {

        int expected = 2;
        int actual = ValidateUser.validatePassword("Brad.1"); // Password is too short

        assertEquals(expected, actual);
    }

    /**
     * Tests whether the password is valid or not while signing up.
     */
    @Test
    void testValidatePassword_NoUpperCase() {

        int expected = 3;
        int actual = ValidateUser.validatePassword("hello.12345"); // Password doesn't contain an Uppercase character

        assertEquals(expected, actual);
    }

    /**
     * Tests that validateCredentials returns true when given correct raw password and username that matches the hashed record in file.
     *
     * @throws Exception if something goes wrong during file operations
     */
    @Test
    void testValidateCredentials() throws Exception {
        String username = "Brad123";
        String rawPassword = "BradWilliams.1";
        String hashedPassword = ValidateUser.hashPassword(rawPassword);

        // Write "username: hashedPassword" to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
            writer.write(username + ": " + hashedPassword + "\n");
        }

        // Method hashes input internally and compares
        boolean actual = ValidateUser.validateCredentials(username, rawPassword, testFile.getPath());

        assertTrue(actual);
    }

    /**
     * Tests that checkDuplicateUsername correctly returns true when the username already exists in the file.
     */
    @Test
    void testCheckDuplicateUsername_Found() throws Exception {
        // Sample user line format: UserName: existingUser, ...
        String existingUsername = "existingUser";
        String line = "UserName: " + existingUsername + ", StartingLevel: BEGINNER, GoalLevel: ADVANCED, WorkoutPlan: DEFENDING, WorkoutFrequency: DAILY, Duration: 30 minutes";

        // Write the user line to the test file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
            writer.write(line);
        }

        // Call the method and assert it finds the duplicate
        boolean isDuplicate = ValidateUser.checkDuplicateUsername(testFile.getPath(), "existingUser");

        assertTrue(isDuplicate);
    }

    /**
     * Tests that checkDuplicateUsername returns false when the username is not present in the file.
     */
    @Test
    void testCheckDuplicateUsername_NotFound() throws Exception {
        String line = "UserName: someoneElse, StartingLevel: BEGINNER, GoalLevel: ADVANCED, WorkoutPlan: GOALKEEPING, WorkoutFrequency: WEEKLY, Duration: 25 minutes";

        // Write a different user to the test file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
            writer.write(line);
        }

        // Check for a username that doesn't exist
        boolean isDuplicate = ValidateUser.checkDuplicateUsername(testFile.getPath(), "newUser");

        assertFalse(isDuplicate);
    }

}
