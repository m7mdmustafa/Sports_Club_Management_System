package com.cse.sportsclub.exception;

/** Thrown when a payment amount is invalid or exceeds the outstanding balance. */
public class PaymentException extends ClubException {

    private static final long serialVersionUID = 1L;

    public PaymentException(String message) {
        super(message);
    }
}
