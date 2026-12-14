package sportsclub.service;

import java.time.DayOfWeek;
import java.time.LocalTime;

import sportsclub.activity.Basketball;
import sportsclub.activity.Football;
import sportsclub.activity.Swimming;
import sportsclub.activity.Tennis;
import sportsclub.activity.Volleyball;
import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.exceptions.MemberNotEligibleException;
import sportsclub.exceptions.PaymentException;
import sportsclub.payment.PaymentMethod;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.MembershipType;
import sportsclub.model.SkillLevel;
import sportsclub.model.SportType;
import sportsclub.schedule.Schedule;

/**
 * Fills a {@link SportsClub} with sample data for the demo (and later for the GUI).
 */
public final class DataSeeder {

    private DataSeeder() {
    }

    public static SportsClub createSampleClub()
            throws DuplicateEntityException, EntityNotFoundException, InvalidAssignmentException {
        SportsClub club = new SportsClub("Impulse Sports Club");

        // ----- coaches (IDs 100+) -----
        club.addCoach(new Coach(101, "Ahmed Hassan", 35, "01012345678", "ahmed@impulse.club",
                SportType.SWIMMING, 10, 9000, 20, true));
        club.addCoach(new Coach(102, "Sara Adel", 29, "01123456789", "sara@impulse.club",
                SportType.TENNIS, 6, 8000, 15, true));
        club.addCoach(new Coach(103, "Omar Khaled", 41, "01234567890", "omar@impulse.club",
                SportType.FOOTBALL, 15, 11000, 25, false));
        club.addCoach(new Coach(104, "Mona Samir", 32, "01098765432", "mona@impulse.club",
                SportType.BASKETBALL, 8, 8500, 18, false));
        club.addCoach(new Coach(105, "Youssef Nabil", 38, "01187654321", "youssef@impulse.club",
                SportType.VOLLEYBALL, 12, 9500, 18, true));

        // ----- sports activities (IDs 1+) -----
        club.addActivity(new Swimming(1, "Kids Swimming", 600, 12, 120, true, 6, 1));
        club.addActivity(new Swimming(2, "Adult Swimming", 750, 20, 250, true, 8, 2));
        club.addActivity(new Tennis(3, "Tennis Academy", 900, 8, true, "Clay"));
        club.addActivity(new Football(4, "Football U-16", 500, 22, "Natural grass"));
        club.addActivity(new Basketball(5, "Basketball Juniors", 550, 15, 260));
        club.addActivity(new Volleyball(6, "Volleyball Team", 450, 12, 243));

        // ----- coach assignments -----
        club.assignCoach(101, 1);
        club.assignCoach(101, 2);
        club.assignCoach(102, 3);
        club.assignCoach(103, 4);
        club.assignCoach(104, 5);
        club.assignCoach(105, 6);

        // ----- weekly schedules -----
        LocalTime t16 = LocalTime.of(16, 0);
        LocalTime t17 = LocalTime.of(17, 0);
        LocalTime t18 = LocalTime.of(18, 0);
        LocalTime t1930 = LocalTime.of(19, 30);
        club.addSchedule(new Schedule(1, club.findActivityById(1), DayOfWeek.SATURDAY, t16, t17, "Pool A"));
        club.addSchedule(new Schedule(2, club.findActivityById(2), DayOfWeek.SATURDAY, t17, t18, "Pool A"));
        club.addSchedule(new Schedule(3, club.findActivityById(3), DayOfWeek.SUNDAY, t16, LocalTime.of(17, 30), "Court 1"));
        club.addSchedule(new Schedule(4, club.findActivityById(4), DayOfWeek.MONDAY, t18, LocalTime.of(20, 0), "Main Field"));
        club.addSchedule(new Schedule(5, club.findActivityById(5), DayOfWeek.TUESDAY, t18, t1930, "Indoor Hall"));
        club.addSchedule(new Schedule(6, club.findActivityById(6), DayOfWeek.WEDNESDAY, t18, LocalTime.of(19, 15), "Indoor Hall"));
        club.addSchedule(new Schedule(7, club.findActivityById(1), DayOfWeek.MONDAY, t16, t17, "Pool B"));

        // ----- members (IDs 1000+) -----
        club.addMember(new Member(1001, "Hana Ibrahim", 20, "01000000001", "hana@mail.com",
                SkillLevel.INTERMEDIATE, MembershipType.GOLD, false));
        club.addMember(new Member(1002, "Nour Ali", 17, "01000000002", "nour@mail.com",
                SkillLevel.BEGINNER, MembershipType.BASIC, true));
        club.addMember(new Member(1003, "Karim Fathy", 25, "01000000003", "karim@mail.com",
                SkillLevel.ADVANCED, MembershipType.PLATINUM, true));
        club.addMember(new Member(1004, "Laila Mostafa", 12, "01000000004", "laila@mail.com",
                SkillLevel.BEGINNER, MembershipType.SILVER, false));

        return club;
    }

