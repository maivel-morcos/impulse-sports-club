package sportsclub.gui;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import sportsclub.activity.SportsActivity;
import sportsclub.model.Coach;

/** Meet the coaches. The coaches of the member's own activities are marked. */
public class CoachesPage extends MemberPage {

    public CoachesPage(ImpulseApp app) {
        super(app, "Our coaches", "Experienced coaches for every sport");

        FlowPane cards = new FlowPane(20, 20);
        for (Coach c : club.getCoaches()) {
            cards.getChildren().add(createCard(c));
        }
        content.getChildren().add(cards);
    }

    private VBox createCard(Coach c) {
        // the activities this coach teaches, and whether one of them is mine
        String activities = "";
        boolean myCoach = false;
        for (SportsActivity a : c.getAssignedActivities()) {
            if (!activities.isEmpty()) {
                activities += ", ";
            }
            activities += a.getSportName();
            if (member.isRegisteredIn(a)) {
                myCoach = true;
            }
        }
        if (activities.isEmpty()) {
            activities = "No groups at the moment";
        } else {
            activities = "Coaches: " + activities;
        }

        String privateText;
        if (c.hasPrivateSessions()) {
            privateText = "Offers private 1-to-1 sessions";
        } else {
            privateText = "Group sessions only";
        }

        VBox card = Theme.card(
                Theme.label(c.getName(), Theme.CARD_TITLE),
                Theme.sportLabel(Theme.pretty(c.getSpecialitySport().name()) + " coach", c.getSpecialitySport()),
                Theme.label(c.getYearsOfExperience() + " years of experience", Theme.TEXT),
                Theme.label(privateText, Theme.GREY),
                Theme.label(activities, Theme.SMALL));
        if (myCoach) {
            card.getChildren().add(Theme.darkBadge("YOUR COACH"));
        }
        card.setPrefWidth(300);
        return card;
    }
}
