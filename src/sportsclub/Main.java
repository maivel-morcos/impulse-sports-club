package sportsclub;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import sportsclub.activity.SportsActivity;
import sportsclub.activity.Tennis;
import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.exceptions.MemberNotEligibleException;
import sportsclub.exceptions.PaymentException;
import sportsclub.interfaces.Payable;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.Person;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentMethod;
import sportsclub.schedule.Schedule;
import sportsclub.service.DataSeeder;
import sportsclub.service.SportsClub;
import sportsclub.util.GenericSort;

/**
 * Console demo of the Impulse Sports Club Management System (the member GUI is in {@code sportsclub.gui}).
 * It walks through every feature and every OOP concept used in the project.
 */
public class Main {

    public static void main(String[] args) {
        SportsClub club;
        try {
            club = DataSeeder.createSampleClub();
        } catch (DuplicateEntityException | EntityNotFoundException | InvalidAssignmentException e) {
            System.err.println("Could not load sample data: " + e.getMessage());
            return;
        }

        title("1. " + club.getName() + " - initial data");
        club.displayAllCoaches();
        club.displayAllActivities();
        club.displayAllMembers();

        demoPolymorphism(club);
        demoGenericSort(club);
        demoRegistrationAndPayments(club);
        demoSchedules(club);
        demoExceptionHandling(club);

        title("7. Final state");
        club.displayAllMembers();
        club.displayAllPayments();
        System.out.printf("Total revenue: %.2f%n", club.getTotalRevenue());
    }

    // ------------------------------------------------------------------

    private static void demoPolymorphism(SportsClub club) {
        title("2. Polymorphism");

        System.out.println("Every SportsActivity reference runs its subclass's calculateFee(), trainingDuration():");
        for (SportsActivity a : club.getActivities()) {
            System.out.printf("  %-11s %-20s price=%7.2f  fee=%7.2f  %s%n",
                    a.getClass().getSimpleName(), a.getSportName(), a.getPrice(), a.calculateFee(),
                    a.trainingDuration());
        }

        System.out.println("\nA Person list holding Members and Coaches (dynamic binding of getRole()):");
        List<Person> people = new ArrayList<>();
        people.addAll(club.getCoaches().subList(0, 2));
        people.addAll(club.getMembers().subList(0, 2));
        for (Person p : people) {
            System.out.println("  " + p.getRole() + " -> " + p.getName());
        }
    }

    private static void demoGenericSort(SportsClub club) {
        title("3. Generic sort");

        System.out.println("Activities sorted by price (Comparable + GenericSort.sort(E[])):");
        for (SportsActivity a : club.getActivitiesSortedByPrice()) {
            System.out.println("  " + a);
        }

        System.out.println("\nActivities sorted by name (Comparator + GenericSort.sort(E[], Comparator)):");
        for (SportsActivity a : club.getActivitiesSorted(Comparator.comparing(SportsActivity::getSportName))) {
            System.out.println("  " + a);
        }

        System.out.println("\nThe same generic method also sorts Integers and Strings:");
        Integer[] numbers = {42, 7, 19, 3, 25};
        String[] names = {"Volleyball", "Tennis", "Football", "Basketball", "Swimming"};
        GenericSort.sort(numbers);
        GenericSort.sort(names);
        System.out.println("  " + java.util.Arrays.toString(numbers));
        System.out.println("  " + java.util.Arrays.toString(names));
    }

