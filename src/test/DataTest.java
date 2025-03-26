package test;

import static org.junit.jupiter.api.Assertions.*;
import data.*;
import org.junit.jupiter.api.*;
import java.io.*;
import org.junit.jupiter.api.Test;
import workout.*;
import user.*;
import menu.*;

public class DataTest {

    File testFile;

   @BeforeEach
   void setUp() throws IOException {
       testFile = new File("src/test/test_users.txt");
       testFile.delete(); // Deletes the file if it already exists
        testFile.createNewFile(); // Creates a new empty file for the Test
    }

      @Test
     void testSetExcerciseDuration()  {
          int totalDuration = 20;// initial duration the user chooses when signing up
          int Duration = 10; // duration the user has completed the exercise for
          Frequency frequency = Frequency.DAILY;// frequency = daily
          Skills skills = Skills.DRIBBLING; // skill = dribbling
          Workout workout = new Workout(totalDuration, skills, frequency);// Constructs a new Workout instance based on skill, duration, and frequency.
          String exerciseName = skills.getExercises()[0];// pick first exercise
          workout.setExerciseDuration(exerciseName, Duration);

          double actual = workout.calculateExerciseDuration(exerciseName);
          double expected = (double)Duration / totalDuration;

          assertEquals(expected, actual);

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
        public void logWorkout(String userFile) {};// implementation for abstract method
        @Override
        public void generateReport(String userFile) {}// implementation for abstract method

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
