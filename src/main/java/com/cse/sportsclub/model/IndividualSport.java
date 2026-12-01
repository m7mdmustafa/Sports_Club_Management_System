package com.cse.sportsclub.model;

/** A one-to-one sport; private coaching carries a 50% surcharge. */
public class IndividualSport extends SportsActivity {

    private static final long serialVersionUID = 1L;

    private static final double PRIVATE_SESSION_SURCHARGE = 1.5;

    private int sessionMinutes;
    private String level;

    public IndividualSport(String activityId, String name, double baseMonthlyFee, int capacity,
                           String room, Coach coach, int sessionMinutes, String level) {
        super(activityId, name, baseMonthlyFee, capacity, room, coach);
        this.sessionMinutes = sessionMinutes;
        this.level = level;
    }

    public int getSessionMinutes() {
        return sessionMinutes;
    }

    public void setSessionMinutes(int sessionMinutes) {
        this.sessionMinutes = sessionMinutes;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String getCategory() {
        return "Individual";
    }

    @Override
    public double calculateMonthlyFee() {
        return Math.round(getBaseMonthlyFee() * PRIVATE_SESSION_SURCHARGE * 100.0) / 100.0;
    }

    @Override
    public String describe() {
        return sessionMinutes + " minute private sessions at " + level + " level.";
    }
}
