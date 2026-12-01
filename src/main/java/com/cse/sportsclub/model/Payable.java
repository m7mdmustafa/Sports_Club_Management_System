package com.cse.sportsclub.model;

import com.cse.sportsclub.exception.PaymentException;

/**
 * Anything the club can invoice. Implemented by {@link Enrollment}; a coach
 * contract or a merchandise sale could be added later without touching the
 * payment screen.
 */
public interface Payable {

    /** Amount that must be paid in total. */
    double getTotalDue();

    /** Amount still outstanding. */
    double getBalance();

    /** True when nothing is outstanding. */
    boolean isFullyPaid();

    /**
     * Applies a payment to this item.
     *
     * @throws PaymentException when the amount is not positive or exceeds the balance
     */
    void recordPayment(double amount) throws PaymentException;
}
