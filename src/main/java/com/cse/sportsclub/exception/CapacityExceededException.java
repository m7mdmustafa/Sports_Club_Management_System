package com.cse.sportsclub.exception;

/** Thrown when an activity cannot accept more participants. */
public class CapacityExceededException extends ClubException {

    private static final long serialVersionUID = 1L;

    public CapacityExceededException(String activityName, int capacity) {
        super("Activity \"" + activityName + "\" is full (capacity " + capacity + ").");
    }
}
