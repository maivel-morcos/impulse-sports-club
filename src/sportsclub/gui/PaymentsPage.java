package sportsclub.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentStatus;

/** The member's bills: pay the unpaid ones and see the receipts of the others. */
public class PaymentsPage extends MemberPage {

    public PaymentsPage(ImpulseApp app) {
        super(app, "Payments", "Pay your monthly fees and see your receipts");

        // ----- totals -----
        double totalPaid = 0;
        for (Payment p : myPayments()) {
            if (p.isPaid()) {
                totalPaid += p.getAmount();
            }
        }
        long discount = Math.round(member.getMembershipType().getDiscountRate() * 100);
        HBox totals = new HBox(18,
                numberBox("Amount due", Theme.money(amountDue()), Theme.GREEN_DEEP),
                numberBox("Total paid", Theme.money(totalPaid), Theme.GREEN),
                numberBox("Your plan", Theme.pretty(member.getMembershipType().name()) + " (" + discount + "% off)",
                        Theme.LIME));

        // ----- unpaid bills -----
        VBox toPay = Theme.card(Theme.label("To pay", Theme.SECTION));
        // ----- history (everything that is not pending) -----
        VBox history = Theme.card(Theme.label("History", Theme.SECTION));

        for (Payment p : myPayments()) {
            if (p.getStatus() == PaymentStatus.PENDING) {
                toPay.getChildren().add(createRow(p));
            } else {
                history.getChildren().add(createRow(p));
            }
        }
        if (toPay.getChildren().size() == 1) {           // only the title
            toPay.getChildren().add(Theme.label("Nothing to pay - you're all set.", Theme.GREY));
        }
        if (history.getChildren().size() == 1) {
            history.getChildren().add(Theme.label("No payments yet.", Theme.GREY));
        }

        content.getChildren().addAll(totals, toPay, history);
    }

    private HBox createRow(Payment p) {
        Label name = Theme.label(p.getActivity().getSportName(), Theme.BOLD);
        Label info = Theme.label("Bill #" + p.getPaymentId() + "  ·  issued " + p.getIssueDate(), Theme.GREY);
        VBox what = new VBox(2, name, info);
        HBox.setHgrow(what, Priority.ALWAYS);

        Label amount = Theme.label(Theme.money(p.getAmount()),
                "-fx-font-size: 17px; -fx-font-weight: 800; -fx-text-fill: " + Theme.INK + ";");
        amount.setMinWidth(Label.USE_PREF_SIZE);

        Button button;
        if (p.getStatus() == PaymentStatus.PENDING) {
            button = Theme.button("Pay now");
            button.setOnAction(e -> app.showPage(new PayPage(app, p)));
        } else {
            button = Theme.whiteButton("Receipt");
            button.setOnAction(e -> showMessage(receiptText(p)));     // the receipt appears at the top
        }
        button.setMinWidth(100);

        HBox row = new HBox(16, what, amount, statusBadge(p), button);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(Theme.ROW + " -fx-padding: 12 16;");
        return row;
    }

    /** PAID (green), PENDING (yellow), REFUNDED or CANCELLED (grey). */
    public static Label statusBadge(Payment p) {
        if (p.getStatus() == PaymentStatus.COMPLETED) {
            return Theme.badge("PAID", "#E3F2BD", "#3C5209");
        } else if (p.getStatus() == PaymentStatus.PENDING) {
            return Theme.badge("PENDING", "#F8EEDA", "#6F5412");
        } else {
            return Theme.badge(p.getStatus().name(), "#ECE9DF", Theme.BODY);
        }
    }
}
