package sportsclub.activity;

import sportsclub.util.Validator;

/**
 * Intermediate abstract class for sports played in teams
 * (Basketball, Volleyball, Football). It holds the shared {@code teamSize} field
 * so it is not repeated in three subclasses.
 */
public abstract class TeamSport extends SportsActivity {

    /** Monthly charge for the team kit (jersey, bibs). */
    public static final double TEAM_KIT_FEE = 30.0;

    private int teamSize;   // players per team on the field/court

    protected TeamSport(int sportId, String sportName, double price, int capacity, int teamSize) {
        super(sportId, sportName, price, capacity);
        setTeamSize(teamSize);
    }

    /** @return how many full teams can be formed at maximum capacity. */
    public int getNumberOfTeams() {
        return getCapacity() / teamSize;
    }

    @Override
    public double calculateFee() {
        return getPrice() + TEAM_KIT_FEE;
    }

    /** Shared part of the team-sport details. */
    protected String teamDetails() {
        return String.format("Team size: %d | Max teams: %d", teamSize, getNumberOfTeams());
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        Validator.requirePositive(teamSize, "Team size");
        if (teamSize > getCapacity()) {
            throw new IllegalArgumentException("Team size (" + teamSize
                    + ") cannot exceed capacity (" + getCapacity() + ").");
        }
        this.teamSize = teamSize;
    }
}
