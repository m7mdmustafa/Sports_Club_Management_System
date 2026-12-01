package com.cse.sportsclub.model;

/** Access level of a system user. */
public enum Role {
    ADMIN("Administrator"),
    STAFF("Reception Staff");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
