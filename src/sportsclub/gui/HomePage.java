package sportsclub.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.activity.SportsActivity;
import sportsclub.model.ActivityStatus;
import sportsclub.schedule.Schedule;

/** The Home page: a greeting, four numbers, my sessions and recommended activities. */
public class HomePage extends MemberPage {

    public HomePage(ImpulseApp app) {
        super(app, "Home", "Your training at a glance");

        // ----- a warning if the membership is not active -----
        if (member.getActivityStatus() != ActivityStatus.ACTIVE) {
            showError("Your membership is " + member.getActivityStatus()
                    + ". You can't reserve new activities - please contact the reception.");
        }

        // ----- greeting on a dark green banner -----
        String firstName = member.getName().split(" ")[0];
        Label hello = Theme.label("Hello, " + firstName + "!",
                "-fx-font-size: 38px; -fx-font-weight: 800; -fx-text-fill: " + Theme.PAPER + ";");
        Label sub = Theme.label("You have " + mySessions().size() + " training sessions this week. Keep it up!",
                Theme.LIGHT_TEXT);
        VBox banner = new VBox(10, hello, sub);
        banner.setStyle(Theme.BANNER + " -fx-padding: 30 40;");

        // ----- four boxes with numbers -----
        long discount = Math.round(member.getMembershipType().getDiscountRate() * 100);
        HBox numbers = new HBox(18,
                numberBox("My activities", String.valueOf(member.getRegisteredActivities().size()), Theme.GREEN),
                numberBox("This week", mySessions().size() + " sessions", Theme.OLIVE),
                numberBox("Amount due", Theme.money(amountDue()), Theme.GREEN_DEEP),
                numberBox("Membership (" + discount + "% off)", Theme.pretty(member.getMembershipType().name()),
                        Theme.LIME));

        // ----- my sessions -----
        VBox sessionsCard = Theme.card(Theme.label("Your sessions this week", Theme.SECTION));
        for (Schedule s : mySessions()) {
            Label line = Theme.label(sessionText(s) + "  ·  " + s.getActivity().getSportName(),
                    Theme.ROW + " -fx-padding: 12 16; -fx-text-fill: " + Theme.BODY + ";");
            line.setMaxWidth(Double.MAX_VALUE);
            sessionsCard.getChildren().add(line);
        }
        if (mySessions().isEmpty()) {
            sessionsCard.getChildren().add(Theme.label("No sessions yet - reserve an activity to fill your week.",
                    Theme.GREY));
        }

        // ----- recommended activities (cheapest first, sorted with the generic sort) -----
        VBox suggestionsCard = Theme.card(Theme.label("Recommended for you", Theme.SECTION),
                Theme.label("Activities with free places, cheapest first", Theme.GREY));
        int count = 0;
        for (SportsActivity a : club.getActivitiesSortedByPrice()) {
            if (count < 3 && !member.isRegisteredIn(a) && a.hasAvailableSlots()) {
                suggestionsCard.getChildren().add(createSuggestion(a));
                count++;
            }
        }
        if (count == 0) {
            suggestionsCard.getChildren().add(Theme.label("You've joined everything available!", Theme.GREY));
        }

        sessionsCard.setPrefWidth(500);
        suggestionsCard.setPrefWidth(500);
        HBox.setHgrow(sessionsCard, Priority.ALWAYS);
        HBox.setHgrow(suggestionsCard, Priority.ALWAYS);
        HBox twoCards = new HBox(20, sessionsCard, suggestionsCard);

        content.getChildren().addAll(banner, numbers, twoCards);
    }

    /** One recommended activity with its price and a Reserve button. */
    private HBox createSuggestion(SportsActivity a) {
        Label name = Theme.label(a.getSportName(), Theme.BOLD);
        Label price = Theme.label(Theme.money(myPriceFor(a)) + " / month  ·  " + a.getAvailableSlots()
                + " places left", Theme.GREY);
        VBox info = new VBox(2, name, price);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button reserveButton = Theme.button("Reserve");
        reserveButton.setOnAction(e -> reserve(a));

        HBox row = new HBox(14, info, reserveButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(Theme.ROW + " -fx-padding: 12 16;");
        return row;
    }
}
