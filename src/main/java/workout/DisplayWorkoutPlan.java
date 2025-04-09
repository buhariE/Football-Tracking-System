package workout;

import data.*;


/**
 * DisplayWorkoutPlan is a subclass of WorkOutPlan responsible for generating and displaying a workout routine.
 */
public class DisplayWorkoutPlan extends WorkOutPlan {

    /**
     * Constructor that initializes a workout display plan using all required attributes.
     *
     * @param position    the position of the player
     * @param skillLevel  the user's current skill level
     * @param goalLevel   the user's goal skill level
     * @param duration    duration for each exercise in minutes
     * @param frequency   workout frequency
     */
    public DisplayWorkoutPlan(String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
    }


    /**
     * Displays the full workout plan based on player's position, duration, and frequency.
     */
    public void displayWorkout() {
        int duration = getDuration();
        Frequency frequency = getFrequency();

        // Print header with position, duration, and frequency info
        printHeader(frequency.getDays(), frequency.name(), duration);

        // Display appropriate exercises depending on skill level
        displayWorkoutRatio(getSkillLevel(),duration,frequency);
    }

    /**
     * Selects the correct routine structure based on skill level.
     *
     * @param skillLevel the player's skill level
     * @param duration   the duration of each workout exercise
     * @param frequency  the frequency of workouts
     */
    private void displayWorkoutRatio(String skillLevel,int duration, Frequency frequency) {
        switch (skillLevel) {
            case "BEGINNER":
                beginnerWorkout(duration,frequency);
                break;
            case "INTERMEDIATE":
                intermediateWorkout(duration,frequency);
                break;
            case "ADVANCED":
                advancedWorkout(duration,frequency);
                break;
            default:
                break;
        }
    }

    /**
     * Generates a beginner-level workout routine, factoring in workout frequency and skill effects.
     *
     * @param duration   the workout duration per skill
     * @param frequency  the frequency of workouts
     */
    private void beginnerWorkout(int duration, Frequency frequency) {

        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();

            // Beginner plan logic based on how often they train
            if(frequency.getDays() >= 3) {
                if(coreEffect.equals(skill.getEffects())) {
                    newWorkout.printWorkoutExercises((int)(0.4*5));
                } else {
                    newWorkout.printWorkoutExercises((int)(0.3*5));
                }
            } else {
                newWorkout.printWorkoutExercises(1);
            }
        }

    }

    /**
     * Generates an intermediate-level workout routine, maintaining balance across skills.
     *
     * @param duration   the workout duration per skill
     * @param frequency  the frequency of workouts
     */
    private void intermediateWorkout(int duration, Frequency frequency) {
        // loop through player skills
        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();

            if(frequency.getDays() >= 3) {
                // Balanced sets regardless of whether it’s a core effect
                if(coreEffect.equals(skill.getEffects())) {
                    newWorkout.printWorkoutExercises((int)(0.4*5));
                } else {
                    newWorkout.printWorkoutExercises((int)(0.4*5));
                }
            } else {
                newWorkout.printWorkoutExercises(3);
            }
        }
    }

    /**
     * Generates an advanced-level workout routine, focusing heavily on core effect areas.
     *
     * @param duration   the workout duration per skill
     * @param frequency  the frequency of workouts
     */
    private void advancedWorkout(int duration, Frequency frequency) {
        // loop through player skills
        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();

            if(frequency.getDays() >= 3) {
                // Advanced users get more intense training, especially for core effect areas
                if(coreEffect.equals(skill.getEffects())) {
                    // add more workout sets for core effect areas
                    newWorkout.printWorkoutExercises((int)(0.6*5));
                } else {
                    newWorkout.printWorkoutExercises((int)(0.4*5));
                }
            } else {
                newWorkout.printWorkoutExercises(3);
            }
        }
    }

    /**
     * Displays a styled header section for the workout output including frequency and duration.
     *
     * @param days     number of days between workouts
     * @param freqName name of the frequency
     * @param duration duration of each exercise
     */
    private void printHeader(int days, String freqName, int duration) {
        String frequencyLine;

        // Check if the frequency is DAILY
        if (freqName.equalsIgnoreCase("DAILY")) {
            frequencyLine = "FREQUENCY: DAILY";
        } else {
            frequencyLine = String.format("FREQUENCY: EVERY %d DAY(S) %s", days, freqName);
        }

        // Final title block with conditional frequency line
        String title = String.format("""
            --------------------------------------------------------------
                             POSITION : %s
            --------------------------------------------------------------

            %s
            DURATION: %d MINUTES PER EXERCISE
            """, getPosition(), frequencyLine, duration);

        System.out.println(title);
    }


    @Override
    public void logWorkout(String userFile) {}

    @Override
    public void generateReport(String userFile) {}
}
