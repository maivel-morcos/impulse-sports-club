package sportsclub.payment;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import sportsclub.activity.Swimming;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.exceptions.PaymentException;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.MembershipType;
import sportsclub.model.SkillLevel;
import sportsclub.model.SportType;

/**
 * Unit tests for the {@link Payment} class.
 *
 * The test data:
 *   - a swimming activity with a base price of 750 EGP and a lifeguard (+50 EGP), so its fee is 800 EGP
 *   - a swimming coach who offers private sessions
 *   - a BASIC member (0 % discount) who does not want private sessions
 */
class PaymentTest {

    // used to compare double values: 0.001 is the allowed difference
    private static final double DELTA = 0.001;

    private Coach coach;
    private Swimming swimming;
    private Member member;
    private Payment payment;

    @BeforeEach
    void setUp() throws InvalidAssignmentException {
        coach = new Coach(101, "Ahmed Hassan", 35, "01012345678", "ahmed@impulse.club",
                SportType.SWIMMING, 10, 9000, 20, true);
        swimming = new Swimming(1, "Adult Swimming", 750, 20, 250, true, 8, 2);
        swimming.assignCoach(coach);
        member = new Member(1001, "Hana Ali", 22, "01011112222", "hana@mail.com",
                SkillLevel.BEGINNER, MembershipType.BASIC, false);
        payment = new Payment(1, member, swimming);
    }

    // ---------------------------------------------------------------
    // Fee calculation
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Basic member pays the full activity fee")
    void testBasicMemberFee() {
        // 750 base price + 50 lifeguard fee, no discount
        assertEquals(800.0, payment.calculateFee(), DELTA, "Basic plan should give no discount");
        assertEquals(800.0, payment.getAmount(), DELTA, "The amount is fixed when the payment is created");
    }

    @Test
    @DisplayName("getPrice returns the base price of the activity")
    void testGetPrice() {
        assertEquals(750.0, payment.getPrice(), DELTA, "getPrice should not include extras or discounts");
    }

    @Test
    @DisplayName("Gold member gets 20% off")
    void testGoldMemberDiscount() {
        member.setMembershipType(MembershipType.GOLD);
        Payment goldPayment = new Payment(2, member, swimming);
        // 800 - 20% = 640
        assertEquals(640.0, goldPayment.calculateFee(), DELTA, "Gold plan should give 20% off");
    }

    @Test
    @DisplayName("Platinum member gets 30% off")
    void testPlatinumMemberDiscount() {
        member.setMembershipType(MembershipType.PLATINUM);
        Payment platinumPayment = new Payment(2, member, swimming);
        // 800 - 30% = 560
        assertEquals(560.0, platinumPayment.calculateFee(), DELTA, "Platinum plan should give 30% off");
    }

    @Test
    @DisplayName("Private sessions add 200 EGP when the coach offers them")
    void testPrivateSessionFee() {
        member.setPrivateSessions(true);
        Payment privatePayment = new Payment(2, member, swimming);
        assertTrue(privatePayment.includesPrivateSessions(), "The coach offers private sessions");
        assertEquals(1000.0, privatePayment.calculateFee(), DELTA, "800 + 200 private session fee");
    }

    @Test
    @DisplayName("No private session fee when the activity has no coach")
    void testNoPrivateSessionFeeWithoutCoach() {
        member.setPrivateSessions(true);
        swimming.removeCoach();
        Payment noCoachPayment = new Payment(2, member, swimming);
        assertFalse(noCoachPayment.includesPrivateSessions(), "There is no coach, so no private sessions");
        assertEquals(800.0, noCoachPayment.calculateFee(), DELTA, "Only the activity fee is charged");
    }

    // ---------------------------------------------------------------
    // Status of a new payment
    // ---------------------------------------------------------------

    @RepeatedTest(5)
    @DisplayName("A new payment is always PENDING and not paid")
    void testNewPaymentIsPending() {
        Payment newPayment = new Payment(3, member, swimming);
        assertEquals(PaymentStatus.PENDING, newPayment.getStatus(), "A new payment should be PENDING");
        assertFalse(newPayment.isPaid(), "A new payment should not be paid");
        assertNull(newPayment.getPaidAt(), "A new payment has no payment date");
    }

    // ---------------------------------------------------------------
    // Paying
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Paying a pending payment completes it")
    void testProcessPayment() throws PaymentException {
        payment.processPayment(PaymentMethod.CREDIT_CARD);

        // assertAll checks every line, even if one of them fails
        assertAll("payment after paying",
                () -> assertEquals(PaymentStatus.COMPLETED, payment.getStatus()),
                () -> assertTrue(payment.isPaid()),
                () -> assertEquals(PaymentMethod.CREDIT_CARD, payment.getMethod()),
                () -> assertNotNull(payment.getPaidAt())
        );
    }

    @Test
    @DisplayName("processPayment() without a method uses CASH")
    void testProcessPaymentDefaultsToCash() throws PaymentException {
        payment.processPayment();
        assertEquals(PaymentMethod.CASH, payment.getMethod(), "The default payment method should be CASH");
    }

    @Test
    @DisplayName("Paying the same payment twice throws PaymentException")
    void testPayTwice() throws PaymentException {
        payment.processPayment(PaymentMethod.CREDIT_CARD);

        Throwable exception = assertThrows(PaymentException.class,
                () -> payment.processPayment(PaymentMethod.CREDIT_CARD));
        assertEquals("Payment #1 cannot be processed: it is COMPLETED.", exception.getMessage());
    }

    @Test
    @DisplayName("Paying with no method (null) throws IllegalArgumentException")
    void testPayWithNullMethod() {
        Throwable exception = assertThrows(IllegalArgumentException.class,
                () -> payment.processPayment(null));
        assertEquals("Payment method must not be null.", exception.getMessage());
    }

    // ---------------------------------------------------------------
    // Cancelling
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Cancelling a pending payment makes it CANCELLED")
    void testCancelPending() throws PaymentException {
        payment.cancelPayment();
        assertEquals(PaymentStatus.CANCELLED, payment.getStatus(), "PENDING should become CANCELLED");
    }

    @Test
    @DisplayName("Cancelling a paid payment refunds it")
    void testCancelCompleted() throws PaymentException {
        payment.processPayment(PaymentMethod.DEBIT_CARD);
        payment.cancelPayment();
        assertEquals(PaymentStatus.REFUNDED, payment.getStatus(), "COMPLETED should become REFUNDED");
    }

    @Test
    @DisplayName("Cancelling twice throws PaymentException")
    void testCancelTwice() throws PaymentException {
        payment.cancelPayment();

        Throwable exception = assertThrows(PaymentException.class, () -> payment.cancelPayment());
        assertEquals("Payment #1 is already CANCELLED.", exception.getMessage());
    }

    @Test
    @DisplayName("A cancelled payment cannot be paid")
    void testPayCancelledPayment() throws PaymentException {
        payment.cancelPayment();
        assertThrows(PaymentException.class, () -> payment.processPayment(PaymentMethod.CASH));
    }

    // ---------------------------------------------------------------
    // Constructor checks
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Creating a payment with invalid data throws IllegalArgumentException")
    void testInvalidConstructorArguments() {
        assertAll("invalid constructor arguments",
                () -> assertThrows(IllegalArgumentException.class, () -> new Payment(0, member, swimming)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Payment(1, null, swimming)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Payment(1, member, null))
        );
    }
}
