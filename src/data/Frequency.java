package data;

/**
 * The Frequency Enum represents the frequency of workout plans.
 */
public enum Frequency {

    DAILY(1),
    WEEKLY(7),
    BIWEEKLY(14),
    MONTHLY(30);

    // Number of days associated with this frequency
    private int days;

    /**
     * Constructs a Frequency enum with the specified number of days.
     *
     * @param days the default number of days for the frequency
     */
    Frequency(int days){
        this.days = days;
    }

    /**
     * Sets a custom number of days for this frequency.
     *
     * @param days the custom number of days to assign
     */
    public void setDays(int days) {
        this.days = days;
    }

    /**
     * Gets the number of days associated with this frequency.
     *
     * @return the number of days (default or customized)
     */
    public int getDays() {
        return this.days;
    }

    /**
     * Retrieves the string names of all defined frequencies.
     *
     * @return an array of enum names
     */
    public static String[] getFrequencyNames(){
        String[] frequencyNames = new String[Frequency.values().length];
        for(int i = 0; i < Frequency.values().length; i++){
            frequencyNames[i] = Frequency.values()[i].name();
        }
        return frequencyNames;
    }

    /**
     * Returns a formatted string representation of the frequency.
     * Includes the frequency name and its associated number of days.
     *
     * @return a string
     */
    @Override
    public String toString(){
        return String.format("%s ( %d days )", this.name(),getDays());
    }
}
