package com.cse.sportsclub.model;

/** A group fitness class; the number of weekly sessions drives a 20% surcharge. */
public class FitnessClass extends SportsActivity {

    private static final long serialVersionUID = 1L;

    private static final double CLASS_SURCHARGE = 1.2;

    private int sessionsPerWeek;
    private String intensity;

    public FitnessClass(String activityId, String name, double baseMonthlyFee, int capacity,
                        String room, Coach coach, int sessionsPerWeek, String intensity) {
        super(activityId, name, baseMonthlyFee, capacity, room, coach);
        this.sessionsPerWeek = sessionsPerWeek;
        this.intensity = intensity;
    }

    public int getSessionsPerWeek() {
        return sessionsPerWeek;
    }

    public void setSessionsPerWeek(int sessionsPerWeek) {
        this.sessionsPerWeek = sessionsPerWeek;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    @Override
    public String getCategory() {
        return "Fitness";
    }

    @Override
    public double calculateMonthlyFee() {
        return Math.round(getBaseMonthlyFee() * CLASS_SURCHARGE * 100.0) / 100.0;
    }

    @Override
    public String describe() {
        return sessionsPerWeek + " classes per week at " + intensity + " intensity.";
    }
}
