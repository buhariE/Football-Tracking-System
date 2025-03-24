package workout;

import data.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DisplayWorkoutPlan extends WorkOutPlan {

    public DisplayWorkoutPlan(String position, String skillLevel, String goalLevel, String duration, String frequency) {
        super(position, skillLevel, goalLevel, duration, frequency);
    }


    /**
     * Displays workout plans for player position
     */
    public void displayWorkout() {
        int duration = getDuration();
        Frequency frequency = getFrequency();
        printHeader(frequency.getDays(), frequency.name(), duration);
        printWeek(frequency);
        displayWorkoutRatio(getSkillLevel(),duration,frequency);
    }

    /**
     * @param skillLevel skill level of player
     * @param duration duration of exercises
     * @param frequency frequency of workouts
     */
    private void displayWorkoutRatio(String skillLevel,int duration, Frequency frequency) {
        //do something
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
     * @param duration duration of exercises
     * @param frequency frequency of workouts
     */
    private void beginnerWorkout(int duration, Frequency frequency) {
        // loop through player skills
        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();
            // if workout frequency for player is at least 3 days
            if(frequency.getDays() >= 3) { // medium to hard exercise routine
                // add more workout sets for core effect areas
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
     * @param duration duration of exercises
     * @param frequency frequency of workouts
     */
    private void intermediateWorkout(int duration, Frequency frequency) {
        // loop through player skills
        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();
            // if workout frequency for player is at least 3 days
            if(frequency.getDays() >= 3) { // medium to hard exercise routine
                if(coreEffect.equals(skill.getEffects())) {
                    // balance workout sets for all effect areas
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
     * @param duration duration of exercises
     * @param frequency frequency of workouts
     */
    private void advancedWorkout(int duration, Frequency frequency) {
        // loop through player skills
        for (Skills skill: getPlayerSkills()) {
            Workout newWorkout = new Workout(duration,skill,frequency);
            String coreEffect = getCoreEffect();
            // if workout frequency for player is at least 3 days
            if(frequency.getDays() >= 3) { // medium to hard exercise routine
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
     * @param days int custom days in frequency
     * @param freqName frequency Name
     * @param duration duration of exercises
     */
    private void printHeader(int days,String freqName,int duration) {
        String title = String.format("""
                --------------------------------------------------
                ::::::::::::|Position : %s|::::::::::::::::
                --------------------------------------------------
                Frequency: Every %d day(s) %s,\s
                Duration: %d mins per exercise\s

               """,getPosition(),days,freqName,duration);
        System.out.println(title);
    }

    /**
     * @param frequency enum type frequency
     */
    public void printWeek(Frequency frequency) {
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        if(frequency.name().equals("DAILY")) {
            System.out.println(formattedDate);
        } else {
            LocalDate nextWeek = today.plusDays(7);
            String formattedDate2 = nextWeek.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            System.out.println("Week 1: "+formattedDate+" - "+formattedDate2 );
        }
    }

    @Override
    public void logWorkout() {}

    @Override
    public void generateReport() {}
}
