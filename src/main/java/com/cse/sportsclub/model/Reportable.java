package com.cse.sportsclub.model;

/**
 * Contract shared by every entity that can be listed in a report.
 * Because both {@link Person} and {@link SportsActivity} implement it, a single
 * loop can print a mixed collection of members, coaches and activities.
 */
public interface Reportable {

    /** Short, human friendly label used in combo boxes and headers. */
    String getDisplayName();

    /** One fixed-width row of text for the text / PDF report. */
    String reportLine();
}
