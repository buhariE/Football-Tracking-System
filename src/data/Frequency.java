package data;

public enum Frequency {
    // frequency enum for easily accessing data that are all related to frequency of work-outs
    DAILY(1),
    WEEKLY(7),
    BIWEEKLY(14),
    MONTHLY(30);

    // standard number of days for enums
    private int days;
    Frequency(int days){
        this.days = days;
    }

    /**
     * @param days custom days setter
     */
    // custom days as per the enum type choosen
    public void setDays(int days){
        this.days = days;
    }

    /**
     * @return int days
     */
    // getter for number of days in enum either standard or custom
    public int getDays(){
        return this.days;
    }

    /**
     * @return String array of names of enums
     */
    // instance method to retrieve names of enums
    public static String[] getFrequencyNames(){
        String[] frequencyNames = new String[Frequency.values().length];
        for(int i = 0; i < Frequency.values().length; i++){
            frequencyNames[i] = Frequency.values()[i].name();
        }
        return frequencyNames;
    }
    // prints frequency in string format
    @Override
    public String toString(){
        return String.format("%s ( %d days )", this.name(),getDays());
    }
}
