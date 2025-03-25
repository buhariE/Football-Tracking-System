package test;


import static org.junit.jupiter.api.Assertions.*;

import data.Frequency;
import data.PlayerPositions;
import data.Skills;
import org.junit.jupiter.api.*;


import java.io.*;
import java.nio.file.*;
import java.nio.file.Paths;
import java.util.*;
import org.junit.jupiter.api.Test;
import workout.WorkOutPlan;
import workout.Workout;

public class DataTest {

    File testFile;

   @BeforeEach
   void setUp() throws IOException {
       testFile = new File("src/test_users.txt");
       testFile.delete(); // Deletes the file if it already exists
        testFile.createNewFile(); // Creates a new empty file for the Test
    }
//
//    @Test
//    void testValidateUsername() {
//        assertEquals(1, workout.GenerateReport.user.ValidateUser.validateUsername("")); // Empty username
//        assertEquals(2, workout.GenerateReport.user.ValidateUser.validateUsername("1EXAG")); // Starts with number
//        assertEquals(3, workout.GenerateReport.user.ValidateUser.validateUsername("Optimum@Tension")); // Contains invalid character
//        assertEquals(4, workout.GenerateReport.user.ValidateUser.validateUsername("Joe")); // Too short
//        assertEquals(0, workout.GenerateReport.user.ValidateUser.validateUsername("bulletin23")); // Valid username
//    }
//
//    @Test
//    void testCheckDuplicateUsername() throws Exception {
//
//        Data.storeDataToFile("src/test_users.txt", "Brad11", "Beginner","Advanced");
//
//        assertTrue(Data.checkDuplicateUsername("src/test_users.txt", "BRad11")); // Duplicate Username
//        assertFalse(Data.checkDuplicateUsername("src/test_users.txt", "Bradiee")); // New Username
//    }
//
//    @Test
//    void testAddUser() throws Exception {
//
//        assertTrue(Data.addUser("src/test_users.txt","Messi", "Intermediate",""));
//        assertFalse(Data.addUser("src/test_users.txt","Messi", "Advanced",""));
//    }
//
//    @Test
//    void testModifyUserInfo_AddNewUser() throws Exception {
//        // New user entry
//        String newUser = "UserName: mike, StartingLevel: Advanced, GoalLevel: N/A, WorkoutPlan: Defending, WorkoutFrequency: Daily, Duration: 15";
//        Data.modifyUserInfo("mike", newUser, "src/test_users.txt",true);
//
//        // Read file to check if the new user was added
//        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
//        assertTrue(lines.contains(newUser), "New user should be added to file.");
//    }
//
//    @Test
//    void testModifyUserInfo_UpdateExistingUser() throws Exception {
//        // Update existing user's workout plan
//        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
//        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt",true);
//
//        // Read file to check if the existing user's data was updated
//        List<String> lines = Files.readAllLines(Paths.get("src/test_users.txt"));
//        assertTrue(lines.contains(updatedUserInfo), "Existing user info should be updated.");
//        assertFalse(lines.contains("UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Bi-Weekly, Duration: 20"),
//                "Old user data should be replaced.");
//    }
//
//    @Test
//    void testGetUserData_ValidUser() throws Exception {
//        String updatedUserInfo = "UserName: john, StartingLevel: Intermediate, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: Daily, Duration: 25";
//        Data.modifyUserInfo("john", updatedUserInfo, "src/test_users.txt",true);
//        String[] userData = Data.getUserData("src/test_users.txt", "john");
//        assertNotNull(userData, "workout.GenerateReport.user.User data should not be null.");
//        assertArrayEquals(new String[]{"john", "Intermediate", "Advanced", "Attacking", "Daily", "25"}, userData, "workout.GenerateReport.user.User data should match expected values.");
//    }
//
//    @Test
//    void testGetUserData_UserNotFound() throws Exception {
//        String[] userData = Data.getUserData("src/test_users.txt", "unknownUser");
//        assertNull(userData, "Should return null for a user that does not exist.");
//    }
//
//    @Test
//    void testExtractUserInfo() {
//        String sampleLine = "UserName: alice, StartingLevel: Beginner, GoalLevel: Intermediate, WorkoutPlan: Attacking, WorkoutFrequency: Weekly, Duration: 30";
//        String[] extractedData = Data.extractUserInfo(sampleLine);
//
//        assertArrayEquals(new String[]{"alice", "Beginner", "Intermediate", "Attacking", "Weekly", "30"},
//                extractedData, "Extracted data should match expected values.");
//    }
//
//    @Test
//    void logWorkoutProgressTest1() throws Exception {
//        Data.addUser("src/test_users.txt", "john", "Intermediate","Advanced");
//        String testNewInfo = "WorkoutPlan: Attacking, WorkoutFrequency: BI-WEEKLY( 10 days ), Duration: 10 minutes";
//        Data.modifyUserInfo("john", testNewInfo, "src/test_users.txt",false);
//        String formattedProgressData = "Stamina: 50.00% 2025-03-05";
//        Data.modifyUserInfo("john", formattedProgressData, "src/test_users.txt",false);
//        String[] expectedNewUserData = {"john","Intermediate","Advanced","Attacking","BI-WEEKLY( 10 days )","10 minutes","50.00% 2025-03-05"};
//        String[] actualNewUserData = Data.getUserData("src/test_users.txt","john");
//        System.out.println(Arrays.toString(actualNewUserData));
//        assertArrayEquals(expectedNewUserData, actualNewUserData);
//
//    }
//
//
//    // test for datahashmap
//    private String testFile(String content) throws IOException {
//        File testFile = File.createTempFile("testfile", "txt");
//        testFile.deleteOnExit();
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(testFile))) {
//            writer.write(content);
//        }
//        return testFile.getAbsolutePath();
//    }
//    @Test
//    void testUserDataHashmap() throws IOException {
//        String file = testFile("UserName: user1, StartingLevel: Advanced, GoalLevel: N/A, WorkoutPlan: Defending, WorkoutFrequency: DAILY, Duration: 25 minutes, Passing: 72.80% 2025-03-05, Ball control: 75.20%, Date: 2025-03-05, Aerial: 75.20%,  2025-03-05\n"+
//                "UserName: geffery2, StartingLevel: Beginner, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: WEEKLY( 4 days ), Duration: 40 minutes, Shooting: 42.00% 2025-03-05, Stamina: 85.00% 2025-03-05"
//        );
//        HashMap<String, String> result = Data.getUserDatahashMap(file, "user1");
//        assertEquals(result.get("UserName"), "user1");
//        assertEquals(result.get("StartingLevel"), "Advanced");
//        assertEquals(result.get("GoalLevel"), "N/A");
//        assertEquals(result.get("WorkoutPlan"), "Defending");
//        assertEquals(result.get("WorkoutFrequency"), "DAILY");
//        assertEquals(result.get("Duration"), "25 minutes");
//        assertEquals(result.get("Passing"), "72.80% 2025-03-05");
//        assertEquals(result.get("Ball control"), "75.20%");
//        assertEquals(result.get("Date"), "2025-03-05");
//        assertEquals(result.get("Aerial"), "75.20%");
//
//
//
//
//    }
//    @Test
//    void testGetUserDirect1() throws IOException {
//        String file = testFile("username: geffery, email: geffery@Gmail.com, age: 19, country: Canada\n" +
//                "username: geff, email: geff@Gmail.com, age: 20, country: USA\n"
//        );
//        assertEquals( "geffery", Data.getUserDirect(file,"geffery", "username"));
//        assertEquals("geffery@Gmail.com", Data.getUserDirect(file,"geffery", "email"));
//        assertEquals("19", Data.getUserDirect(file,"geffery", "age"));
//        assertEquals("Canada", Data.getUserDirect(file,"geffery", "country"));
//        assertEquals("USA", Data.getUserDirect(file,"geff", "country"));
//        assertEquals("geff", Data.getUserDirect(file,"geff", "username"));
//        assertEquals("geff@Gmail.com", Data.getUserDirect(file,"geff", "email"));
//        assertEquals("20", Data.getUserDirect(file,"geff", "age"));
//    }
//    @Test
//    void testSplitStringBySeparator() {
//        String input1 = "username: user1,age: 25,country: Canada";
//        String[] result = Data.splitStringBySeparator(input1, ",");
//        String[] expected = {"username: user1", "age: 25", "country: Canada"};
//        assertArrayEquals(expected, result);
//
//    }
//    @Test
//    void testSplitStringBySeparator_withSpace() {
//        String input1 = "username: user1, age: 25, country: Canada";
//        String[] result = Data.splitStringBySeparator(input1, ",");
//        String[] expected = {"username: user1", " age: 25", " country: Canada"};
//        assertArrayEquals(expected, result);
//    }
//    @Test
//    void testGetSkillAreas(){
//        HashMap<String, String[]> SkillAreas = Data.getSkillAreas();
//        assertNotNull(SkillAreas);
//        assertTrue(SkillAreas.containsKey("Attacking"));
//        assertTrue(SkillAreas.containsKey("Defending"));
//        assertTrue(SkillAreas.containsKey("Goal keeping"));
//        assertArrayEquals(new String[]{"Stamina", "Speed", "Shooting","Aerial","Ball control","Dribbling","Passing" },
//                SkillAreas.get("Attacking"));
//
//
//
//        assertArrayEquals(new String[]{"Agility", "Speed", "Crossing","Aerial","Ball control","Tackling","Passing"  }, SkillAreas.get("Defending"));
//        assertArrayEquals(new String[] {"Agility", "Distribution", "Crossing","Diving","Ball control","Reflex","Passing" }, SkillAreas.get("Goal keeping"));
//    }
//    @Test
//    void testFormatTrainingData(){
//        String data = Data.formatTrainingData("username1","Beginner","Advanced","Attacking", "weekly", 30 );
//        String expecteddataoutput = "UserName: username1, StartingLevel: Beginner, GoalLevel: Advanced, WorkoutPlan: Attacking, WorkoutFrequency: weekly, Duration: 30 minutes";
//        assertEquals(expecteddataoutput, data, "Formatted data should match expected values.");
//    }
    // tests for workout.java
      @Test
     void testSetExcerciseDuration()  {
          int totalDuration = 20;// initial duration the user chooses when signing up
          int Duration = 10; // duration the user has completed the exercise for
          Frequency frequency = Frequency.DAILY;// frequency = daily
          Skills skills = Skills.DRIBBLING; // skill = dribbling
          Workout workout = new Workout(totalDuration, skills, frequency);// Constructs a new Workout instance based on skill, duration, and frequency.
          String exerciseName = skills.getExercises()[0];// pick first exercise
          workout.setExerciseDuration(exerciseName, Duration);
          double actual = workout.calculateExerciseDuration(exerciseName);// calculate exercise duration for workout
          double expected = (double)Duration / totalDuration; // calculating expected
          assertEquals(expected, actual); // assert

      }
      @Test
      void testCalculateExerciseProgress(){
       int duration = 20;// initial duration the user chooses when signing up
       Frequency frequency = Frequency.WEEKLY; // frequency = weekly
       Skills skills = Skills.SHOOTING; // exercise = shooting
       Workout workout = new Workout(duration, skills, frequency); // Constructs a new Workout instance based on skill, duration, and frequency.
       String[] exercises = skills.getExercises();//  get exercises for shooting
       workout.setExerciseDuration(exercises[0], 10);// first exercise, duration = 10
       workout.setExerciseDuration(exercises[1], 15);// second exercise, duration = 15
       workout.setExerciseDuration(exercises[2], 5);// third exercise, duration = 5
       workout.updateWorkoutProgress();// update the workout progress for shooting workout
         // (// indirectly test calculateExerciseProgress() by using updateWorkoutProgress because UWP calls calculateExerciseProgress)
       double actual = workout.getWorkoutProgress();
       double expected = ((10.0/duration)+(15.0/duration)+(5.0/duration))/exercises.length/ frequency.getDays();// calculate expected
       assertEquals(expected, actual);// assert
      }
      // test for WorkOutPlan.java

    /**
     * concrete subclass of the abstract WorkOutPlan class
     * used for testing only. implements all necessary abstract methods with empth bodies since they
     * aren't needed for getCoreEffect() tests
     */
    class Testplan extends WorkOutPlan{
           public Testplan(String position, String skilllevel, String goallevel, String duration, String frequency) {
               super(position,skilllevel,goallevel,duration,frequency);
           }

        @Override
        public void logWorkout() {};// implementation for abstract method
        @Override
        public void generateReport() {}// implementation for abstract method

    }

    @Test
    // test to make sure CoreEffect for attacking returns Finesse
    void testGetCoreEffect_Attacking() {
        WorkOutPlan plan = new Testplan("Attacking","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals("Finesse", plan.getCoreEffect());
    }
    @Test
    // test to make sure core  effect for Defending returns Strength
    void testGetCoreEffect_Defending() {
        WorkOutPlan plan = new Testplan("Defending","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals("Strength", plan.getCoreEffect());
    }
    @Test
    // test to make sure core effect for defending returns Dexterity
    void testGetCoreEffect_Goalkeeping() {
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals("Dexterity", plan.getCoreEffect());
    }
    @Test
    // get duration parses string to int so test to make sure it is doing so correctly
    void testGetDuration(){
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","30 minutes", "DAILY");
         assertEquals(30, plan.getDuration());

    }
    @Test
    // test to make sure fundamental logic of getDuratipn works
    void testGetDurationWithSpace(){
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","3 0 minutes", "DAILY");
        assertEquals(3, plan.getDuration());

    }
    @Test
    // test frequency enum String
    void testGetFrequency(){
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","30 minutes", "DAILY");
       assertEquals(Frequency.DAILY, plan.getFrequency());
    }
    @Test
    // test for Weekly defaults to 7 days
    void testGetFrequencydefault(){
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","30 minutes", "WEEKLY");
         assertEquals(7, plan.getFrequency().getDays());
    }
    @Test
    // indirect test for ResolvePosition(Attacking), getposition returns userPositionData which == resolvePosition(position)
    void testResolvePosition_Attacking(){
        WorkOutPlan plan = new Testplan("Attacking","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals(PlayerPositions.ATTACKING,plan.getPosition());

    }
    @Test
        // indirect test for ResolvePosition(Defending), getposition returns userPositionData which == resolvePosition(position)
    void testResolvePosition_Defending(){
        WorkOutPlan plan = new Testplan("Defending","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals(PlayerPositions.DEFENDING,plan.getPosition());
    }
    @Test
    // // indirect test for ResolvePosition(Goalkeeping), getposition returns userPositionData which == resolvePosition(position)
    void testResolvePosition_Goalkeeping(){
        WorkOutPlan plan = new Testplan("Goalkeeping","Beginner","Advanced","30 minutes", "DAILY");
        assertEquals(PlayerPositions.GOALKEEPING,plan.getPosition());
    }
    // tests for Frequency.java

        @Test
        // test to make sure total amount of frequencies match
        void testGetFrequencyNames(){
            String[] actualNames = Frequency.getFrequencyNames();
            assertEquals(Frequency.values().length, actualNames.length);
        }
    @Test
        // test to make sure getFrequencyNames() returns an arrau with all enum names defined in frequency
    void testGetFrequencyNames2(){
        String[] actualNames = Frequency.getFrequencyNames();
        for (int i = 0; i < actualNames.length; i++) {
            assertEquals(Frequency.values()[i].name(), actualNames[i]);
        }

    }
    // tests for PlayerPositions>java

    @Test
    // test to ensure skillNames() returns correct skill names for ATTACKING
    void testSkillNames_Attacking() {
        String[] actual = PlayerPositions.skillNames("ATTACKING");
        String[] expected = {
                "STAMINA", "SPEED", "SHOOTING", "AERIAL",
                "BALL_CONTROL", "DRIBBLING", "PASSING"};
        assertArrayEquals(expected, actual);
    }
    @Test
    // // test to ensure skillNames() returns correct skill names for DEFENDING
    void testSkillNames_Defending() {
        String[] actual = PlayerPositions.skillNames("DEFENDING");
        String[] expected = {
                "AGILITY", "SPEED", "CROSSING", "AERIAL",
                "BALL_CONTROL", "TACKLING", "PASSING"};
       assertArrayEquals(expected, actual);
    }
    @Test
        // test to ensure skillNames() returns correct skill names for GOALKEEPING
    void testSkillNames_Goalkeeping() {
        String[] actual = PlayerPositions.skillNames("GOALKEEPING");

        String[] expected = {
                "AGILITY", "DISTRIBUTION", "CROSSING", "DIVING",
                "BALL_CONTROL", "REFLEX", "PASSING"};
        assertArrayEquals(expected, actual);
    }
    @Test
    // test to ensure positionNames returns all valid position enums
    void testPositionNames() {
        String[] actual = PlayerPositions.positionNames();
        String[] expected = {"ATTACKING", "DEFENDING", "GOALKEEPING"};
        assertArrayEquals(expected, actual);
    }












}
