package sportsclub.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.PaymentException;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentStatus;
import sportsclub.schedule.Schedule;

/** The activities the member reserved: sessions, this month's bill, pay and cancel. */
public class MyActivitiesPage extends MemberPage {

    public MyActivitiesPage(ImpulseApp app) {
        super(app, "My activities", "Everything you have reserved");

        if (member.getRegisteredActivities().isEmpty()) {
            content.getChildren().add(Theme.card(Theme.label("No reservations yet", Theme.SECTION),
                    Theme.label("Open the Activities page and reserve your first place.", Theme.GREY)));
        }
        for (SportsActivity a : member.getRegisteredActivities()) {
            content.getChildren().add(createRow(a));
        }
    }

    private HBox createRow(SportsActivity a) {
        // left: sport, name and coach
        String coachName = a.getCoach() == null ? "Coach to be announced" : "Coach " + a.getCoach().getName();
        VBox left = new VBox(6,
                Theme.sportLabel(Theme.pretty(a.getSportType().name()), a.getSportType()),
                Theme.label(a.getSportName(), Theme.CARD_TITLE),
                Theme.label(coachName, Theme.GREY));
        left.setPrefWidth(260);

        // middle: weekly sessions
        VBox times = new VBox(4, Theme.label("Weekly sessions", Theme.FORM_LABEL));
        for (Schedule s : club.getSchedulesForActivity(a.getSportId())) {
            times.getChildren().add(Theme.label(sessionText(s), Theme.TEXT));
        }
        HBox.setHgrow(times, Priority.ALWAYS);

        // right: the latest bill of this activity and the buttons
        VBox bill = new VBox(6, Theme.label("This month", Theme.FORM_LABEL));
        bill.setMinWidth(150);
        VBox buttons = new VBox(8);

        Payment latest = null;
        for (Payment p : myPayments()) {
            if (p.getActivity().equals(a)) {
                latest = p;
            }
        }
        if (latest != null) {
            bill.getChildren().addAll(Theme.label(Theme.money(latest.getAmount()), Theme.BOLD),
                    PaymentsPage.statusBadge(latest));
            if (latest.getStatus() == PaymentStatus.PENDING) {
                Payment toPay = latest;                // a lambda needs a variable that does not change
                Button payButton = Theme.button("Pay now");
                payButton.setMaxWidth(Double.MAX_VALUE);
                payButton.setOnAction(e -> app.showPage(new PayPage(app, toPay)));
                buttons.getChildren().add(payButton);
            }
        }

        Button cancelButton = Theme.redButton("Cancel reservation");
        cancelButton.setOnAction(e -> cancelReservation(a));
        buttons.getChildren().add(cancelButton);

        HBox row = new HBox(24, left, times, bill, buttons);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(Theme.CARD + " -fx-padding: 20 22;");
        return row;
    }

    /** Cancels the member's place. Unpaid bills are cancelled; paid bills are not refunded. */
    private void cancelReservation(SportsActivity a) {
        try {
            club.unregisterMemberFromActivity(member.getId(), a.getSportId());
            MyActivitiesPage page = new MyActivitiesPage(app);
            page.showMessage("Your place in " + a.getSportName() + " was cancelled. "
                    + "Its unpaid bills were cancelled too.");
            app.showPage(page);
        } catch (EntityNotFoundException e) {
            showError(e.getMessage());
        } catch (PaymentException e) {
            showError(e.getMessage());
        }
    }
}
