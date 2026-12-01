package com.cse.sportsclub.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

/** A weekly time slot assigned to an activity. */
public class Schedule implements Serializable, Reportable {

    private static final long serialVersionUID = 1L;

    private final String scheduleId;
    private SportsActivity activity;
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;
    private String room;

    public Schedule(String scheduleId, SportsActivity activity, DayOfWeek day,
                    LocalTime startTime, LocalTime endTime, String room) {
        this.scheduleId = Objects.requireNonNull(scheduleId, "scheduleId must not be null");
        this.activity = activity;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public void setActivity(SportsActivity activity) {
        this.activity = activity;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public void setDay(DayOfWeek day) {
        this.day = day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public double getDurationHours() {
        return Duration.between(startTime, endTime).toMinutes() / 60.0;
    }

    /** True when this slot and the other slot share a room, a day and a time range. */
    public boolean conflictsWith(Schedule other) {
        if (other == null || !Objects.equals(room, other.room) || day != other.day) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    @Override
    public String getDisplayName() {
        return day + " " + startTime + "-" + endTime + " / " + (activity == null ? "?" : activity.getName());
    }

    @Override
    public String reportLine() {
        return String.format("%-8s %-10s %-9s %-9s %-14s %s",
                scheduleId,
                day,
                startTime,
                endTime,
                room,
                activity == null ? "-" : activity.getName());
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
