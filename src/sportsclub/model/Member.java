package sportsclub.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.MemberNotEligibleException;
import sportsclub.util.Validator;

/**
 * A club member who registers for sports activities and pays for them.
 */
public class Member extends Person {

    private SkillLevel skillLevel;
    private MembershipType membershipType;
    private boolean privateSessions;          // does the member want private (1-to-1) sessions?
    private ActivityStatus activityStatus;
    private final List<SportsActivity> registeredActivities = new ArrayList<>();

    public Member(int id, String name, int age, String phone, String email,
                  SkillLevel skillLevel, MembershipType membershipType, boolean privateSessions) {
        super(id, name, age, phone, email);
        setSkillLevel(skillLevel);
        setMembershipType(membershipType);
        this.privateSessions = privateSessions;
        this.activityStatus = ActivityStatus.ACTIVE;
    }

    @Override
    public String getRole() {
        return "Member";
    }

    /**
     * Registers this member in a sports activity.
     *
     * @return a confirmation message
     * @throws MemberNotEligibleException if the membership is not ACTIVE
     * @throws DuplicateEntityException   if already registered in this activity
     * @throws ActivityFullException      if the activity has no free slots
     */
    public String registerSport(SportsActivity activity)
            throws MemberNotEligibleException, DuplicateEntityException, ActivityFullException {
        Validator.requireNonNull(activity, "Activity");
        if (activityStatus != ActivityStatus.ACTIVE) {
            throw new MemberNotEligibleException(getName() + " cannot register: membership is "
                    + activityStatus + ".");
        }
        if (isRegisteredIn(activity)) {
            throw new DuplicateEntityException(getName() + " is already registered in "
                    + activity.getSportName() + ".");
        }
        activity.addParticipant(this);       // may throw ActivityFullException
        registeredActivities.add(activity);
        return getName() + " successfully registered in " + activity.getSportName() + ".";
    }

    /**
     * Removes this member from an activity.
     *
     * @throws EntityNotFoundException if the member is not registered in it
     */
    public void unregisterSport(SportsActivity activity) throws EntityNotFoundException {
        if (!registeredActivities.remove(activity)) {
            throw new EntityNotFoundException(getName() + " is not registered in "
                    + (activity == null ? "null" : activity.getSportName()) + ".");
        }
        activity.removeParticipant(this);
    }

    public boolean isRegisteredIn(SportsActivity activity) {
        return registeredActivities.contains(activity);
    }

    /** @return true if the member asked for private (1-to-1) sessions. */
    public boolean hasPrivateSessions() {
        return privateSessions;
    }

    public void setPrivateSessions(boolean privateSessions) {
        this.privateSessions = privateSessions;
    }

    public void suspend() {
        activityStatus = ActivityStatus.SUSPENDED;
    }

    public void activate() {
        activityStatus = ActivityStatus.ACTIVE;
    }

    @Override
    public String getDetails() {
        StringBuilder sb = new StringBuilder(basicDetails());
        sb.append(String.format("%n    Skill: %s | Membership: %s (%.0f%% off) | Private sessions: %s | Status: %s",
                skillLevel, membershipType, membershipType.getDiscountRate() * 100,
                privateSessions ? "Yes" : "No", activityStatus));
        sb.append("\n    Registered in: ");
        if (registeredActivities.isEmpty()) {
            sb.append("none");
        } else {
            for (int i = 0; i < registeredActivities.size(); i++) {
                sb.append(i == 0 ? "" : ", ").append(registeredActivities.get(i).getSportName());
            }
        }
        return sb.toString();
    }

    // ---------- getters & setters ----------

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) {
        this.skillLevel = Validator.requireNonNull(skillLevel, "Skill level");
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = Validator.requireNonNull(membershipType, "Membership type");
    }

    public ActivityStatus getActivityStatus() {
        return activityStatus;
    }

    public void setActivityStatus(ActivityStatus activityStatus) {
        this.activityStatus = Validator.requireNonNull(activityStatus, "Activity status");
    }

    /** @return a read-only view (the list can only change through register/unregister). */
    public List<SportsActivity> getRegisteredActivities() {
        return Collections.unmodifiableList(registeredActivities);
    }
}
