package sportsclub.schedule;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

import sportsclub.activity.SportsActivity;
import sportsclub.interfaces.Displayable;
import sportsclub.model.Coach;
import sportsclub.util.Validator;

/**
 * One weekly training slot of a sports activity, e.g. "Swimming, Monday 16:00-17:00, Pool A".
 * Schedules are sorted by day, then start time (natural ordering).
 */
public class Schedule implements Comparable<Schedule>, Displayable {

    private final int scheduleId;
    private SportsActivity activity;
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;

    public Schedule(int scheduleId, SportsActivity activity, DayOfWeek day,
                    LocalTime startTime, LocalTime endTime, String location) {
        this.scheduleId = Validator.requirePositive(scheduleId, "Schedule ID");
        this.activity = Validator.requireNonNull(activity, "Activity");
        this.day = Validator.requireNonNull(day, "Day");
        this.startTime = Validator.requireNonNull(startTime, "Start time");
        this.endTime = Validator.requireNonNull(endTime, "End time");
        this.location = Validator.requireText(location, "Location");
        if (!isValid()) {
            throw new IllegalArgumentException("Invalid schedule: start time " + startTime
                    + " must be before end time " + endTime + ".");
        }
    }

    /** @return true if all fields are set and the start time is before the end time. */
    public boolean isValid() {
        return activity != null && day != null && startTime != null && endTime != null
                && location != null && startTime.isBefore(endTime);
    }

    /** @return true if both schedules are on the same day and their time ranges overlap. */
    public boolean hasTimeConflict(Schedule other) {
        if (other == null || day != other.day) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    /**
     * A real clash: same time AND they share something that cannot be in two places at once -
     * the location, the activity, or the coach.
     */
    public boolean conflictsWith(Schedule other) {
        if (!hasTimeConflict(other) || this.equals(other)) {
            return false;
        }
        boolean sameLocation = location.equalsIgnoreCase(other.location);
        boolean sameActivity = activity.equals(other.activity);
        Coach c1 = activity.getCoach();
        Coach c2 = other.activity.getCoach();
        boolean sameCoach = c1 != null && c1.equals(c2);
        return sameLocation || sameActivity || sameCoach;
    }

    /** @return session length in minutes. */
    public long getDurationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }

    public void displaySchedule() {
        displayInfo();
    }

    @Override
    public String getDetails() {
        return String.format("[Schedule #%d] %-9s %s-%s | %-22s | %s | Coach: %s",
                scheduleId, day, startTime, endTime, activity.getSportName(), location,
                activity.getCoach() == null ? "not assigned" : activity.getCoach().getName());
    }

    /** Natural ordering: by day of week, then start time. */
    @Override
    public int compareTo(Schedule other) {
        int result = day.compareTo(other.day);
        if (result == 0) {
            result = startTime.compareTo(other.startTime);
        }
        return result != 0 ? result : Integer.compare(scheduleId, other.scheduleId);
    }

    // ---------- getters & setters ----------

    public int getScheduleId() {
        return scheduleId;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public void setActivity(SportsActivity activity) {
        this.activity = Validator.requireNonNull(activity, "Activity");
    }

    public DayOfWeek getDay() {
        return day;
    }

    public void setDay(DayOfWeek day) {
        this.day = Validator.requireNonNull(day, "Day");
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    /** Changes both times together so the schedule can never be left in an invalid state. */
    public void setTimes(LocalTime startTime, LocalTime endTime) {
        Validator.requireNonNull(startTime, "Start time");
        Validator.requireNonNull(endTime, "End time");
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = Validator.requireText(location, "Location");
    }

    // ---------- Object methods ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Schedule)) {
            return false;
        }
        return scheduleId == ((Schedule) o).scheduleId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(scheduleId);
    }

    @Override
    public String toString() {
        return String.format("%s %s-%s %s", day, startTime, endTime, activity.getSportName());
    }
}
