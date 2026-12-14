package sportsclub.service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import sportsclub.activity.SportsActivity;
import sportsclub.exceptions.ActivityFullException;
import sportsclub.exceptions.DuplicateEntityException;
import sportsclub.exceptions.EntityNotFoundException;
import sportsclub.exceptions.InvalidAssignmentException;
import sportsclub.exceptions.MemberNotEligibleException;
import sportsclub.exceptions.PaymentException;
import sportsclub.interfaces.Displayable;
import sportsclub.model.Coach;
import sportsclub.model.Member;
import sportsclub.model.SportType;
import sportsclub.payment.Payment;
import sportsclub.payment.PaymentMethod;
import sportsclub.payment.PaymentStatus;
import sportsclub.schedule.Schedule;
import sportsclub.util.GenericSort;
import sportsclub.util.Validator;

/**
 * Central manager (service / controller layer) of the sports club.
 * <p>
 * It owns all members, coaches, activities, schedules and payments and enforces the
 * business rules. The GUI only calls these methods and catches the checked exceptions
 * they declare (business errors) and {@link IllegalArgumentException} (bad input).
 */
public class SportsClub {

    private final String name;
    private final List<Member> members = new ArrayList<>();
    private final List<Coach> coaches = new ArrayList<>();
    private final List<SportsActivity> activities = new ArrayList<>();
    private final List<Schedule> schedules = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private int nextPaymentId = 1;

    public SportsClub(String name) {
        this.name = Validator.requireText(name, "Club name");
    }

    // =====================================================================
    // Members
    // =====================================================================

    public void addMember(Member member) throws DuplicateEntityException {
        Validator.requireNonNull(member, "Member");
        if (containsPersonId(member.getId())) {
            throw new DuplicateEntityException("A person with ID " + member.getId() + " already exists.");
        }
        if (isEmailInUse(member.getEmail(), member.getId())) {
            throw new DuplicateEntityException("The email " + member.getEmail() + " is already registered.");
        }
        members.add(member);
    }

    /**
     * Signs a member in with their membership ID and email.
     *
     * @throws EntityNotFoundException if no member has this ID and email
     */
    public Member authenticate(int memberId, String email) throws EntityNotFoundException {
        for (Member m : members) {
            if (m.getId() == memberId && m.getEmail().equalsIgnoreCase(email == null ? "" : email.trim())) {
                return m;
            }
        }
        throw new EntityNotFoundException("No member found with ID " + memberId + " and this email.");
    }

