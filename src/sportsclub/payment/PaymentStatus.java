package sportsclub.payment;

/** Life-cycle of a payment: PENDING -> COMPLETED -> REFUNDED, or PENDING -> CANCELLED. */
public enum PaymentStatus {
    PENDING, COMPLETED, CANCELLED, REFUNDED
}