    private static void demoRegistrationAndPayments(SportsClub club) {
        title("4. Registration and payments");
        try {
            Payment p1 = club.registerMemberToActivity(1001, 2);  // GOLD, adult swimming
            Payment p2 = club.registerMemberToActivity(1001, 5);  // GOLD, basketball
            Payment p3 = club.registerMemberToActivity(1002, 3);  // BASIC + private sessions, tennis
            Payment p4 = club.registerMemberToActivity(1003, 4);  // PLATINUM, football
            Payment p5 = club.registerMemberToActivity(1004, 1);  // SILVER, kids swimming
            club.registerMemberToActivity(1003, 6);               // PLATINUM + private, volleyball

            System.out.println("Pending payments were created automatically:");
            club.displayAllPayments();

            // The Payable interface type can refer to any payable object
            Payable payable = p1;
            System.out.printf("%nThrough the Payable interface: base price=%.2f, fee=%.2f%n",
                    payable.getPrice(), payable.calculateFee());
            payable.processPayment();                                     // CASH by default

            club.processPayment(p2.getPaymentId(), PaymentMethod.CREDIT_CARD);
            club.processPayment(p3.getPaymentId(), PaymentMethod.MOBILE_WALLET);
            club.processPayment(p4.getPaymentId(), PaymentMethod.DEBIT_CARD);
            club.cancelPayment(p5.getPaymentId());                       // pending -> cancelled

            System.out.println("\nAfter processing:");
            club.displayAllPayments();
            System.out.printf("Outstanding balance of member 1003: %.2f%n", club.getOutstandingBalance(1003));
            System.out.printf("Total revenue: %.2f%n", club.getTotalRevenue());
        } catch (EntityNotFoundException | MemberNotEligibleException | DuplicateEntityException
                 | ActivityFullException | PaymentException e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    private static void demoSchedules(SportsClub club) {
        title("5. Schedules (sorted by day, then time)");
        club.displayWeeklySchedule();
        try {
            System.out.println("\nTimetable of member 1001:");
            for (Schedule s : club.getScheduleOfMember(1001)) {
                System.out.println("  " + s);
            }
            Coach ahmed = club.findCoachById(101);
            System.out.printf("%n%s works %.1f of max %d hours/week.%n",
                    ahmed.getName(), club.weeklyHoursOf(ahmed), ahmed.getWorkingHours());
        } catch (EntityNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void demoExceptionHandling(SportsClub club) {
        title("6. Exception handling");

        // Each attempt is expected to fail; the specific exception is caught and reported.
        attempt("Register an unknown member", () -> club.registerMemberToActivity(9999, 1));
        attempt("Register the same member twice", () -> club.registerMemberToActivity(1001, 2));
        attempt("Assign a tennis coach to football", () -> club.assignCoach(102, 4));
        attempt("Pay an already completed payment", () -> club.processPayment(1, PaymentMethod.CASH));
        attempt("Add an overlapping schedule in Pool A", () -> club.addSchedule(new Schedule(
                50, club.findActivityById(2), DayOfWeek.SATURDAY,
                LocalTime.of(16, 30), LocalTime.of(17, 30), "Pool A")));
        attempt("Add a member with an existing ID", () -> club.addMember(new Member(1001, "Copy", 30,
                "01000000009", "copy@mail.com", sportsclub.model.SkillLevel.BEGINNER,
                sportsclub.model.MembershipType.BASIC, false)));

        attempt("Join a full activity", () -> {
            club.addActivity(new Tennis(7, "VIP Private Tennis", 1500, 1, true, "Hard"));
            club.registerMemberToActivity(1002, 7);
            club.registerMemberToActivity(1003, 7);      // capacity is 1 -> ActivityFullException
        });

        attempt("Suspended member registers", () -> {
            club.findMemberById(1004).suspend();
            club.registerMemberToActivity(1004, 6);
        });

        // Unchecked exceptions: invalid input rejected by setters / constructors
        attempt("Create a member with invalid email", () -> new Member(2000, "Bad Email", 22,
                "01000000010", "not-an-email", sportsclub.model.SkillLevel.BEGINNER,
                sportsclub.model.MembershipType.BASIC, false));
        attempt("Schedule ending before it starts", () -> new Schedule(60, club.findActivityById(1),
                DayOfWeek.FRIDAY, LocalTime.of(18, 0), LocalTime.of(17, 0), "Pool A"));
        attempt("Set a negative price", () -> club.findActivityById(1).setPrice(-10));
    }

    // ------------------------------------------------------------------

    /** A task that may throw any checked exception (used for the exception demo). */
    @FunctionalInterface
    private interface ClubAction {
        void run() throws Exception;
    }

    private static void attempt(String description, ClubAction action) {
        System.out.print("- " + description + ": ");
        try {
            action.run();
            System.out.println("succeeded (no exception)");
        } catch (EntityNotFoundException | DuplicateEntityException | ActivityFullException
                 | MemberNotEligibleException | InvalidAssignmentException | PaymentException e) {
            // business rule violated (checked exceptions)
            System.out.println(e.getClass().getSimpleName() + " -> " + e.getMessage());
        } catch (IllegalArgumentException e) { // invalid input (unchecked)
            System.out.println("IllegalArgumentException -> " + e.getMessage());
        } catch (Exception e) {               // anything unexpected
            System.out.println("Unexpected " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        } finally {
            // nothing to release here, but this is where resources (files, DB) would be closed
        }
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("==================================================================");
        System.out.println(" " + text);
        System.out.println("==================================================================");
    }
}
