package sportsclub.gui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.PaymentException;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentMethod;
import sportsclub.util.Validator;

/**
 * The page where the member pays one bill.
 *
 * It shows three ideas from the labs:
 *   - a ComboBox with setOnAction: the card fields are only enabled when paying by card
 *   - property binding: the "Pay now" button is disabled until the confirm box is ticked
 *   - a Thread: the payment is "processed" for one second in the background, then
 *     Platform.runLater(...) updates the screen (only the JavaFX thread may change the screen)
 */
public class PayPage extends MemberPage {

    private Payment payment;
    private ComboBox<PaymentMethod> methodBox = new ComboBox<>();
    private TextField cardNumberField = new TextField();
    private TextField expiryField = new TextField();
    private TextField cvvField = new TextField();
    private CheckBox confirmBox = new CheckBox();

    public PayPage(ImpulseApp app, Payment payment) {
        super(app, "Payments", "Pay " + payment.getActivity().getSportName() + " - bill #" + payment.getPaymentId());
        this.payment = payment;

        // ----- the payment method -----
        methodBox.getItems().addAll(PaymentMethod.CREDIT_CARD, PaymentMethod.DEBIT_CARD,
                PaymentMethod.MOBILE_WALLET, PaymentMethod.BANK_TRANSFER);
        methodBox.setValue(PaymentMethod.CREDIT_CARD);
        methodBox.setStyle(Theme.FIELD);
        methodBox.setOnAction(e -> {
            boolean card = isCard(methodBox.getValue());
            cardNumberField.setDisable(!card);
            expiryField.setDisable(!card);
            cvvField.setDisable(!card);
        });

        cardNumberField.setPromptText("1234 5678 9012 3456");
        expiryField.setPromptText("MM/YY");
        cvvField.setPromptText("123");
        cardNumberField.setStyle(Theme.FIELD);
        expiryField.setStyle(Theme.FIELD);
        cvvField.setStyle(Theme.FIELD);
        cardNumberField.setPrefWidth(300);

        confirmBox.setText("I confirm that I want to pay " + Theme.money(payment.getAmount()));
        confirmBox.setStyle(Theme.TEXT);

        // ----- the form: labels in column 0, fields in column 1 -----
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(10);
        form.add(Theme.label("For", Theme.FORM_LABEL), 0, 0);
        form.add(Theme.label(payment.getActivity().getSportName() + " (monthly fee)", Theme.TEXT), 1, 0);
        form.add(Theme.label("Amount", Theme.FORM_LABEL), 0, 1);
        form.add(Theme.label(Theme.money(payment.getAmount()), Theme.PRICE), 1, 1);
        form.add(Theme.label("Pay with", Theme.FORM_LABEL), 0, 2);
        form.add(methodBox, 1, 2);
        form.add(Theme.label("Card number", Theme.FORM_LABEL), 0, 3);
        form.add(cardNumberField, 1, 3);
        form.add(Theme.label("Expiry", Theme.FORM_LABEL), 0, 4);
        form.add(expiryField, 1, 4);
        form.add(Theme.label("CVV", Theme.FORM_LABEL), 0, 5);
        form.add(cvvField, 1, 5);

        // ----- the buttons -----
        Button payButton = Theme.button("Pay now");
        payButton.setOnAction(e -> pay());
        // property binding: the button is disabled while the box is not ticked
        payButton.disableProperty().bind(confirmBox.selectedProperty().not());

        Button backButton = Theme.whiteButton("Back to payments");
        backButton.setOnAction(e -> app.showPage(new PaymentsPage(app)));

        VBox card = Theme.card(
                Theme.label("Payment details", Theme.SECTION),
                form,
                Theme.label("Demo card: 4111 1111 1111 1111, any future date, any 3 digits.\n"
                        + "Mobile wallet: a request is sent to " + member.getPhone() + ".\n"
                        + "Bank transfer: EG12 0003 0001 2345 6789, reference IMP-" + member.getId()
                        + "-" + payment.getPaymentId() + ".", Theme.HINT),
                confirmBox,
                new HBox(10, payButton, backButton));
        card.setMaxWidth(640);
        content.getChildren().add(card);
    }

    private boolean isCard(PaymentMethod method) {
        return method == PaymentMethod.CREDIT_CARD || method == PaymentMethod.DEBIT_CARD;
    }

    /** Checks the card details, then processes the payment in a background thread. */
    private void pay() {
        try {
            if (isCard(methodBox.getValue())) {
                Validator.requireCardNumber(cardNumberField.getText());
                Validator.requireExpiry(expiryField.getText());
                Validator.requireCvv(cvvField.getText());
            }
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }

        // untick the box: thanks to the binding, the Pay button is disabled (no double payment)
        confirmBox.setSelected(false);
        confirmBox.setDisable(true);
        showMessage("Processing your payment...");

        PaymentMethod method = methodBox.getValue();
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(1000);                       // pretend to talk to the bank for 1 second
            } catch (InterruptedException e) {
                System.out.println("Payment thread interrupted");
            }
            Platform.runLater(() -> finishPayment(method));   // back on the JavaFX thread
        });
        worker.setDaemon(true);                           // the thread stops when the app is closed
        worker.start();
    }

    /** Runs on the JavaFX thread: saves the payment and shows the receipt. */
    private void finishPayment(PaymentMethod method) {
        try {
            club.processPayment(payment.getPaymentId(), method);
            PaymentsPage page = new PaymentsPage(app);
            page.showMessage("Payment successful! " + receiptText(payment));
            app.showPage(page);
        } catch (EntityNotFoundException e) {
            showError(e.getMessage());
            confirmBox.setDisable(false);
        } catch (PaymentException e) {
            showError(e.getMessage());
            confirmBox.setDisable(false);
        }
    }
}
