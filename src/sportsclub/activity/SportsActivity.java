package sportsclub.activity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.interfaces.Displayable;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.SportType;
import sportsclub.util.Validator;

/**
 * Abstract superclass of every sport offered by the club.
 * <p>
 * Implements {@link Comparable} so activities can be sorted by price with the generic
 * sort method ({@code GenericSort.sort}), and {@link Displayable} so each subclass
 * describes itself polymorphically.
 */
public abstract class SportsActivity implements Comparable<SportsActivity>, Displayable {

    private final int sportId;
    private String sportName;
    private double price;            // base monthly price
    private int capacity;            // maximum number of participants
    private Coach coach;             // may be null until a coach is assigned
    private final List<Member> participants = new ArrayList<>();

    protected SportsActivity(int sportId, String sportName, double price, int capacity) {
        this.sportId = Validator.requirePositive(sportId, "Sport ID");
        setSportName(sportName);
        setPrice(price);
        this.capacity = Validator.requirePositive(capacity, "Capacity");
    }

    // ---------- abstract behaviour each sport must define ----------

    /** @return a description of the training length, e.g. "60 min x 3 sessions/week". */
    public abstract String trainingDuration();

    /** @return the equipment needed for this sport. */
    public abstract String equipment();

    /** @return which sport this is (used to match coaches). */
    public abstract SportType getSportType();

    /** @return sport-specific details appended to {@link #getDetails()}. */
    protected abstract String specificDetails();

    // ---------- common behaviour ----------

    /**
     * Monthly fee of this activity before membership discounts.
     * The default is the base price; subclasses override it to add sport-specific charges.
     */
    public double calculateFee() {
        return price;
    }

    public boolean hasAvailableSlots() {
        return participants.size() < capacity;
    }

    public int getAvailableSlots() {
        return capacity - participants.size();
    }

    /**
     * Adds a member to the participant list. Normally called through
     * {@link Member#registerSport(SportsActivity)} so both sides stay in sync.
     *
     * @throws ActivityFullException if there are no free slots
     */
    public void addParticipant(Member member) throws ActivityFullException {
        Validator.requireNonNull(member, "Member");
        if (participants.contains(member)) {
            return;
        }
        if (!hasAvailableSlots()) {
            throw new ActivityFullException(sportName + " is full (" + capacity + "/" + capacity + ").");
        }
        participants.add(member);
    }

    public void removeParticipant(Member member) {
        participants.remove(member);
    }

    /**
     * Assigns a coach to this activity (replacing the previous one).
     *
     * @throws InvalidAssignmentException if the coach's speciality does not match this sport
     */
    public void assignCoach(Coach newCoach) throws InvalidAssignmentException {
        Validator.requireNonNull(newCoach, "Coach");
        newCoach.assignActivity(this);          // validates the speciality
        if (coach != null && !coach.equals(newCoach)) {
            coach.unassignActivity(this);
        }
        coach = newCoach;
    }

    public void removeCoach() {
        if (coach != null) {
            coach.unassignActivity(this);
            coach = null;
        }
    }

    /** Natural ordering: by price, cheapest first (used by the generic sort). */
    @Override
    public int compareTo(SportsActivity other) {
        int result = Double.compare(this.price, other.price);
        return result != 0 ? result : Integer.compare(this.sportId, other.sportId);
    }

    /** Template method: common part + {@link #specificDetails()} from the subclass. */
    @Override
    public final String getDetails() {
        return String.format("[%s #%d] %s | Price: %.2f | Fee: %.2f | Slots: %d/%d | Coach: %s%n"
                        + "    Duration: %s | Equipment: %s%n    %s",
                getSportType(), sportId, sportName, price, calculateFee(),
                participants.size(), capacity, coach == null ? "not assigned" : coach.getName(),
                trainingDuration(), equipment(), specificDetails());
    }

    // ---------- getters & setters ----------

    public int getSportId() {
        return sportId;
    }

    public String getSportName() {
        return sportName;
    }

    public void setSportName(String sportName) {
        this.sportName = Validator.requireText(sportName, "Sport name");
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = Validator.requireNonNegative(price, "Price");
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        Validator.requirePositive(capacity, "Capacity");
        if (capacity < participants.size()) {
            throw new IllegalArgumentException("Capacity (" + capacity
                    + ") cannot be less than current participants (" + participants.size() + ").");
        }
        this.capacity = capacity;
    }

    public int getParticipantsCount() {
        return participants.size();
    }

    public List<Member> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public Coach getCoach() {
        return coach;
    }

    // ---------- Object methods ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SportsActivity)) {
            return false;
        }
        return sportId == ((SportsActivity) o).sportId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(sportId);
    }

    @Override
    public String toString() {
        return String.format("%s #%d - %s (%.2f)", getSportType(), sportId, sportName, price);
    }
}
