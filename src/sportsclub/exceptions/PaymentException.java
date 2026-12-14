package sportsclub.exceptions;

/**
 * Thrown when a payment operation is not allowed in the payment's current state.
 */
public class PaymentException extends Exception {

    private static final long serialVersionUID = 1L;

    public PaymentException(String message) {
        super(message);
    }
}
