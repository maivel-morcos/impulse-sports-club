package sportsclub.exceptions;

/**
 * Thrown when a member, coach, activity, schedule or payment ID does not exist.
 */
public class EntityNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntityNotFoundException(String message) {
        super(message);
    }
}
