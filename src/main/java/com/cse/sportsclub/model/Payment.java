package com.cse.sportsclub.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * An immutable record of money received.
 * Fields are final on purpose: once a receipt is issued it must never change.
 */
public class Payment implements Serializable, Reportable {

    private static final long serialVersionUID = 1L;

    private final String paymentId;
    private final String memberId;
    private final String memberName;
    private final String reference;
    private final double amount;
    private final LocalDate paymentDate;
    private final PaymentMethod method;
    private final String note;

    public Payment(String paymentId, Member member, String reference, double amount,
                   LocalDate paymentDate, PaymentMethod method, String note) {
        this.paymentId = paymentId;
        this.memberId = member.getId();
        this.memberName = member.getFullName();
        this.reference = reference;
        this.amount = amount;
        this.paymentDate = paymentDate == null ? LocalDate.now() : paymentDate;
        this.method = method;
        this.note = note == null ? "" : note;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getReference() {
        return reference;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getNote() {
        return note;
    }

    @Override
    public String getDisplayName() {
        return paymentId + " - " + memberName + " (" + amount + ")";
    }

    @Override
    public String reportLine() {
        return String.format("%-10s %-22s %-12s %10.2f %-12s %-14s %s",
                paymentId, memberName, reference, amount, paymentDate, method, note);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
