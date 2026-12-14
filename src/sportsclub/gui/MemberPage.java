package sportsclub.gui;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.MemberNotEligibleException;
import sportsclub.model.Member;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentStatus;
import sportsclub.schedule.Schedule;
import sportsclub.service.SportsClub;

/**
 * The parent class of every page the member sees after signing in.
 *
 *   BorderPane
 *    |- left   : the dark green sidebar (logo, member name, page buttons, sign out)
 *    |- center : title, subtitle, a message and the "content" of the page
 *
 * Each page (HomePage, ActivitiesPage, ...) extends this class and adds its own
 * boxes to "content". To show fresh data after a change, we simply create the page again.
 */
public class MemberPage extends BorderPane {

    protected ImpulseApp app;
    protected SportsClub club;
    protected Member member;
    protected VBox content = new VBox(20);      // the page adds its boxes here

    private Label message = new Label();
    private ScrollPane scrollPane;

    public MemberPage(ImpulseApp app, String title, String subtitle) {
        this.app = app;
        this.club = app.getClub();
        this.member = app.getMember();
        setStyle(Theme.PAGE);

        // the message is hidden until showMessage(...) or showError(...) is called
        message.setWrapText(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.setVisible(false);
        message.setManaged(false);

        VBox page = new VBox(6,
                Theme.label(title, Theme.TITLE),
                Theme.label(subtitle, Theme.SUBTITLE),
                message,
                content);
        VBox.setMargin(message, new Insets(12, 0, 0, 0));
        VBox.setMargin(content, new Insets(16, 0, 0, 0));
        page.setPadding(new Insets(30, 36, 36, 36));

        // the page can scroll when it is longer than the window
        scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(Theme.SCROLL);

        setLeft(createSidebar(title));
        setCenter(scrollPane);
    }

    /** Shows a green message at the top of the page. */
    public void showMessage(String text) {
        message.setText(text);
        message.setStyle(Theme.MESSAGE_OK);
        message.setVisible(true);
        message.setManaged(true);
        scrollPane.setVvalue(0);                 // scroll to the top so the message is seen
    }

    /** Shows a red error message at the top of the page. */
    public void showError(String text) {
        showMessage(text);
        message.setStyle(Theme.MESSAGE_ERROR);
    }

    // =====================================================================
    // The sidebar
    // =====================================================================

    private VBox createSidebar(String currentPage) {
        // the member who signed in
        Label name = Theme.label(member.getName(), "-fx-text-fill: " + Theme.PAPER + "; -fx-font-weight: 800;");
        Label info = Theme.label("#" + member.getId() + "  ·  " + Theme.pretty(member.getMembershipType().name())
                + " plan", "-fx-text-fill: #AEB8B0; -fx-font-size: 12px;");
        VBox memberBox = new VBox(2, name, info);
        memberBox.setStyle("-fx-background-color: #1B3A2F; -fx-background-radius: 14; -fx-padding: 12 14;");

        // one button for each page
        Button home = navButton("Home", currentPage);
        Button activities = navButton("Activities", currentPage);
        Button myActivities = navButton("My activities", currentPage);
        Button timetable = navButton("Timetable", currentPage);
        Button payments = navButton("Payments", currentPage);
        Button coaches = navButton("Our coaches", currentPage);
        Button profile = navButton("My profile", currentPage);

        home.setOnAction(e -> app.showPage(new HomePage(app)));
        activities.setOnAction(e -> app.showPage(new ActivitiesPage(app)));
        myActivities.setOnAction(e -> app.showPage(new MyActivitiesPage(app)));
        timetable.setOnAction(e -> app.showPage(new TimetablePage(app)));
        payments.setOnAction(e -> app.showPage(new PaymentsPage(app)));
        coaches.setOnAction(e -> app.showPage(new CoachesPage(app)));
        profile.setOnAction(e -> app.showPage(new ProfilePage(app)));

        // empty space that pushes the sign-out button to the bottom
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        Button signOut = new Button("Sign out");
        String signOutStyle = "-fx-background-color: transparent; -fx-border-color: #5C6E66; "
                + "-fx-border-radius: 999; -fx-text-fill: " + Theme.PAPER + "; -fx-font-weight: 800; "
                + "-fx-padding: 10 22; -fx-cursor: hand;";
        signOut.setStyle(signOutStyle);
        signOut.setMaxWidth(Double.MAX_VALUE);
        signOut.setOnAction(e -> app.signOut());

        VBox logoBox = new VBox(Theme.logo(130));
        logoBox.setAlignment(Pos.CENTER);

        VBox sidebar = new VBox(6, logoBox, memberBox, home, activities, myActivities, timetable,
                payments, coaches, profile, space, signOut);
        sidebar.setStyle(Theme.SIDEBAR);
        sidebar.setPadding(new Insets(22, 16, 20, 16));
        sidebar.setPrefWidth(250);
        return sidebar;
    }

    /** A sidebar button. The button of the page we are on is lime. */
    private Button navButton(String text, String currentPage) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        if (text.equals(currentPage)) {
            button.setStyle(Theme.NAV_BUTTON_ACTIVE);
        } else {
            button.setStyle(Theme.NAV_BUTTON);
            button.setOnMouseEntered(e -> button.setStyle(Theme.NAV_BUTTON_HOVER));
            button.setOnMouseExited(e -> button.setStyle(Theme.NAV_BUTTON));
        }
        return button;
    }

