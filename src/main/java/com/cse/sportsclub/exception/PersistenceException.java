package com.cse.sportsclub.exception;

/** Thrown when the data file can be neither read nor written. */
public class PersistenceException extends ClubException {

    private static final long serialVersionUID = 1L;

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
