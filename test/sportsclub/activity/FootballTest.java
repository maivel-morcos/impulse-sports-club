package sportsclub.activity;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.MembershipType;
import sportsclub.model.SkillLevel;
import sportsclub.model.SportType;

/**
 * Unit tests for the {@link Football} activity class.
 *
 * The test data:
 *   - "Football U-16": base price 500 EGP, 22 places, played on natural grass
 *     so its fee is 500 + 30 (team kit) + 40 (grass field) = 570 EGP
 *   - a football coach and a swimming coach
 *   - a member who wants to join
 */
class FootballTest {

    // used to compare double values: 0.001 is the allowed difference
    private static final double DELTA = 0.001;

    private Football football;
    private Coach footballCoach;
    private Coach swimmingCoach;
    private Member member;

    @BeforeEach
    void setUp() {
        football = new Football(4, "Football U-16", 500, 22, "Natural grass");
        footballCoach = new Coach(103, "Omar Khaled", 40, "01055556666", "omar@impulse.club",
                SportType.FOOTBALL, 15, 9500, 25, false);
        swimmingCoach = new Coach(101, "Ahmed Hassan", 35, "01012345678", "ahmed@impulse.club",
                SportType.SWIMMING, 10, 9000, 20, true);
        member = new Member(1001, "Hana Ali", 15, "01011112222", "hana@mail.com",
                SkillLevel.BEGINNER, MembershipType.BASIC, false);
    }

    // ---------------------------------------------------------------
    // Fee calculation
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Grass field: price + team kit fee + grass fee")
    void testFeeOnGrassField() {
        assertEquals(570, football.calculateFee(), DELTA, "500 + 30 + 40 should be 570");
    }

    @Test
    @DisplayName("Artificial turf: no grass fee")
    void testFeeOnArtificialTurf() {
        Football turf = new Football(5, "Football Adults", 500, 22, "Artificial turf");
        assertEquals(530, turf.calculateFee(), DELTA, "500 + 30 should be 530");
    }

    @Test
    @DisplayName("Changing the field type changes the fee")
    void testChangeFieldType() {
        football.setFieldType("Artificial turf");
        assertEquals("Artificial turf", football.getFieldType());
        assertEquals(530, football.calculateFee(), DELTA, "the grass fee should be removed");
    }

    @Test
    @DisplayName("getPrice() returns the base price without extra fees")
    void testGetPrice() {
        assertEquals(500, football.getPrice(), DELTA);
    }

    // ---------------------------------------------------------------
    // Team information
    // ---------------------------------------------------------------

    @Test
    @DisplayName("A new football activity has the right default values")
    void testDefaultValues() {
        assertAll("football defaults",
                () -> assertEquals(11, football.getTeamSize(), "default team size is 11"),
                () -> assertEquals(2, football.getNumberOfTeams(), "22 places / 11 players = 2 teams"),
                () -> assertEquals(SportType.FOOTBALL, football.getSportType()),
                () -> assertEquals("120 min x 3 sessions/week", football.trainingDuration()),
                () -> assertEquals(22, football.getAvailableSlots()),
                () -> assertNull(football.getCoach(), "no coach at the start"));
    }

    @Test
    @DisplayName("Smaller teams give more teams")
    void testNumberOfTeamsWithSmallTeams() {
        football.setTeamSize(5);
        assertEquals(4, football.getNumberOfTeams(), "22 / 5 = 4 full teams");
    }

    // ---------------------------------------------------------------
    // Participants
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Adding a participant takes one place")
    void testAddParticipant() throws ActivityFullException {
        football.addParticipant(member);
        assertAll("after adding one member",
                () -> assertEquals(1, football.getParticipantsCount()),
                () -> assertEquals(21, football.getAvailableSlots()),
                () -> assertTrue(football.getParticipants().contains(member)));
    }

    @RepeatedTest(3)
    @DisplayName("Adding the same member twice only counts once")
    void testAddSameMemberTwice() throws ActivityFullException {
        football.addParticipant(member);
        football.addParticipant(member);
        assertEquals(1, football.getParticipantsCount());
    }

    @Test
    @DisplayName("Adding a member to a full activity throws ActivityFullException")
    void testActivityFull() throws ActivityFullException {
        Football small = new Football(6, "Mini Football", 300, 1, 1, "Artificial turf");
        small.addParticipant(member);
        assertFalse(small.hasAvailableSlots());

        Member other = new Member(1002, "Youssef Adel", 16, "01022223333", "youssef@mail.com",
                SkillLevel.BEGINNER, MembershipType.BASIC, false);
        Exception exception = assertThrows(ActivityFullException.class,
                () -> small.addParticipant(other));
        assertEquals("Mini Football is full (1/1).", exception.getMessage());
    }

    @Test
    @DisplayName("Removing a participant frees the place")
    void testRemoveParticipant() throws ActivityFullException {
        football.addParticipant(member);
        football.removeParticipant(member);
        assertEquals(22, football.getAvailableSlots());
    }

    // ---------------------------------------------------------------
    // Coach
    // ---------------------------------------------------------------

    @Test
    @DisplayName("A football coach can be assigned")
    void testAssignFootballCoach() throws InvalidAssignmentException {
        football.assignCoach(footballCoach);
        assertEquals(footballCoach, football.getCoach());
        assertTrue(footballCoach.getAssignedActivities().contains(football));
    }

    @Test
    @DisplayName("A swimming coach cannot coach football")
    void testAssignWrongCoach() {
        assertThrows(InvalidAssignmentException.class,
                () -> football.assignCoach(swimmingCoach));
        assertNull(football.getCoach(), "the activity should still have no coach");
    }

    @Test
    @DisplayName("Removing the coach leaves the activity without a coach")
    void testRemoveCoach() throws InvalidAssignmentException {
        football.assignCoach(footballCoach);
        football.removeCoach();
        assertAll("after removing the coach",
                () -> assertNull(football.getCoach()),
                () -> assertFalse(footballCoach.getAssignedActivities().contains(football)));
    }

    // ---------------------------------------------------------------
    // Sorting
    // ---------------------------------------------------------------

    @Test
    @DisplayName("compareTo puts the cheaper activity first")
    void testCompareTo() {
        Football cheaper = new Football(7, "Football Kids", 350, 22, "Artificial turf");
        assertTrue(cheaper.compareTo(football) < 0, "350 should come before 500");
        assertTrue(football.compareTo(cheaper) > 0, "500 should come after 350");
        assertEquals(0, football.compareTo(football));
    }

    // ---------------------------------------------------------------
    // Invalid input
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Team size bigger than the capacity is not allowed")
    void testTeamSizeBiggerThanCapacity() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> football.setTeamSize(30));
        assertEquals("Team size (30) cannot exceed capacity (22).", exception.getMessage());
    }

    @Test
    @DisplayName("Wrong constructor values throw IllegalArgumentException")
    void testInvalidConstructorArguments() {
        assertAll("invalid football activities",
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(0, "Football", 500, 22, "Natural grass"), "id must be positive"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(8, "", 500, 22, "Natural grass"), "name is required"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(8, "Football", -1, 22, "Natural grass"), "price cannot be negative"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(8, "Football", 500, 0, "Natural grass"), "capacity must be positive"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(8, "Football", 500, 22, ""), "field type is required"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Football(8, "Football", 500, 5, "Natural grass"), "team of 11 > 5 places"));
    }
}
