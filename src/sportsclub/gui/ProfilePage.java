package sportsclub.gui;

import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.model.Member;
import sportsclub.model.MembershipType;
import sportsclub.model.SkillLevel;

/** The member edits their own information and chooses a membership plan. */
public class ProfilePage extends MemberPage {

    private TextField nameField = new TextField();
    private TextField ageField = new TextField();
    private TextField phoneField = new TextField();
    private TextField emailField = new TextField();
    private ComboBox<SkillLevel> skillBox = new ComboBox<>();
    private CheckBox privateBox = new CheckBox("I want private 1-to-1 sessions (+200 EGP per activity "
            + "when the coach offers them)");
    private ComboBox<MembershipType> planBox = new ComboBox<>();

    public ProfilePage(ImpulseApp app) {
        super(app, "My profile", "Keep your details up to date and choose your plan");

        // ----- fill the fields with the member's data -----
        nameField.setText(member.getName());
        ageField.setText(String.valueOf(member.getAge()));
        phoneField.setText(member.getPhone());
        emailField.setText(member.getEmail());
        skillBox.getItems().addAll(SkillLevel.values());
        skillBox.setValue(member.getSkillLevel());
        privateBox.setSelected(member.hasPrivateSessions());
        planBox.getItems().addAll(MembershipType.values());
        planBox.setValue(member.getMembershipType());

        nameField.setStyle(Theme.FIELD);
        ageField.setStyle(Theme.FIELD);
        phoneField.setStyle(Theme.FIELD);
        emailField.setStyle(Theme.FIELD);
        skillBox.setStyle(Theme.FIELD);
        planBox.setStyle(Theme.FIELD);
        privateBox.setStyle(Theme.TEXT);
        nameField.setPrefWidth(360);

        // ----- personal information -----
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
        form.add(privateBox, 1, 5);

        Button saveButton = Theme.button("Save changes");
        saveButton.setOnAction(e -> saveDetails());
        VBox detailsCard = Theme.card(Theme.label("Personal information", Theme.SECTION), form, saveButton);

        // ----- membership plan -----
        Button planButton = Theme.button("Change plan");
        planButton.setOnAction(e -> changePlan());
        VBox planCard = Theme.card(Theme.label("Membership plan", Theme.SECTION),
                Theme.label("Basic 0%  ·  Silver 10%  ·  Gold 20%  ·  Platinum 30% off every activity", Theme.GREY),
                planBox,
                Theme.label("A new plan applies to bills created from now on.", Theme.GREY),
                planButton);

        content.getChildren().addAll(detailsCard, planCard);
    }

    private void saveDetails() {
        try {
            int age = Integer.parseInt(ageField.getText().trim());

            // First we create a temporary Member: its constructor checks every field.
            // So if one field is wrong, nothing is changed (no half-saved data).
            Member check = new Member(member.getId(), nameField.getText(), age, phoneField.getText(),
                    emailField.getText(), skillBox.getValue(), member.getMembershipType(), privateBox.isSelected());
            if (club.isEmailInUse(check.getEmail(), member.getId())) {
                throw new DuplicateEntityException("The email " + check.getEmail() + " belongs to another member.");
            }

            member.setName(check.getName());
            member.setAge(check.getAge());
            member.setPhone(check.getPhone());
            member.setEmail(check.getEmail());
            member.setSkillLevel(check.getSkillLevel());
            member.setPrivateSessions(check.hasPrivateSessions());

            ProfilePage page = new ProfilePage(app);     // new page, so the sidebar shows the new name
            page.showMessage("Your details were saved.");
            app.showPage(page);
        } catch (NumberFormatException e) {      // must come before IllegalArgumentException
            showError("Age must be a whole number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (DuplicateEntityException e) {
            showError(e.getMessage());
        }
    }

    private void changePlan() {
        MembershipType chosen = planBox.getValue();
        if (chosen == member.getMembershipType()) {
            showError("You are already on the " + Theme.pretty(chosen.name()) + " plan.");
            return;
        }
        member.setMembershipType(chosen);
        long discount = Math.round(chosen.getDiscountRate() * 100);

        ProfilePage page = new ProfilePage(app);
        page.showMessage("You are now on the " + Theme.pretty(chosen.name()) + " plan (" + discount
                + "% off every activity).");
        app.showPage(page);
    }
}