    /**
     * Adds extra members, sessions, registrations and payments so the GUI opens with a
     * realistic club. (The console demo in {@code Main} makes its own registrations instead.)
     */
    public static void addSampleRegistrations(SportsClub club)
            throws DuplicateEntityException, EntityNotFoundException, InvalidAssignmentException,
                   MemberNotEligibleException, ActivityFullException, PaymentException {
        club.addMember(new Member(1005, "Omar Tarek", 15, "01000000005", "omar.t@mail.com",
                SkillLevel.INTERMEDIATE, MembershipType.SILVER, false));
        club.addMember(new Member(1006, "Salma Youssef", 22, "01000000006", "salma@mail.com",
                SkillLevel.ADVANCED, MembershipType.GOLD, true));
        club.addMember(new Member(1007, "Youssef Amr", 14, "01000000007", "youssef.a@mail.com",
                SkillLevel.BEGINNER, MembershipType.BASIC, false));
        club.addMember(new Member(1008, "Mariam Hany", 30, "01000000008", "mariam@mail.com",
                SkillLevel.PROFESSIONAL, MembershipType.PLATINUM, false));

        club.addSchedule(new Schedule(8, club.findActivityById(3), DayOfWeek.THURSDAY,
                LocalTime.of(17, 0), LocalTime.of(18, 30), "Court 1"));
        club.addSchedule(new Schedule(9, club.findActivityById(4), DayOfWeek.FRIDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), "Main Field"));
        club.addSchedule(new Schedule(10, club.findActivityById(6), DayOfWeek.SUNDAY,
                LocalTime.of(18, 0), LocalTime.of(19, 15), "Indoor Hall"));
        club.addSchedule(new Schedule(11, club.findActivityById(5), DayOfWeek.THURSDAY,
                LocalTime.of(18, 0), LocalTime.of(19, 30), "Indoor Hall"));
        club.addSchedule(new Schedule(12, club.findActivityById(2), DayOfWeek.WEDNESDAY,
                LocalTime.of(7, 0), LocalTime.of(8, 0), "Pool A"));

        int[][] registrations = {
            {1001, 2}, {1001, 5}, {1002, 3}, {1003, 4}, {1003, 6}, {1004, 1},
            {1005, 4}, {1005, 5}, {1006, 3}, {1006, 2}, {1007, 1}, {1007, 4}, {1008, 6}, {1008, 3}
        };
        for (int[] r : registrations) {
            club.registerMemberToActivity(r[0], r[1]);
        }
        PaymentMethod[] methods = PaymentMethod.values();
        int[] paid = {1, 2, 3, 4, 6, 7, 9, 10, 12, 13};
        for (int i = 0; i < paid.length; i++) {
            club.processPayment(paid[i], methods[i % methods.length]);
        }
        club.cancelPayment(8);
    }
}
