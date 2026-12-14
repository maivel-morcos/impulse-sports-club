package sportsclub.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import sportsclub.activity.SportsActivity;
import sportsclub.schedule.Schedule;

/**
 * All activities of the club as cards. The member can choose a sport, sort, and reserve.
 * Sorting uses the generic sort method (GenericSort) through the SportsClub service.
 */
public class ActivitiesPage extends MemberPage {

    private ComboBox<String> sportBox = new ComboBox<>();
    private ComboBox<String> sortBox = new ComboBox<>();
    private FlowPane cards = new FlowPane(20, 20);     // the cards go to the next line when there is no space

    public ActivitiesPage(ImpulseApp app) {
        super(app, "Activities", "Find your sport and reserve your place");

        sportBox.getItems().addAll("All sports", "SWIMMING", "TENNIS", "BASKETBALL", "VOLLEYBALL", "FOOTBALL");
        sportBox.setValue("All sports");
        sportBox.setStyle(Theme.FIELD);

        sortBox.getItems().addAll("Price: low to high", "Price: high to low", "Name (A-Z)", "Most free places");
        sortBox.setValue("Price: low to high");
        sortBox.setStyle(Theme.FIELD);

        // when the member chooses something, the cards are shown again
        sportBox.setOnAction(e -> showCards());
        sortBox.setOnAction(e -> showCards());

        HBox choices = new HBox(10, Theme.label("Sport:", Theme.TEXT), sportBox,
                Theme.label("Sort by:", Theme.TEXT), sortBox);
        choices.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(choices, cards);
        showCards();
    }

    /** Puts one card in the FlowPane for each activity of the chosen sport, in the chosen order. */
    private void showCards() {
        // 1. get the activities in the chosen order
        SportsActivity[] sorted;
        String order = sortBox.getValue();
        if (order.equals("Price: high to low")) {
            sorted = club.getActivitiesSorted((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        } else if (order.equals("Name (A-Z)")) {
            sorted = club.getActivitiesSorted((a, b) -> a.getSportName().compareTo(b.getSportName()));
        } else if (order.equals("Most free places")) {
            sorted = club.getActivitiesSorted((a, b) -> b.getAvailableSlots() - a.getAvailableSlots());
        } else {
            sorted = club.getActivitiesSortedByPrice();         // uses compareTo (Comparable)
        }

        // 2. one card for each activity of the chosen sport
        cards.getChildren().clear();
        String sport = sportBox.getValue();
        for (SportsActivity a : sorted) {
            if (sport.equals("All sports") || a.getSportType().name().equals(sport)) {
                cards.getChildren().add(createCard(a));
            }
        }
        if (cards.getChildren().isEmpty()) {
            cards.getChildren().add(Theme.label("No activities of this sport right now.", Theme.GREY));
        }
    }

    private VBox createCard(SportsActivity a) {
        boolean mine = member.isRegisteredIn(a);

        HBox top = new HBox(8, Theme.sportLabel(Theme.pretty(a.getSportType().name()), a.getSportType()));
        if (mine) {
            top.getChildren().add(Theme.darkBadge("RESERVED"));
        }

        String coachName = a.getCoach() == null ? "Coach to be announced" : "with " + a.getCoach().getName();
        Label name = Theme.label(a.getSportName(), Theme.CARD_TITLE);
        Label coach = Theme.label(coachName, Theme.GREY);
        Label price = Theme.label(Theme.money(myPriceFor(a)) + " / month", Theme.PRICE);
        Label listPrice = Theme.label("List price " + Theme.money(a.calculateFee()), Theme.SMALL);
        Label training = Theme.label("Training: " + a.trainingDuration(), Theme.SMALL);

        VBox times = new VBox(3);
        for (Schedule s : club.getSchedulesForActivity(a.getSportId())) {
            times.getChildren().add(Theme.label(sessionText(s), Theme.SMALL));
        }

        String placesText;
        if (a.hasAvailableSlots()) {
            placesText = a.getAvailableSlots() + " of " + a.getCapacity() + " places left";
        } else {
            placesText = "Fully booked";
        }
        Label places = Theme.label(placesText, Theme.SMALL);

        Button reserveButton = Theme.button("Reserve");
        if (mine) {
            reserveButton.setText("Reserved");
            reserveButton.setDisable(true);
        } else if (!a.hasAvailableSlots()) {
            reserveButton.setText("Full");
            reserveButton.setDisable(true);
        }
        reserveButton.setOnAction(e -> reserve(a));

        VBox card = Theme.card(top, name, coach, price, listPrice, training, times, places, reserveButton);
        card.setPrefWidth(300);
        return card;
    }
}
