package com.cse.sportsclub.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract superclass of every human being managed by the club.
 * It owns the shared state (identifier, name, contact details) and forces each
 * subclass to describe its own role, which is polymorphism in practice.
 */
public abstract class Person implements Serializable, Reportable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String fullName;
    private String email;
    private String phone;

    protected Person(String id, String fullName, String email, String phone) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null");
        this.email = email;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Human readable role, supplied by every subclass. */
    public abstract String getRole();

    @Override
    public String getDisplayName() {
        return fullName + " (" + id + ")";
    }

    @Override
    public String reportLine() {
        return String.format("%-8s %-24s %-30s %-14s", id, fullName, email, phone);
    }

    @Override
    public String toString() {
        return getRole() + " " + id + " - " + fullName;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        return id.equals(((Person) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
