package com.cse.sportsclub.model;

import java.time.LocalDate;

/** A club member. */
public class Member extends Person {

    private static final long serialVersionUID = 1L;

    private final LocalDate joinDate;
    private MemberStatus status;
    private String notes;

    public Member(String id, String fullName, String email, String phone,
                  LocalDate joinDate, MemberStatus status) {
        super(id, fullName, email, phone);
        this.joinDate = joinDate == null ? LocalDate.now() : joinDate;
        this.status = status == null ? MemberStatus.ACTIVE : status;
        this.notes = "";
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public String reportLine() {
        return super.reportLine() + String.format(" %-12s %s", status, joinDate);
    }
}
