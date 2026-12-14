package sportsclub.activity;

import sportsclub.model.SportType;
import sportsclub.util.Validator;

/** Football (soccer) activity. */
public class Football extends TeamSport {

    public static final int DEFAULT_TEAM_SIZE = 11;

    /** Extra monthly charge for natural-grass field maintenance. */
    public static final double GRASS_FIELD_FEE = 40.0;

    private String fieldType;   // e.g. "Natural grass", "Artificial turf"

    public Football(int sportId, String sportName, double price, int capacity, String fieldType) {
        this(sportId, sportName, price, capacity, DEFAULT_TEAM_SIZE, fieldType);
    }

    public Football(int sportId, String sportName, double price, int capacity,
                    int teamSize, String fieldType) {
        super(sportId, sportName, price, capacity, teamSize);
        setFieldType(fieldType);
    }

    @Override
    public String trainingDuration() {
        return "120 min x 3 sessions/week";
    }

    @Override
    public String equipment() {
        return "Football, studs/boots, shin guards, team jersey";
    }

    @Override
    public SportType getSportType() {
        return SportType.FOOTBALL;
    }

    /** Team kit fee (from {@link TeamSport}) plus field maintenance for grass fields. */
    @Override
    public double calculateFee() {
        double fee = super.calculateFee();
        if (fieldType.toLowerCase().contains("grass") && !fieldType.toLowerCase().contains("artificial")) {
            fee += GRASS_FIELD_FEE;
        }
        return fee;
    }

    @Override
    protected String specificDetails() {
        return teamDetails() + " | Field: " + fieldType;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = Validator.requireText(fieldType, "Field type");
    }
}
