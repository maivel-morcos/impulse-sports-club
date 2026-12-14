package sportsclub.interfaces;

/**
 * Anything that can describe itself to the user.
 * <p>
 * Implemented by {@code Person}, {@code SportsActivity}, {@code Payment} and {@code Schedule}.
 * {@link #getDetails()} returns the text so a future GUI can show it in a label/table,
 * while {@link #displayInfo()} prints it to the console.
 */
public interface Displayable {

    /** @return a human-readable, multi-line description of this object. */
    String getDetails();

    /** Prints {@link #getDetails()} to standard output. */
    default void displayInfo() {
        System.out.println(getDetails());
    }
}
