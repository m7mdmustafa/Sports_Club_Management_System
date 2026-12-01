package com.cse.sportsclub.model;

import com.cse.sportsclub.exception.PaymentException;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * A member's subscription to one activity for one month.
 * It is the invoice of the club, therefore it implements {@link Payable}.
 */
public class Enrollment implements Payable, Reportable, Serializable {

    private static final long serialVersionUID = 1L;

    private static final double EPSILON = 0.000_001;

    private final String enrollmentId;
    private final Member member;
    private final SportsActivity activity;
    private final LocalDate startDate;

    private EnrollmentStatus status;
    private double amountDue;
    private double amountPaid;

    public Enrollment(String enrollmentId, Member member, SportsActivity activity, LocalDate startDate) {
        this.enrollmentId = enrollmentId;
        this.member = member;
        this.activity = activity;
        this.startDate = startDate == null ? LocalDate.now() : startDate;
        this.status = EnrollmentStatus.ACTIVE;
        this.amountDue = activity.calculateMonthlyFee();
        this.amountPaid = 0.0;
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public Member getMember() {
        return member;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountDue(double amountDue) {
        this.amountDue = amountDue;
    }

    @Override
    public double getTotalDue() {
        return amountDue;
    }

    @Override
    public double getBalance() {
        return Math.max(0.0, amountDue - amountPaid);
    }

    @Override
    public boolean isFullyPaid() {
        return getBalance() <= EPSILON;
    }

    @Override
    public void recordPayment(double amount) throws PaymentException {
        if (amount <= 0) {
            throw new PaymentException("The payment amount must be greater than zero.");
        }
        if (isFullyPaid()) {
            throw new PaymentException("Subscription " + enrollmentId + " is already fully paid.");
        }
        if (amount > getBalance() + EPSILON) {
            throw new PaymentException(String.format(
                    "Amount %.2f exceeds the outstanding balance %.2f.", amount, getBalance()));
        }
        amountPaid += amount;
    }

    public void cancel() {
        status = EnrollmentStatus.CANCELLED;
    }

    @Override
    public String getDisplayName() {
        return enrollmentId + " - " + member.getFullName() + " / " + activity.getName();
    }

    @Override
    public String reportLine() {
        return String.format("%-10s %-22s %-20s %10.2f %10.2f %10.2f %-10s",
                enrollmentId,
                member.getFullName(),
                activity.getName(),
                amountDue,
                amountPaid,
                getBalance(),
                status);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
