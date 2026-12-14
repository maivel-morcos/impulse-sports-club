package sportsclub.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.model.Member;
import sportsclub.model.MembershipType;
import sportsclub.model.SkillLevel;

/** The "Join Impulse" page: a new member fills in a form and gets a member ID. */
public class JoinPage extends HBox {

    private ImpulseApp app;
    private TextField nameField = new TextField();
    private TextField ageField = new TextField();
    private TextField phoneField = new TextField();
    private TextField emailField = new TextField();
    private ComboBox<SkillLevel> skillBox = new ComboBox<>();
    private ComboBox<MembershipType> planBox = new ComboBox<>();
    private CheckBox privateBox = new CheckBox("I'm interested in private 1-to-1 sessions");
    private CheckBox rulesBox = new CheckBox("I agree to the club rules");
    private Label message = new Label();

    public JoinPage(ImpulseApp app) {
        this.app = app;
        setStyle(Theme.PAGE);

        // ----- the fields -----
        nameField.setPromptText("Full name");
        ageField.setPromptText("Age");
        phoneField.setPromptText("e.g. 01012345678");
        emailField.setPromptText("e.g. name@mail.com");
        nameField.setStyle(Theme.FIELD);
        ageField.setStyle(Theme.FIELD);
        phoneField.setStyle(Theme.FIELD);
        emailField.setStyle(Theme.FIELD);

        skillBox.getItems().addAll(SkillLevel.values());
        skillBox.setValue(SkillLevel.BEGINNER);
        skillBox.setStyle(Theme.FIELD);
        skillBox.setMaxWidth(Double.MAX_VALUE);

        planBox.getItems().addAll(MembershipType.values());
        planBox.setValue(MembershipType.BASIC);
        planBox.setStyle(Theme.FIELD);
        planBox.setMaxWidth(Double.MAX_VALUE);

        privateBox.setStyle(Theme.TEXT);
        rulesBox.setStyle(Theme.TEXT);

        // ----- the form: labels in column 0, fields in column 1 -----
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(10);
        form.add(Theme.label("Full name", Theme.FORM_LABEL), 0, 0);
        form.add(nameField, 1, 0);
        form.add(Theme.label("Age", Theme.FORM_LABEL), 0, 1);
        form.add(ageField, 1, 1);
        form.add(Theme.label("Phone", Theme.FORM_LABEL), 0, 2);
        form.add(phoneField, 1, 2);
        form.add(Theme.label("Email", Theme.FORM_LABEL), 0, 3);
        form.add(emailField, 1, 3);
        form.add(Theme.label("Skill level", Theme.FORM_LABEL), 0, 4);
        form.add(skillBox, 1, 4);
        form.add(Theme.label("Membership plan", Theme.FORM_LABEL), 0, 5);
        form.add(planBox, 1, 5);
        form.add(privateBox, 1, 6);
        form.add(rulesBox, 1, 7);
        nameField.setPrefWidth(280);

        message.setStyle(Theme.MESSAGE_ERROR);
        message.setWrapText(true);
        message.setMaxWidth(Double.MAX_VALUE);
        message.setVisible(false);
        message.setManaged(false);

        // ----- the buttons -----
        Button createButton = Theme.button("Create my account");
        createButton.setOnAction(e -> join());
        // property binding: the button is disabled while the rules box is not ticked
        createButton.disableProperty().bind(rulesBox.selectedProperty().not());

        Button backButton = Theme.whiteButton("Back to sign in");
        backButton.setOnAction(e -> app.showPage(new WelcomePage(app)));

        VBox card = Theme.card(
                Theme.label("Become a member", Theme.TITLE),
                Theme.label("Your member ID is created automatically.", Theme.GREY),
                form,
                Theme.label("Basic 0%  ·  Silver 10%  ·  Gold 20%  ·  Platinum 30% off every activity", Theme.HINT),
                message,
                new HBox(10, createButton, backButton));
        card.setMaxWidth(520);
        card.setPadding(new Insets(30));

        VBox right = new VBox(card);
        right.setAlignment(Pos.CENTER);
        right.setPadding(new Insets(30));
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(WelcomePage.createBrandPanel(), right);
    }

    /** Creates the new member and opens the Home page. */
    private void join() {
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            // the Member constructor checks every field (it throws IllegalArgumentException)
            Member member = new Member(app.getClub().generateMemberId(), nameField.getText(), age,
                    phoneField.getText(), emailField.getText(),
                    skillBox.getValue(), planBox.getValue(), privateBox.isSelected());
            app.getClub().addMember(member);          // throws DuplicateEntityException if the email is used

            app.setMember(member);
            HomePage home = new HomePage(app);
            home.showMessage("Welcome to Impulse, " + member.getName() + "! Your member ID is "
                    + member.getId() + ". Use it with your email to sign in next time.");
            app.showPage(home);
        } catch (NumberFormatException e) {          // must come before IllegalArgumentException
            showError("Age must be a whole number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (DuplicateEntityException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String text) {
        message.setText(text);
        message.setVisible(true);
        message.setManaged(true);
    }
}
