package workout;

import data.*;

import java.util.HashMap;

public class Workout {
    // duration of exercises
    private final int duration;
    // data.Skills skill enum
    private final Skills skill;
    // data.Frequency frequency enum
    private final Frequency frequency;
    // hashmaps of exercises and their completion percentage
    private final HashMap<String,Integer> exercises = new HashMap<>();
    // cumulative progress for particular skill
    private double workoutProgress;
    Workout(int duration, Skills skill, Frequency frequency) {
        this.duration = duration;
        this.skill = skill;
        this.frequency = frequency;
        initializeExercises(); // assign exercises hashmap
    }

    // has reps of exercises
    private void initializeExercises() {
        for(String exercise : skill.getExercises()) {
            exercises.put(exercise, 0);
        }
    }

    public void setExerciseDuration(String exercise, int duration) {
        exercises.put(exercise, duration);
    }

    // has way to track progress of those reps
    public double calculateExerciseDuration(String exercise) {
        int duration = exercises.get(exercise);
        return (double) duration / this.duration;
    }

    private double calculateExercisesProgress() {
        double cummulativeProgress = 0;
        for (int index = 0; index < exercises.size(); index++) {
            String ex = exercises.keySet().toArray(new String[0])[index];
            cummulativeProgress += calculateExerciseDuration(ex);
        }
        return cummulativeProgress/exercises.size();
    }

    public void updateWorkoutProgress() {
        this.workoutProgress+=calculateExercisesProgress()/this.frequency.getDays();
    }

    public double getWorkoutProgress() {
        return workoutProgress;
    }

    public void printWorkoutExercises(int n) {
        String exerciseFormat = String.format("""
                %s training [%s development] any %d/5
                --------------------------------------------------
                """,skill.name(),skill.getEffects(),n);
        for(String ex : exercises.keySet()) {
            String exercise = String.format("[-] %s\n",ex);
            exerciseFormat = exerciseFormat.concat(exercise);
        }
        System.out.println(exerciseFormat);
    }

    @Override
    public String toString() {
        return String.format("%s: %.2f%%", this.skill.name(),this.workoutProgress);
    }
}
