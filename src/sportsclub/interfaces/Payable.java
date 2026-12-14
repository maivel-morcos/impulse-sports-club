package sportsclub.interfaces;

import sportsclub.exceptions.PaymentException;

/**
 * Contract for anything that can be paid for.
 * Implemented by {@code Payment}.
 */
public interface Payable {

    /** @return the base (list) price before discounts and extras. */
    double getPrice();

    /** @return the final amount to be paid after discounts and extra charges. */
    double calculateFee();

    /**
     * Completes the payment.
     *
     * @throws PaymentException if the payment cannot be processed in its current state
     */
    void processPayment() throws PaymentException;
}
