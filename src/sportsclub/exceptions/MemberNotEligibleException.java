package sportsclub.exceptions;

/**
 * Thrown when a member cannot join an activity (e.g. membership suspended).
 */
public class MemberNotEligibleException extends Exception {

    private static final long serialVersionUID = 1L;

    public MemberNotEligibleException(String message) {
        super(message);
    }
}
