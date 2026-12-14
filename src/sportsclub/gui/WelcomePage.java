package sportsclub.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.model.Member;

/**
 * The first page: the logo on the left and the sign-in form on the right.
 *
 *   HBox
 *    |- VBox (left)  : logo + text on a dark green background
 *    |- VBox (right) : white card with the sign-in form
 */
public class WelcomePage extends HBox {

    private ImpulseApp app;
    private TextField idField = new TextField();
    private TextField emailField = new TextField();
    private Label message = new Label();

    public WelcomePage(ImpulseApp app) {
        this.app = app;
        setStyle(Theme.PAGE);

        // ----- the sign-in form -----
        idField.setPromptText("e.g. 1001");
        idField.setStyle(Theme.FIELD);
        emailField.setPromptText("e.g. name@mail.com");
        emailField.setStyle(Theme.FIELD);
        message.setStyle(Theme.MESSAGE_ERROR);
        message.setWrapText(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.setVisible(false);          // hidden until there is an error
        message.setManaged(false);

        Button signInButton = Theme.button("Sign in");
        signInButton.setMaxWidth(Double.MAX_VALUE);
        signInButton.setDefaultButton(true);                 // pressing Enter clicks it
        signInButton.setOnAction(e -> signIn());              // event handling with a lambda

        Button joinButton = Theme.whiteButton("New here? Join Impulse");
        joinButton.setMaxWidth(Double.MAX_VALUE);
        joinButton.setOnAction(e -> app.showPage(new JoinPage(app)));

        VBox card = Theme.card(
                Theme.label("Welcome back", Theme.TITLE),
                Theme.label("Sign in with your member ID and email.", Theme.GREY),
                Theme.label("Member ID", Theme.FORM_LABEL), idField,
                Theme.label("Email", Theme.FORM_LABEL), emailField,
                message,
                signInButton,
                joinButton,
                Theme.label("Demo account:  member ID 1003  ·  karim@mail.com", Theme.HINT));
        card.setMaxWidth(460);
        card.setPadding(new Insets(30));

        VBox right = new VBox(card);
        right.setAlignment(Pos.CENTER);
        right.setPadding(new Insets(30));
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(createBrandPanel(), right);
    }

    /** Reads the two fields and signs the member in. */
    private void signIn() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Member member = app.getClub().authenticate(id, emailField.getText());
            app.setMember(member);
            app.showPage(new HomePage(app));
        } catch (NumberFormatException e) {
            showError("Member ID must be a number.");
        } catch (EntityNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String text) {
        message.setText(text);
        message.setVisible(true);
        message.setManaged(true);
    }

    /** The dark green panel with the logo. The Join page uses it too. */
    public static VBox createBrandPanel() {
        Label headline = Theme.label("Train hard.\nPlay smart.\nJoin Impulse.",
                "-fx-font-size: 46px; -fx-font-weight: 800; -fx-text-fill: " + Theme.PAPER + ";");
        Label text = Theme.label("Swimming, tennis, basketball, volleyball and football with experienced "
                + "coaches. Book your place, follow your timetable and pay online.", Theme.LIGHT_TEXT);

        String pointStyle = "-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: " + Theme.LIME + ";";
        Label point1 = Theme.label("✓  5 sports for kids, juniors and adults", pointStyle);
        Label point2 = Theme.label("✓  Membership plans with up to 30% off every activity", pointStyle);
        Label point3 = Theme.label("✓  Reserve and pay in a few clicks", pointStyle);

        VBox panel = new VBox(24, Theme.logo(220), headline, text, point1, point2, point3);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom right, " + Theme.FOREST + ", "
                + Theme.FOREST_3 + ");");
        panel.setPadding(new Insets(50, 56, 50, 56));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPrefWidth(540);
        panel.setMinWidth(460);
        return panel;
    }
}
