package sportsclub.gui;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.schedule.Schedule;

/** The week as 7 columns (Monday to Sunday). Today's column has a lime border. */
public class TimetablePage extends MemberPage {

    private CheckBox wholeClubBox = new CheckBox("Show every session of the club");
    private HBox week = new HBox(8);

    public TimetablePage(ImpulseApp app) {
        super(app, "Timetable", "Your training week, sorted by day and time");

        wholeClubBox.setStyle(Theme.TEXT);
        wholeClubBox.setOnAction(e -> showWeek());      // show the week again when it is clicked

        content.getChildren().addAll(wholeClubBox, week);
        showWeek();
    }

    private void showWeek() {
        List<Schedule> sessions;
        if (wholeClubBox.isSelected()) {
            sessions = club.getWeeklySchedule();
        } else {
            sessions = mySessions();
        }

        DayOfWeek today = LocalDate.now().getDayOfWeek();
        week.getChildren().clear();

        for (DayOfWeek day : DayOfWeek.values()) {
            VBox column = new VBox(10);
            if (day == today) {
                column.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 12 9; "
                        + "-fx-border-color: " + Theme.LIME + "; -fx-border-width: 2; -fx-border-radius: 16;");
            } else {
                column.setStyle("-fx-background-color: #FBFAF5; -fx-background-radius: 16; -fx-padding: 12 9;");
            }
            column.getChildren().add(Theme.label(Theme.pretty(day.name()),
                    "-fx-font-size: 16px; -fx-font-weight: 800; -fx-text-fill: " + Theme.INK + ";"));

            for (Schedule s : sessions) {
                if (s.getDay() == day) {
                    column.getChildren().add(createSessionBox(s));
                }
            }
            if (column.getChildren().size() == 1) {      // only the day name: no sessions
                column.getChildren().add(Theme.label("Rest day", Theme.GREY));
            }

            column.setPrefWidth(150);
            HBox.setHgrow(column, Priority.ALWAYS);
            week.getChildren().add(column);
        }
    }

    /** A small box for one session, with a coloured line on the left. */
    private VBox createSessionBox(Schedule s) {
        VBox box = new VBox(3,
                Theme.label(s.getStartTime() + " - " + s.getEndTime(),
                        "-fx-font-size: 12px; -fx-font-weight: 800; -fx-text-fill: " + Theme.OLIVE + ";"),
                Theme.label(s.getActivity().getSportName(), "-fx-font-weight: 800; -fx-text-fill: " + Theme.INK + ";"),
                Theme.label(s.getLocation(), Theme.SMALL));
        if (wholeClubBox.isSelected() && member.isRegisteredIn(s.getActivity())) {
            box.getChildren().add(Theme.darkBadge("YOURS"));
        }
        box.setStyle("-fx-background-color: #F4F2EA; -fx-background-radius: 10; -fx-padding: 8; "
                + "-fx-border-width: 0 0 0 5; -fx-border-color: " + Theme.sportColor(s.getActivity().getSportType()) + ";");
        return box;
    }
}
