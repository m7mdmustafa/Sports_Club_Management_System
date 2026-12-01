package com.cse.sportsclub.model;

import java.time.LocalDate;

/** A coach who delivers one or more sports activities. */
public class Coach extends Person {

    private static final long serialVersionUID = 1L;

    private String specialization;
    private double monthlySalary;
    private final LocalDate hireDate;

    public Coach(String id, String fullName, String email, String phone,
                 String specialization, double monthlySalary, LocalDate hireDate) {
        super(id, fullName, email, phone);
        this.specialization = specialization;
        this.monthlySalary = monthlySalary;
        this.hireDate = hireDate == null ? LocalDate.now() : hireDate;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(double monthlySalary) {
        this.monthlySalary = monthlySalary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    @Override
    public String getRole() {
        return "Coach";
    }

    @Override
    public String reportLine() {
        return super.reportLine() + String.format(" %-18s %10.2f", specialization, monthlySalary);
    }
}
