package com.cse.sportsclub.exception;

/**
 * Root of the application's checked exception hierarchy.
 * Every business rule violation is reported with a specific subclass so that
 * the UI layer can react differently (message wording, highlighting, logging).
 */
public class ClubException extends Exception {

    private static final long serialVersionUID = 1L;

    public ClubException(String message) {
        super(message);
    }

    public ClubException(String message, Throwable cause) {
        super(message, cause);
    }
}
