package sportsclub.exceptions;

/**
 * Thrown when a member tries to join a sports activity that has no free slots.
 */
public class ActivityFullException extends Exception {

    private static final long serialVersionUID = 1L;

    public ActivityFullException(String message) {
        super(message);
    }
}
