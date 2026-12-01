package com.cse.sportsclub.exception;

/** Thrown when an entity with the same identifier or key already exists. */
public class DuplicateEntityException extends ClubException {

    private static final long serialVersionUID = 1L;

    public DuplicateEntityException(String entity, String key) {
        super(entity + " with identifier \"" + key + "\" already exists.");
    }
}
