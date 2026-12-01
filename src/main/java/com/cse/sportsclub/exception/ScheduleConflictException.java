package com.cse.sportsclub.exception;

/** Thrown when two schedules would run in the same room at overlapping times. */
public class ScheduleConflictException extends ClubException {

    private static final long serialVersionUID = 1L;

    public ScheduleConflictException(String room, String detail) {
        super("Schedule conflict in room \"" + room + "\": " + detail);
    }
}
