package sportsclub.exceptions;

/**
 * Thrown when adding an object whose ID already exists, or registering a member twice.
 */
public class DuplicateEntityException extends Exception {

    private static final long serialVersionUID = 1L;

    public DuplicateEntityException(String message) {
        super(message);
    }
}
