package com.cse.sportsclub.model;

import java.io.Serializable;

/** Credentials of someone allowed to open the application. */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String username;
    private final String passwordHash;
    private final String displayName;
    private final Role role;

    public User(String username, String passwordHash, String displayName, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public String toString() {
        return displayName + " (" + role + ")";
    }
}
