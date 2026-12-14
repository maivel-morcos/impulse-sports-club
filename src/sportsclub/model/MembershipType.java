package sportsclub.model;

/**
 * Membership plans. Each plan gives a discount on activity fees.
 * Adding a new plan is a one-line change here (open/closed principle).
 */
public enum MembershipType {
    BASIC(0.00),
    SILVER(0.10),
    GOLD(0.20),
    PLATINUM(0.30);

    private final double discountRate;

    MembershipType(double discountRate) {
        this.discountRate = discountRate;
    }

    /** @return discount as a fraction, e.g. 0.10 = 10% */
    public double getDiscountRate() {
        return discountRate;
    }
}
