package sportsclub.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.util.Validator;

/**
 * A coach who trains one sport (their speciality) and can lead several activities of it.
 */
public class Coach extends Person {

    /** Extra monthly bonus per year of experience (used in {@link #calculateMonthlyPay()}). */
    public static final double EXPERIENCE_BONUS_PER_YEAR = 150.0;

    private SportType specialitySport;
    private int yearsOfExperience;
    private double salary;             // base monthly salary
    private int workingHours;          // maximum working hours per week
    private boolean privateSessions;   // does the coach offer private sessions?
    private final List<SportsActivity> assignedActivities = new ArrayList<>();

    public Coach(int id, String name, int age, String phone, String email,
                 SportType specialitySport, int yearsOfExperience, double salary,
                 int workingHours, boolean privateSessions) {
        super(id, name, age, phone, email);
        setSpecialitySport(specialitySport);
        setYearsOfExperience(yearsOfExperience);
        setSalary(salary);
        setWorkingHours(workingHours);
        this.privateSessions = privateSessions;
    }

    @Override
    public String getRole() {
        return "Coach";
    }

    /** @return true if this coach is qualified for the given activity. */
    public boolean canCoach(SportsActivity activity) {
        return activity != null && activity.getSportType() == specialitySport;
    }

    /**
     * Adds an activity to this coach's list.
     *
     * @throws InvalidAssignmentException if the activity is not the coach's speciality
     */
    public void assignActivity(SportsActivity activity) throws InvalidAssignmentException {
        if (!canCoach(activity)) {
            throw new InvalidAssignmentException(getName() + " specialises in " + specialitySport
                    + " and cannot coach " + (activity == null ? "null" : activity.getSportName()) + ".");
        }
        if (!assignedActivities.contains(activity)) {
            assignedActivities.add(activity);
        }
    }

    public void unassignActivity(SportsActivity activity) {
        assignedActivities.remove(activity);
    }

    /** Base salary plus an experience bonus. */
    public double calculateMonthlyPay() {
        return salary + yearsOfExperience * EXPERIENCE_BONUS_PER_YEAR;
    }

    /** @return true if the coach offers private sessions. */
    public boolean hasPrivateSessions() {
        return privateSessions;
    }

    public void setPrivateSessions(boolean privateSessions) {
        this.privateSessions = privateSessions;
    }

    @Override
    public String getDetails() {
        StringBuilder sb = new StringBuilder(basicDetails());
        sb.append(String.format("%n    Speciality: %s | Experience: %d yrs | Salary: %.2f (pay %.2f)"
                        + " | Max hours/week: %d | Private sessions: %s",
                specialitySport, yearsOfExperience, salary, calculateMonthlyPay(), workingHours,
                privateSessions ? "Yes" : "No"));
        sb.append("\n    Coaching: ");
        if (assignedActivities.isEmpty()) {
            sb.append("none");
        } else {
            for (int i = 0; i < assignedActivities.size(); i++) {
                sb.append(i == 0 ? "" : ", ").append(assignedActivities.get(i).getSportName());
            }
        }
        return sb.toString();
    }

    // ---------- getters & setters ----------

    public SportType getSpecialitySport() {
        return specialitySport;
    }

    public void setSpecialitySport(SportType specialitySport) {
        this.specialitySport = Validator.requireNonNull(specialitySport, "Speciality sport");
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = Validator.requireNonNegative(yearsOfExperience, "Years of experience");
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = Validator.requireNonNegative(salary, "Salary");
    }

    public int getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(int workingHours) {
        this.workingHours = Validator.requireRange(workingHours, 1, 60, "Working hours");
    }

    public List<SportsActivity> getAssignedActivities() {
        return Collections.unmodifiableList(assignedActivities);
    }
}
