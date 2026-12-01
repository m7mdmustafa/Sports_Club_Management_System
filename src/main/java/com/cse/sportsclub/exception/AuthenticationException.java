package com.cse.sportsclub.exception;

/** Thrown when the supplied username / password pair is rejected. */
public class AuthenticationException extends ClubException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
