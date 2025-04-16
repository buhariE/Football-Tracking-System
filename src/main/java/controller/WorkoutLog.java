package controller;
import javafx.beans.property.SimpleStringProperty;

public class WorkoutLog {
    private final SimpleStringProperty skill;
    private final SimpleStringProperty date;
    private final SimpleStringProperty percentage;

    public WorkoutLog(String skill, String date, String percentage) {
        this.skill = new SimpleStringProperty(skill);
        this.date =  new SimpleStringProperty(date);
        this.percentage =  new SimpleStringProperty(percentage);
    }
    public String getSkill() {
        return skill.get();
    }
    public String getDate() {
        return date.get();
    }
    public String getPercentage() {
        return percentage.get();
    }

}
