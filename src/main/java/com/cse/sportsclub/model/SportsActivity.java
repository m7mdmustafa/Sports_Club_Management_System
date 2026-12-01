package com.cse.sportsclub.model;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Objects;

/**
 * Abstract superclass of every sport offered by the club.
 *
 * <p>It is the "bold object" named in the project statement: the collection of
 * activities is always ordered through the generic sort method
 * ({@link com.cse.sportsclub.service.ActivitySorter}), which relies on this
 * class implementing {@link Comparable}.</p>
 */
public abstract class SportsActivity implements Comparable<SportsActivity>, Reportable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String activityId;
    private String name;
    private double baseMonthlyFee;
    private int capacity;
    private String room;
    private Coach coach;

    protected SportsActivity(String activityId, String name, double baseMonthlyFee,
                             int capacity, String room, Coach coach) {
        this.activityId = Objects.requireNonNull(activityId, "activityId must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.baseMonthlyFee = baseMonthlyFee;
        this.capacity = capacity;
        this.room = room;
        this.coach = coach;
    }

    public String getActivityId() {
        return activityId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBaseMonthlyFee() {
        return baseMonthlyFee;
    }

    public void setBaseMonthlyFee(double baseMonthlyFee) {
        this.baseMonthlyFee = baseMonthlyFee;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    /** Category badge shown in the UI, supplied by every subclass. */
    public abstract String getCategory();

    /**
     * Price a member actually pays per month. Each subclass applies its own
     * pricing rule - the textbook example of polymorphism.
     */
    public abstract double calculateMonthlyFee();

    /** Extra one-line description used in the activity details panel. */
    public abstract String describe();

    @Override
    public int compareTo(SportsActivity other) {
        int byName = name.compareToIgnoreCase(other.name);
        return byName != 0 ? byName : activityId.compareTo(other.activityId);
    }

    /** Ordering used by the "Fee" sort option in the UI. */
    public static Comparator<SportsActivity> byFee() {
        return Comparator.comparingDouble(SportsActivity::calculateMonthlyFee)
                .thenComparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER);
    }

    /** Ordering used by the "Capacity" sort option in the UI. */
    public static Comparator<SportsActivity> byCapacity() {
        return Comparator.comparingInt(SportsActivity::getCapacity)
                .thenComparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER);
    }

    /** Ordering used by the "Coach" sort option in the UI. */
    public static Comparator<SportsActivity> byCoachName() {
        return Comparator.comparing(
                (SportsActivity a) -> a.coach == null ? "" : a.coach.getFullName(),
                String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    public String getDisplayName() {
        return name + " (" + activityId + ")";
    }

    @Override
    public String reportLine() {
        return String.format("%-8s %-24s %-10s %-10s %8.2f %6d %-14s",
                activityId,
                name,
                getCategory(),
                coach == null ? "-" : coach.getFullName(),
                calculateMonthlyFee(),
                capacity,
                room);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SportsActivity)) {
            return false;
        }
        return activityId.equals(((SportsActivity) other).activityId);
    }

    @Override
    public int hashCode() {
        return activityId.hashCode();
    }
}