    // =====================================================================
    // Things that several pages need
    // =====================================================================

    /** Reserves a place for the member. Used by the Home page and the Activities page. */
    protected void reserve(SportsActivity activity) {
        try {
            Payment bill = club.registerMemberToActivity(member.getId(), activity.getSportId());
            PaymentsPage page = new PaymentsPage(app);
            page.showMessage("Your place in " + activity.getSportName() + " is reserved! Your first bill ("
                    + Theme.money(bill.getAmount()) + ") is below - press \"Pay now\" when you are ready.");
            app.showPage(page);
        } catch (EntityNotFoundException e) {
            showError(e.getMessage());
        } catch (MemberNotEligibleException e) {
            showError("You can't reserve right now: " + e.getMessage());
        } catch (DuplicateEntityException e) {
            showError(e.getMessage());
        } catch (ActivityFullException e) {
            showError(e.getMessage());
        }
    }

    /** A white box with a coloured line, a title and a big value (used on Home and Payments). */
    protected VBox numberBox(String title, String value, String color) {
        Region colorLine = new Region();
        colorLine.setPrefSize(40, 6);
        colorLine.setMaxWidth(40);
        colorLine.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");

        VBox box = Theme.card(colorLine,
                Theme.label(title, "-fx-font-size: 14px; -fx-font-weight: 700; -fx-text-fill: " + Theme.MUTED + ";"),
                Theme.label(value, Theme.BIG_NUMBER));
        box.setPrefWidth(220);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    /** All bills of the signed-in member. */
    protected List<Payment> myPayments() {
        List<Payment> result = new ArrayList<>();
        for (Payment p : club.getPayments()) {
            if (p.getMember().equals(member)) {
                result.add(p);
            }
        }
        return result;
    }

    /** The total of the bills that are not paid yet. */
    protected double amountDue() {
        double total = 0;
        for (Payment p : myPayments()) {
            if (p.getStatus() == PaymentStatus.PENDING) {
                total += p.getAmount();
            }
        }
        return total;
    }

    /**
     * What this member pays per month for an activity (with the plan discount).
     * We create a Payment only to calculate the price; it is not saved in the club.
     */
    protected double myPriceFor(SportsActivity activity) {
        Payment preview = new Payment(1, member, activity);
        return preview.calculateFee();
    }

    /** The member's weekly sessions, sorted by day and time. */
    protected List<Schedule> mySessions() {
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : club.getWeeklySchedule()) {     // already sorted with the generic sort
            if (member.isRegisteredIn(s.getActivity())) {
                result.add(s);
            }
        }
        return result;
    }

    /** "Monday  18:00 - 19:00  ·  Main pool" */
    protected String sessionText(Schedule s) {
        return Theme.pretty(s.getDay().name()) + "  " + s.getStartTime() + " - " + s.getEndTime()
                + "  ·  " + s.getLocation();
    }

    /** The text of a receipt. */
    protected String receiptText(Payment p) {
        String method = p.getMethod() == null ? "-" : Theme.pretty(p.getMethod().name());
        String paidAt = p.getPaidAt() == null ? "-" : p.getPaidAt().toLocalDate().toString();
        return "Receipt IMP-" + member.getId() + "-" + p.getPaymentId()
                + "   |   " + p.getActivity().getSportName()
                + "   |   " + Theme.money(p.getAmount())
                + "   |   Status: " + p.getStatus()
                + "   |   Method: " + method
                + "   |   Issued: " + p.getIssueDate()
                + "   |   Paid: " + paidAt;
    }
}
