package com.cse.sportsclub.exception;

/** Thrown when a lookup by identifier cannot find the requested entity. */
public class EntityNotFoundException extends ClubException {

    private static final long serialVersionUID = 1L;

    public EntityNotFoundException(String entity, String id) {
        super(entity + " \"" + id + "\" was not found.");
    }
}
