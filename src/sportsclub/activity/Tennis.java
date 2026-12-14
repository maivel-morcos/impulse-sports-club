package sportsclub.activity;

import sportsclub.model.SportType;
import sportsclub.util.Validator;

/** Tennis activity. */
public class Tennis extends SportsActivity {

    /** Monthly rental charge when the club provides the racket and balls. */
    public static final double EQUIPMENT_RENTAL_FEE = 80.0;

    private boolean equipmentProvided;
    private String courtType;        // e.g. "Clay", "Hard", "Grass"

    public Tennis(int sportId, String sportName, double price, int capacity,
                  boolean equipmentProvided, String courtType) {
        super(sportId, sportName, price, capacity);
        this.equipmentProvided = equipmentProvided;
        setCourtType(courtType);
    }

    /** @return true if the club provides rackets and balls. */
    public boolean equipmentProvided() {
        return equipmentProvided;
    }

    public void setEquipmentProvided(boolean equipmentProvided) {
        this.equipmentProvided = equipmentProvided;
    }

    @Override
    public String trainingDuration() {
        return "90 min x 2 sessions/week";
    }

    @Override
    public String equipment() {
        return equipmentProvided ? "Racket and balls (provided by club), tennis shoes"
                                 : "Own racket and balls, tennis shoes";
    }

    @Override
    public SportType getSportType() {
        return SportType.TENNIS;
    }

    @Override
    public double calculateFee() {
        return getPrice() + (equipmentProvided ? EQUIPMENT_RENTAL_FEE : 0);
    }

    @Override
    protected String specificDetails() {
        return String.format("Court: %s | Equipment provided: %s",
                courtType, equipmentProvided ? "Yes" : "No");
    }

    public String getCourtType() {
        return courtType;
    }

    public void setCourtType(String courtType) {
        this.courtType = Validator.requireText(courtType, "Court type");
    }
}