    /** @return true if another member (not {@code exceptMemberId}) already uses this email. */
    public boolean isEmailInUse(String email, int exceptMemberId) {
        for (Member m : members) {
            if (m.getId() != exceptMemberId && m.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    /** Removes a member, unregistering them from all activities and cancelling pending payments. */
    public void removeMember(int memberId) throws EntityNotFoundException, PaymentException {
        Member member = findMemberById(memberId);
        for (SportsActivity activity : new ArrayList<>(member.getRegisteredActivities())) {
            member.unregisterSport(activity);
        }
        for (Payment p : payments) {
            if (p.getMember().equals(member) && p.getStatus() == PaymentStatus.PENDING) {
                p.cancelPayment();
            }
        }
        members.remove(member);
    }

    public Member findMemberById(int memberId) throws EntityNotFoundException {
        for (Member m : members) {
            if (m.getId() == memberId) {
                return m;
            }
        }
        throw new EntityNotFoundException("No member with ID " + memberId + ".");
    }

    public List<Member> searchMembersByName(String text) {
        List<Member> result = new ArrayList<>();
        String key = text == null ? "" : text.trim().toLowerCase();
        for (Member m : members) {
            if (m.getName().toLowerCase().contains(key)) {
                result.add(m);
            }
        }
        return result;
    }

    // =====================================================================
    // Coaches
    // =====================================================================

    public void addCoach(Coach coach) throws DuplicateEntityException {
        Validator.requireNonNull(coach, "Coach");
        if (containsPersonId(coach.getId())) {
            throw new DuplicateEntityException("A person with ID " + coach.getId() + " already exists.");
        }
        coaches.add(coach);
    }

    /** Removes a coach; their activities become "coach not assigned". */
    public void removeCoach(int coachId) throws EntityNotFoundException {
        Coach coach = findCoachById(coachId);
        for (SportsActivity activity : new ArrayList<>(coach.getAssignedActivities())) {
            activity.removeCoach();
        }
        coaches.remove(coach);
    }

    public Coach findCoachById(int coachId) throws EntityNotFoundException {
        for (Coach c : coaches) {
            if (c.getId() == coachId) {
                return c;
            }
        }
        throw new EntityNotFoundException("No coach with ID " + coachId + ".");
    }

    public List<Coach> findCoachesBySport(SportType type) {
        List<Coach> result = new ArrayList<>();
        for (Coach c : coaches) {
            if (c.getSpecialitySport() == type) {
                result.add(c);
            }
        }
        return result;
    }

    /**
     * Assigns a coach to an activity.
     *
     * @throws InvalidAssignmentException if the speciality does not match, or the new weekly
     *                                    hours would exceed the coach's working hours
     */
    public void assignCoach(int coachId, int activityId)
            throws EntityNotFoundException, InvalidAssignmentException {
        Coach coach = findCoachById(coachId);
        SportsActivity activity = findActivityById(activityId);
        double totalHours = weeklyHoursOf(coach) + scheduledHoursOf(activity);
        if (!coach.getAssignedActivities().contains(activity) && totalHours > coach.getWorkingHours()) {
            throw new InvalidAssignmentException(String.format(
                    "%s would work %.1f h/week (max %d).", coach.getName(), totalHours, coach.getWorkingHours()));
        }
        activity.assignCoach(coach);
    }

    /** @return the total scheduled hours per week of all activities this coach leads. */
    public double weeklyHoursOf(Coach coach) {
        double hours = 0;
        for (SportsActivity a : coach.getAssignedActivities()) {
            hours += scheduledHoursOf(a);
        }
        return hours;
    }

    // =====================================================================
    // Sports activities
    // =====================================================================

    public void addActivity(SportsActivity activity) throws DuplicateEntityException {
        Validator.requireNonNull(activity, "Activity");
        for (SportsActivity a : activities) {
            if (a.getSportId() == activity.getSportId()) {
                throw new DuplicateEntityException("An activity with ID " + activity.getSportId() + " already exists.");
            }
        }
        activities.add(activity);
    }

    /** Removes an activity together with its schedules; pending payments are cancelled. */
    public void removeActivity(int activityId) throws EntityNotFoundException, PaymentException {
        SportsActivity activity = findActivityById(activityId);
        for (Member m : new ArrayList<>(activity.getParticipants())) {
            m.unregisterSport(activity);
        }
        for (Payment p : payments) {
            if (p.getActivity().equals(activity) && p.getStatus() == PaymentStatus.PENDING) {
                p.cancelPayment();
            }
        }
        activity.removeCoach();
        schedules.removeIf(s -> s.getActivity().equals(activity));
        activities.remove(activity);
    }

    public SportsActivity findActivityById(int activityId) throws EntityNotFoundException {
        for (SportsActivity a : activities) {
            if (a.getSportId() == activityId) {
                return a;
            }
        }
        throw new EntityNotFoundException("No activity with ID " + activityId + ".");
    }

    public List<SportsActivity> findActivitiesByType(SportType type) {
        List<SportsActivity> result = new ArrayList<>();
        for (SportsActivity a : activities) {
            if (a.getSportType() == type) {
                result.add(a);
            }
        }
        return result;
    }

    public List<SportsActivity> getAvailableActivities() {
        List<SportsActivity> result = new ArrayList<>();
        for (SportsActivity a : activities) {
            if (a.hasAvailableSlots()) {
                result.add(a);
            }
        }
        return result;
    }

    /**
     * Sorts the activities by price using the GENERIC sort method
     * ({@code GenericSort.sort(E[])}) and the {@code Comparable} implementation.
     */
    public SportsActivity[] getActivitiesSortedByPrice() {
        SportsActivity[] array = activities.toArray(new SportsActivity[0]);
        GenericSort.sort(array);
        return array;
    }

    /** Sorts the activities with any criterion, e.g. by name or by free slots. */
    public SportsActivity[] getActivitiesSorted(Comparator<? super SportsActivity> comparator) {
        SportsActivity[] array = activities.toArray(new SportsActivity[0]);
        GenericSort.sort(array, comparator);
        return array;
    }

    // =====================================================================
    // Registration & payments
    // =====================================================================

    /**
     * Registers a member in an activity and creates a PENDING payment for it.
     *
     * @return the payment the member has to pay
     */
    public Payment registerMemberToActivity(int memberId, int activityId)
            throws EntityNotFoundException, MemberNotEligibleException,
                   DuplicateEntityException, ActivityFullException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        member.registerSport(activity);
        Payment payment = new Payment(nextPaymentId++, member, activity);
        payments.add(payment);
        return payment;
    }

    /** Unregisters a member and cancels the related pending payments. */
    public void unregisterMemberFromActivity(int memberId, int activityId)
            throws EntityNotFoundException, PaymentException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        member.unregisterSport(activity);
        for (Payment p : payments) {
            if (p.getMember().equals(member) && p.getActivity().equals(activity)
                    && p.getStatus() == PaymentStatus.PENDING) {
                p.cancelPayment();
            }
        }
    }

    public Payment processPayment(int paymentId, PaymentMethod method)
            throws EntityNotFoundException, PaymentException {
        Payment payment = findPaymentById(paymentId);
        payment.processPayment(method);
        return payment;
    }

    public Payment cancelPayment(int paymentId) throws EntityNotFoundException, PaymentException {
        Payment payment = findPaymentById(paymentId);
        payment.cancelPayment();
        return payment;
    }

    public Payment findPaymentById(int paymentId) throws EntityNotFoundException {
        for (Payment p : payments) {
            if (p.getPaymentId() == paymentId) {
                return p;
            }
        }
        throw new EntityNotFoundException("No payment with ID " + paymentId + ".");
    }

    public List<Payment> getPaymentsOfMember(int memberId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        List<Payment> result = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getMember().equals(member)) {
                result.add(p);
            }
        }
        return result;
    }

    /** @return the sum of all PENDING payments of a member. */
    public double getOutstandingBalance(int memberId) throws EntityNotFoundException {
        double total = 0;
        for (Payment p : getPaymentsOfMember(memberId)) {
            if (p.getStatus() == PaymentStatus.PENDING) {
                total += p.getAmount();
            }
        }
        return total;
    }

    /** @return the sum of all COMPLETED payments. */
    public double getTotalRevenue() {
        double total = 0;
        for (Payment p : payments) {
            if (p.isPaid()) {
                total += p.getAmount();
            }
        }
        return total;
    }

    /** @return the sum of all PENDING payments in the club. */
    public double getTotalPending() {
        double total = 0;
        for (Payment p : payments) {
            if (p.getStatus() == PaymentStatus.PENDING) {
                total += p.getAmount();
            }
        }
        return total;
    }

    // =====================================================================
    // Schedules
    // =====================================================================

    /**
     * Adds a schedule after checking that the activity exists and that there is no clash
     * (same location, same activity or same coach at an overlapping time).
     *
     * @throws InvalidAssignmentException if the time slot clashes with another schedule or
     *                                    the coach would exceed their weekly working hours
     */
    public void addSchedule(Schedule schedule)
            throws EntityNotFoundException, DuplicateEntityException, InvalidAssignmentException {
        Validator.requireNonNull(schedule, "Schedule");
        findActivityById(schedule.getActivity().getSportId());     // must belong to the club
        for (Schedule s : schedules) {
            if (s.getScheduleId() == schedule.getScheduleId()) {
                throw new DuplicateEntityException("A schedule with ID " + schedule.getScheduleId() + " already exists.");
            }
            if (s.conflictsWith(schedule)) {
                throw new InvalidAssignmentException("Time slot not available: [" + schedule
                        + "] clashes with [" + s + "].");
            }
        }
        Coach coach = schedule.getActivity().getCoach();
        if (coach != null) {
            double hours = weeklyHoursOf(coach) + schedule.getDurationMinutes() / 60.0;
            if (hours > coach.getWorkingHours()) {
                throw new InvalidAssignmentException(String.format(
                        "%s would work %.1f h/week (max %d).", coach.getName(), hours, coach.getWorkingHours()));
            }
        }
        schedules.add(schedule);
    }

    public void removeSchedule(int scheduleId) throws EntityNotFoundException {
        if (!schedules.removeIf(s -> s.getScheduleId() == scheduleId)) {
            throw new EntityNotFoundException("No schedule with ID " + scheduleId + ".");
        }
    }

    /** @return all schedules sorted by day and time (generic sort on a List). */
    public List<Schedule> getWeeklySchedule() {
        List<Schedule> copy = new ArrayList<>(schedules);
        GenericSort.sort(copy);
        return copy;
    }

    public List<Schedule> getSchedulesForDay(DayOfWeek day) {
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : getWeeklySchedule()) {
            if (s.getDay() == day) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Schedule> getSchedulesForActivity(int activityId) {
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : getWeeklySchedule()) {
            if (s.getActivity().getSportId() == activityId) {
                result.add(s);
            }
        }
        return result;
    }

    /** @return the weekly timetable of a member (all sessions of all their activities). */
    public List<Schedule> getScheduleOfMember(int memberId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        List<Schedule> result = new ArrayList<>();
        for (Schedule s : getWeeklySchedule()) {
            if (member.isRegisteredIn(s.getActivity())) {
                result.add(s);
            }
        }
        return result;
    }

    // =====================================================================
    // ID generation (used by the GUI "Add" forms)
    // =====================================================================

    /** Members use IDs 1001, 1002, ... */
    public int generateMemberId() {
        int max = 1000;
        for (Member m : members) {
            max = Math.max(max, m.getId());
        }
        return max + 1;
    }

    /** Coaches use IDs 101, 102, ... */
    public int generateCoachId() {
        int max = 100;
        for (Coach c : coaches) {
            max = Math.max(max, c.getId());
        }
        return max + 1;
    }

    public int generateActivityId() {
        int max = 0;
        for (SportsActivity a : activities) {
            max = Math.max(max, a.getSportId());
        }
        return max + 1;
    }

    public int generateScheduleId() {
        int max = 0;
        for (Schedule s : schedules) {
            max = Math.max(max, s.getScheduleId());
        }
        return max + 1;
    }

    // =====================================================================
    // Display helpers (console)
    // =====================================================================

    public void displayAllMembers() {
        printAll("MEMBERS", members);
    }

    public void displayAllCoaches() {
        printAll("COACHES", coaches);
    }

    public void displayAllActivities() {
        printAll("SPORTS ACTIVITIES", activities);
    }

    public void displayAllPayments() {
        printAll("PAYMENTS", payments);
    }

    public void displayWeeklySchedule() {
        printAll("WEEKLY SCHEDULE", getWeeklySchedule());
    }

    private void printAll(String title, List<? extends Displayable> items) {
        System.out.println("---------- " + title + " (" + items.size() + ") ----------");
        for (Displayable d : items) {
            d.displayInfo();     // polymorphic call - each class prints itself
        }
    }

    // =====================================================================
    // Helpers & getters
    // =====================================================================

    private boolean containsPersonId(int id) {
        for (Member m : members) {
            if (m.getId() == id) {
                return true;
            }
        }
        for (Coach c : coaches) {
            if (c.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private double scheduledHoursOf(SportsActivity activity) {
        double minutes = 0;
        for (Schedule s : schedules) {
            if (s.getActivity().equals(activity)) {
                minutes += s.getDurationMinutes();
            }
        }
        return minutes / 60.0;
    }

    public String getName() {
        return name;
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Coach> getCoaches() {
        return Collections.unmodifiableList(coaches);
    }

    public List<SportsActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public List<Schedule> getSchedules() {
        return Collections.unmodifiableList(schedules);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
