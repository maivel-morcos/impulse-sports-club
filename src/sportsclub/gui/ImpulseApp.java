package sportsclub.gui;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sportsclub.model.Member;
import sportsclub.service.DataSeeder;
import sportsclub.service.SportsClub;

/**
 * The JavaFX application of Impulse Sports Club.
 *
 * Stage = the window, Scene = what is inside the window.
 * We use one Scene and only change its root (the page that is shown):
 *     scene.setRoot(new HomePage(app));
 */
public class ImpulseApp extends Application {

    private SportsClub club;      // all the data: activities, members, coaches, payments
    private Member member;        // the member who signed in (null before signing in)
    private Scene scene;

    @Override
    public void start(Stage stage) {
        Theme.loadFonts();
        club = createClub();

        scene = new Scene(new WelcomePage(this), 1280, 820);

        stage.setTitle("Impulse Sports Club");
        stage.getIcons().add(Theme.logoImage());
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.show();
    }

    /** Shows another page in the window. */
    public void showPage(Parent page) {
        scene.setRoot(page);
    }

    /** Signs out and goes back to the welcome page. */
    public void signOut() {
        member = null;
        showPage(new WelcomePage(this));
    }

    public SportsClub getClub() {
        return club;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    /** Creates the club with the sample coaches, activities, members and bookings. */
    private SportsClub createClub() {
        try {
            SportsClub sampleClub = DataSeeder.createSampleClub();
            DataSeeder.addSampleRegistrations(sampleClub);
            return sampleClub;
        } catch (Exception e) {
            System.out.println("Could not load the sample data: " + e.getMessage());
            return new SportsClub("Impulse Sports Club");
        }
    }
}
