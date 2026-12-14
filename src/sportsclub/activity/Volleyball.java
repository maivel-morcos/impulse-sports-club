package sportsclub.activity;

import sportsclub.model.SportType;
import sportsclub.util.Validator;

/** Volleyball activity. */
public class Volleyball extends TeamSport {

    public static final int DEFAULT_TEAM_SIZE = 6;

    private int netHeight;   // in centimetres (men 243, women 224)

    public Volleyball(int sportId, String sportName, double price, int capacity, int netHeight) {
        this(sportId, sportName, price, capacity, DEFAULT_TEAM_SIZE, netHeight);
    }

    public Volleyball(int sportId, String sportName, double price, int capacity,
                      int teamSize, int netHeight) {
        super(sportId, sportName, price, capacity, teamSize);
        setNetHeight(netHeight);
    }

    @Override
    public String trainingDuration() {
        return "75 min x 3 sessions/week";
    }

    @Override
    public String equipment() {
        return "Volleyball, knee pads, indoor shoes";
    }

    @Override
    public SportType getSportType() {
        return SportType.VOLLEYBALL;
    }

    @Override
    protected String specificDetails() {
        return teamDetails() + String.format(" | Net height: %d cm", netHeight);
    }

    public int getNetHeight() {
        return netHeight;
    }

    public void setNetHeight(int netHeight) {
        this.netHeight = Validator.requireRange(netHeight, 150, 300, "Net height");
    }
}
