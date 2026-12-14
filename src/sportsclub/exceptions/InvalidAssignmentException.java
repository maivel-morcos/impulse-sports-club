package sportsclub.exceptions;

/**
 * Thrown when an assignment is not allowed: a coach outside their speciality, a coach over
 * their weekly working hours, or a schedule whose time slot clashes with another session.
 */
public class InvalidAssignmentException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidAssignmentException(String message) {
        super(message);
    }
}
