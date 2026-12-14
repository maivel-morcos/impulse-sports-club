package sportsclub.gui;

import javafx.application.Application;

/**
 * Starts the GUI. A separate launcher class (one that does not extend {@code Application})
 * lets the app run from an IDE when JavaFX is only on the class path.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(ImpulseApp.class, args);
    }
}
