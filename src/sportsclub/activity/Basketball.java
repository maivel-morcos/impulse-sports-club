package sportsclub.activity;

import sportsclub.model.SportType;
import sportsclub.util.Validator;

/** Basketball activity. */
public class Basketball extends TeamSport {

    public static final int DEFAULT_TEAM_SIZE = 5;

    private int basketHeight;   // in centimetres (standard 305, lower for kids)

    public Basketball(int sportId, String sportName, double price, int capacity, int basketHeight) {
        this(sportId, sportName, price, capacity, DEFAULT_TEAM_SIZE, basketHeight);
    }

    public Basketball(int sportId, String sportName, double price, int capacity,
                      int teamSize, int basketHeight) {
        super(sportId, sportName, price, capacity, teamSize);
        setBasketHeight(basketHeight);
    }

    @Override
    public String trainingDuration() {
        return "90 min x 3 sessions/week";
    }

    @Override
    public String equipment() {
        return "Basketball, basketball shoes, team jersey";
    }

    @Override
    public SportType getSportType() {
        return SportType.BASKETBALL;
    }

    @Override
    protected String specificDetails() {
        return teamDetails() + String.format(" | Basket height: %d cm", basketHeight);
    }

    public int getBasketHeight() {
        return basketHeight;
    }

    public void setBasketHeight(int basketHeight) {
        this.basketHeight = Validator.requireRange(basketHeight, 150, 400, "Basket height");
    }
}
