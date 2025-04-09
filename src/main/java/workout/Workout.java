package workout;

import data.*;
import java.util.HashMap;

/**
 * The Workout class represents an individual workout plan tied to a specific skill.
 * It tracks exercises, logs duration for each, and calculates workout progress.
 */
public class Workout {
    /**
     * Duration (in minutes) for each exercise session */
    private final int duration;

    /**
     * Skill category associated with this workout
     */
    private final Skills skill;

    /**
     * Frequency of the workout */
    private final Frequency frequency;

    /**
     * A map of exercise names to duration completed in minutes */
    private final HashMap<String,Integer> exercises = new HashMap<>();

    /**
     * Cumulative workout progress as a percentage */
    private double workoutProgress;

    /**
     * Constructs a new Workout instance based on skill, duration, and frequency.
     *
     * @param duration   the total target duration for each exercise
     * @param skill      the skill this workout targets
     * @param frequency  the selected workout frequency
     */
    public Workout(int duration, Skills skill, Frequency frequency) {
        this.duration = duration;
        this.skill = skill;
        this.frequency = frequency;
        initializeExercises(); // Assign all exercises with default value of 0
    }

    /**
     * Initializes the exercises map with the names of all exercises tied to this skill.
     * Each exercise is assigned a default logged duration of 0.
     */
    private void initializeExercises() {
        for(String exercise : skill.getExercises()) {
            exercises.put(exercise, 0);
        }
    }

    /**
     * Sets the duration (in minutes) completed for a specific exercise.
     *
     * @param exercise  the name of the exercise
     * @param duration  the number of minutes completed
     */
    public void setExerciseDuration(String exercise, int duration) {
        exercises.put(exercise, duration);
    }

    /**
     * Calculates the percentage of completion for a specific exercise.
     *
     * @param exercise the exercise name
     * @return the completion percentage
     */
    public double calculateExerciseDuration(String exercise) {
        int duration = exercises.get(exercise);
        return ((double) duration / this.duration)*100;
    }


    /**
     * Calculates the total duration of all exercises in hours.
     *
     * The durations of individual exercises are stored in minutes, so the method
     * sums up all durations and converts them to hours.
     *
     * @return The total duration of all exercises in hours.
     */
    public double getTotalDurationHrs() {
        double totalDuration = 0;

        // Iterate through all exercises and sum up their durations (in minutes)
        for (String exercise : exercises.keySet()) {
            totalDuration += exercises.get(exercise);
        }

        // Convert the total duration from minutes to hours
        return totalDuration / 60.0;
    }

    /**
     * Calculates the average completion percentage across all exercises for the current skill.
     *
     * @return average percentage
     */
    public double calculateSkillProgress() {
        double cumulativeProgress = 0;

        // Efficiently loop over all exercises to calculate total progress
        for (String exercise : exercises.keySet()) {
            cumulativeProgress += calculateExerciseDuration(exercise);
        }

        return  Math.round(cumulativeProgress / exercises.size());
    }

    /**
     * Updates the overall workout progress.
     */
    public void updateWorkoutProgress() {
        this.workoutProgress+= calculateSkillProgress();
    }

    /**
     * Returns the current progress for this workout.
     *
     * @return workout progress as a percentage
     */
    public double getWorkoutProgress() {
        return workoutProgress;
    }

    /**
     * Prints a formatted block showing the selected skill's training recommendation.
     *
     * @param n the recommended number of exercise sets
     */
    public void printWorkoutExercises(int n) {
        String exerciseFormat = String.format("""
                %s TRAINING [%s Development] Recommended: %d/5
                --------------------------------------------------------------
                """,skill.name(),skill.getEffects(),n);
        for(String ex : exercises.keySet()) {
            String exercise = String.format("[-] %s\n",ex);
            exerciseFormat = exerciseFormat.concat(exercise);
        }
        System.out.println(exerciseFormat);
    }

    /**
     * Returns a string representation of the workout with skill name and current progress.
     *
     * @return a formatted string
     */
    @Override
    public String toString() {
        return String.format("%s: %.2f%%", this.skill.name(),getWorkoutProgress());
    }
}
