package sportsclub.payment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.PaymentException;
import sportsclub.interfaces.Displayable;
import sportsclub.interfaces.Payable;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.util.Validator;

/**
 * A monthly payment made by a member for one sports activity.
 * <p>
 * The fee is calculated polymorphically: {@code activity.calculateFee()} runs the
 * subclass version (Swimming, Tennis, Football, ...), then the member's membership
 * discount and an optional private-session charge are applied.
 */
public class Payment implements Payable, Displayable {

    /** Monthly surcharge when the member wants private sessions and the coach offers them. */
    public static final double PRIVATE_SESSION_FEE = 200.0;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int paymentId;
    private final Member member;
    private final SportsActivity activity;
    private final double amount;          // fixed when the payment is created
    private final LocalDate issueDate;
    private PaymentStatus status;
    private PaymentMethod method;
    private LocalDateTime paidAt;

    public Payment(int paymentId, Member member, SportsActivity activity) {
        this.paymentId = Validator.requirePositive(paymentId, "Payment ID");
        this.member = Validator.requireNonNull(member, "Member");
        this.activity = Validator.requireNonNull(activity, "Activity");
        this.amount = calculateFee();
        this.issueDate = LocalDate.now();
        this.status = PaymentStatus.PENDING;
    }

    // ---------- Payable ----------

    /** @return the activity's base price (before extras and discount). */
    @Override
    public double getPrice() {
        return activity.getPrice();
    }

    /** @return activity fee - membership discount + private-session charge, rounded to 2 decimals. */
    @Override
    public double calculateFee() {
        double fee = activity.calculateFee();                       // polymorphic call
        fee -= fee * member.getMembershipType().getDiscountRate();
        if (includesPrivateSessions()) {
            fee += PRIVATE_SESSION_FEE;
        }
        return Math.round(fee * 100.0) / 100.0;
    }

    /** Processes the payment with the already selected method (CASH if none was chosen). */
    @Override
    public void processPayment() throws PaymentException {
        processPayment(method == null ? PaymentMethod.CASH : method);
    }

    /** Overloaded version that chooses the payment method at the same time. */
    public void processPayment(PaymentMethod paymentMethod) throws PaymentException {
        Validator.requireNonNull(paymentMethod, "Payment method");
        if (status != PaymentStatus.PENDING) {
            throw new PaymentException("Payment #" + paymentId + " cannot be processed: it is " + status + ".");
        }
        this.method = paymentMethod;
        this.status = PaymentStatus.COMPLETED;
        this.paidAt = LocalDateTime.now();
    }

    /**
     * Cancels a pending payment, or refunds a completed one.
     *
     * @throws PaymentException if the payment is already cancelled or refunded
     */
    public void cancelPayment() throws PaymentException {
        switch (status) {
            case PENDING:
                status = PaymentStatus.CANCELLED;
                break;
            case COMPLETED:
                status = PaymentStatus.REFUNDED;
                break;
            default:
                throw new PaymentException("Payment #" + paymentId + " is already " + status + ".");
        }
    }

    /** @return true if a private-session charge applies to this payment. */
    public boolean includesPrivateSessions() {
        Coach coach = activity.getCoach();
        return member.hasPrivateSessions() && coach != null && coach.hasPrivateSessions();
    }

    public boolean isPaid() {
        return status == PaymentStatus.COMPLETED;
    }

    @Override
    public String getDetails() {
        return String.format("[Payment #%d] %s -> %s | Base: %.2f | Amount: %.2f | Status: %s"
                        + " | Method: %s | Issued: %s | Paid: %s",
                paymentId, member.getName(), activity.getSportName(), getPrice(), amount, status,
                method == null ? "-" : method, issueDate,
                paidAt == null ? "-" : paidAt.format(TIME_FORMAT));
    }

    @Override
    public String toString() {
        return String.format("Payment #%d (%.2f, %s)", paymentId, amount, status);
    }

    // ---------- getters ----------

    public int getPaymentId() {
        return paymentId;
    }

    /** @return the amount fixed at creation time. */
    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public Member getMember() {
        return member;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
