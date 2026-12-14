package sportsclub.activity;

import sportsclub.model.SportType;
import sportsclub.util.Validator;

/** Swimming activity. */
public class Swimming extends SportsActivity {

    /** Monthly charge added when a lifeguard is on duty. */
    public static final double LIFEGUARD_FEE = 50.0;

    private int poolDepth;          // in centimetres
    private boolean hasLifeGuard;
    private int noOfLanes;
    private int noOfPools;

    public Swimming(int sportId, String sportName, double price, int capacity,
                    int poolDepth, boolean hasLifeGuard, int noOfLanes, int noOfPools) {
        super(sportId, sportName, price, capacity);
        setPoolDepth(poolDepth);
        this.hasLifeGuard = hasLifeGuard;
        setNoOfLanes(noOfLanes);
        setNoOfPools(noOfPools);
    }

    @Override
    public String trainingDuration() {
        return "60 min x 3 sessions/week";
    }

    @Override
    public String equipment() {
        return poolDepth > 200 ? "Swimsuit, cap, goggles, fins" : "Swimsuit, cap, goggles";
    }

    @Override
    public SportType getSportType() {
        return SportType.SWIMMING;
    }

    @Override
    public double calculateFee() {
        return getPrice() + (hasLifeGuard ? LIFEGUARD_FEE : 0);
    }

    @Override
    protected String specificDetails() {
        return String.format("Pool depth: %d cm | Lifeguard: %s | Lanes: %d | Pools: %d",
                poolDepth, hasLifeGuard ? "Yes" : "No", noOfLanes, noOfPools);
    }

    public int getPoolDepth() {
        return poolDepth;
    }

    public void setPoolDepth(int poolDepth) {
        this.poolDepth = Validator.requirePositive(poolDepth, "Pool depth");
    }

    public boolean hasLifeGuard() {
        return hasLifeGuard;
    }

    public void setHasLifeGuard(boolean hasLifeGuard) {
        this.hasLifeGuard = hasLifeGuard;
    }

    public int getNoOfLanes() {
        return noOfLanes;
    }

    public void setNoOfLanes(int noOfLanes) {
        this.noOfLanes = Validator.requirePositive(noOfLanes, "Number of lanes");
    }

    public int getNoOfPools() {
        return noOfPools;
    }

    public void setNoOfPools(int noOfPools) {
        this.noOfPools = Validator.requirePositive(noOfPools, "Number of pools");
    }
}
