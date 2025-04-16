package controller;
import javafx.beans.property.SimpleStringProperty;

/**
 * Represents a single workout log entry containing the skill name,
 * the date the workout was logged, and the percentage of completion.
 *
 */
public class WorkoutLog {
    private final SimpleStringProperty skill;
    private final SimpleStringProperty date;
    private final SimpleStringProperty percentage;

    /**
     * contructs a new {@code WorkoutLog} object with the provided details.
     * @param skill the name of the skill (e.g. "Dribbling")
     * @param date the date from when the workout was logged and the current date
     * @param percentage the progress made for this skill in percentage
     */
    public WorkoutLog(String skill, String date, String percentage) {
        this.skill = new SimpleStringProperty(skill);
        this.date =  new SimpleStringProperty(date);
        this.percentage =  new SimpleStringProperty(percentage);
    }

    /**
     * @return the skill name associated with the workout entry
     */
    public String getSkill() {
        return skill.get();
    }

    /**
     * @return the logged date and current date for the workout entry
     */
    public String getDate() {
        return date.get();
    }

    /**
     * @return the progress percentage for this skill
     */
    public String getPercentage() {
        return percentage.get();
    }

}
