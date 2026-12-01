package com.cse.sportsclub.service;

import com.cse.sportsclub.exception.CapacityExceededException;
import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.DuplicateEntityException;
import com.cse.sportsclub.exception.EntityNotFoundException;
import com.cse.sportsclub.exception.PaymentException;
import com.cse.sportsclub.exception.ScheduleConflictException;
import com.cse.sportsclub.exception.ValidationException;
import com.cse.sportsclub.model.Coach;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.EnrollmentStatus;
import com.cse.sportsclub.model.FitnessClass;
import com.cse.sportsclub.model.IndividualSport;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.MemberStatus;
import com.cse.sportsclub.model.Payment;
import com.cse.sportsclub.model.PaymentMethod;
import com.cse.sportsclub.model.Role;
import com.cse.sportsclub.model.Schedule;
import com.cse.sportsclub.model.SportsActivity;
import com.cse.sportsclub.model.TeamSport;
import com.cse.sportsclub.model.User;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The single entry point of the business layer: it owns every collection of the
 * club and enforces the rules (unique identifiers, capacity, schedule conflicts,
 * payment limits). The JavaFX layer never touches an entity list directly.
 */
public class ClubManager implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Member> members = new ArrayList<>();
    private final List<Coach> coaches = new ArrayList<>();
    private final List<SportsActivity> activities = new ArrayList<>();
    private final List<Schedule> schedules = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<User> users = new ArrayList<>();

    private int memberCounter;
    private int coachCounter;
    private int activityCounter;
    private int scheduleCounter;
    private int enrollmentCounter;
    private int paymentCounter;

    // ------------------------------------------------------------------
    // Users
    // ------------------------------------------------------------------

    public List<User> getUsers() {
        return List.copyOf(users);
    }

    void addUser(User user) {
        users.add(user);
    }

    // ------------------------------------------------------------------
    // Members
    // ------------------------------------------------------------------

    public List<Member> getMembers() {
        return List.copyOf(members);
    }

    public Member addMember(String fullName, String email, String phone, LocalDate joinDate)
            throws ValidationException, DuplicateEntityException {
        String name = Validators.requireText(fullName, "Full name");
        String mail = Validators.requireEmail(email);
        String tel = Validators.requirePhone(phone);
        LocalDate joined = Validators.requireNotFuture(joinDate, "Join date");

        boolean duplicated = members.stream()
                .anyMatch(m -> m.getEmail().equalsIgnoreCase(mail));
        if (duplicated) {
            throw new DuplicateEntityException("Member", mail);
        }

        Member member = new Member(String.format("M-%03d", ++memberCounter), name, mail, tel,
                joined, MemberStatus.ACTIVE);
        members.add(member);
        return member;
    }

    public void updateMember(Member member, String fullName, String email, String phone,
                             MemberStatus status) throws ValidationException, DuplicateEntityException {
        String mail = Validators.requireEmail(email);
        boolean duplicated = members.stream()
                .anyMatch(m -> !m.equals(member) && m.getEmail().equalsIgnoreCase(mail));
        if (duplicated) {
            throw new DuplicateEntityException("Member", mail);
        }
        member.setFullName(Validators.requireText(fullName, "Full name"));
        member.setEmail(mail);
        member.setPhone(Validators.requirePhone(phone));
        member.setStatus(status);
    }

    public void removeMember(String memberId) throws ClubException {
        Member member = findMember(memberId);
        boolean hasActive = enrollments.stream()
                .anyMatch(e -> e.getMember().equals(member) && e.getStatus() == EnrollmentStatus.ACTIVE);
        if (hasActive) {
            throw new ClubException("Member " + member.getFullName()
                    + " still has active subscriptions. Cancel them first.");
        }
        members.remove(member);
    }

    public Member findMember(String memberId) throws EntityNotFoundException {
        return members.stream()
                .filter(m -> m.getId().equalsIgnoreCase(memberId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
    }

    public List<Member> findMembersByName(String query) {
        if (query == null || query.isBlank()) {
            return getMembers();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Member> result = new ArrayList<>();
        for (Member m : members) {
            if (m.getFullName().toLowerCase(Locale.ROOT).contains(needle)
                    || m.getId().toLowerCase(Locale.ROOT).contains(needle)
                    || m.getEmail().toLowerCase(Locale.ROOT).contains(needle)) {
                result.add(m);
            }
        }
        return result;
    }

    public List<Member> getMembersSorted(Comparator<Member> order) {
        return ActivitySorter.sort(members, order);
    }

    // ------------------------------------------------------------------
    // Coaches
    // ------------------------------------------------------------------

    public List<Coach> getCoaches() {
        return List.copyOf(coaches);
    }

    public Coach addCoach(String fullName, String email, String phone, String specialization,
                          double monthlySalary, LocalDate hireDate)
            throws ValidationException, DuplicateEntityException {
        String name = Validators.requireText(fullName, "Full name");
        String mail = Validators.requireEmail(email);
        String tel = Validators.requirePhone(phone);
        String spec = Validators.requireText(specialization, "Specialization");
        Validators.requirePositive(monthlySalary, "Monthly salary");
        LocalDate hired = Validators.requireNotFuture(hireDate, "Hire date");

        boolean duplicated = coaches.stream().anyMatch(c -> c.getEmail().equalsIgnoreCase(mail));
        if (duplicated) {
            throw new DuplicateEntityException("Coach", mail);
        }

        Coach coach = new Coach(String.format("C-%03d", ++coachCounter), name, mail, tel,
                spec, monthlySalary, hired);
        coaches.add(coach);
        return coach;
    }

    public void updateCoach(Coach coach, String fullName, String email, String phone,
                            String specialization, double monthlySalary)
            throws ValidationException, DuplicateEntityException {
        String mail = Validators.requireEmail(email);
        boolean duplicated = coaches.stream()
                .anyMatch(c -> !c.equals(coach) && c.getEmail().equalsIgnoreCase(mail));
        if (duplicated) {
            throw new DuplicateEntityException("Coach", mail);
        }
        coach.setFullName(Validators.requireText(fullName, "Full name"));
        coach.setEmail(mail);
        coach.setPhone(Validators.requirePhone(phone));
        coach.setSpecialization(Validators.requireText(specialization, "Specialization"));
        coach.setMonthlySalary(Validators.requirePositive(monthlySalary, "Monthly salary"));
    }

    public void removeCoach(String coachId) throws ClubException {
        Coach coach = findCoach(coachId);
        boolean assigned = activities.stream()
                .anyMatch(a -> coach.equals(a.getCoach()));
        if (assigned) {
            throw new ClubException("Coach " + coach.getFullName()
                    + " is assigned to an activity. Reassign the activity first.");
        }
        coaches.remove(coach);
    }

    public Coach findCoach(String coachId) throws EntityNotFoundException {
        return coaches.stream()
                .filter(c -> c.getId().equalsIgnoreCase(coachId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Coach", coachId));
    }

    public List<Coach> getCoachesSorted(Comparator<Coach> order) {
        return ActivitySorter.sort(coaches, order);
    }

    // ------------------------------------------------------------------
    // Activities
    // ------------------------------------------------------------------

    public List<SportsActivity> getActivities() {
        return List.copyOf(activities);
    }

    /**
     * Every activity list shown by the application goes through this method,
     * which delegates to the generic sort helper.
     */
    public List<SportsActivity> getActivitiesSorted(Comparator<SportsActivity> order) {
        return ActivitySorter.sort(activities, order);
    }

    public List<SportsActivity> getActivitiesSortedByName() {
        return ActivitySorter.sort(activities);
    }

    public TeamSport addTeamSport(String name, double baseFee, int capacity, String room,
                                  Coach coach, int teamSize, String league) throws ClubException {
        validateActivity(name, baseFee, capacity, room, coach);
        TeamSport activity = new TeamSport(String.format("A-%03d", ++activityCounter),
                name.trim(), baseFee, capacity, room.trim(), coach,
                Validators.requireRange(teamSize, 2, 30, "Team size"),
                Validators.requireText(league, "League"));
        activities.add(activity);
        return activity;
    }

    public IndividualSport addIndividualSport(String name, double baseFee, int capacity, String room,
                                              Coach coach, int sessionMinutes, String level)
            throws ClubException {
        validateActivity(name, baseFee, capacity, room, coach);
        IndividualSport activity = new IndividualSport(String.format("A-%03d", ++activityCounter),
                name.trim(), baseFee, capacity, room.trim(), coach,
                Validators.requireRange(sessionMinutes, 15, 180, "Session length"),
                Validators.requireText(level, "Level"));
        activities.add(activity);
        return activity;
    }

    public FitnessClass addFitnessClass(String name, double baseFee, int capacity, String room,
                                        Coach coach, int sessionsPerWeek, String intensity)
            throws ClubException {
        validateActivity(name, baseFee, capacity, room, coach);
        FitnessClass activity = new FitnessClass(String.format("A-%03d", ++activityCounter),
                name.trim(), baseFee, capacity, room.trim(), coach,
                Validators.requireRange(sessionsPerWeek, 1, 7, "Sessions per week"),
                Validators.requireText(intensity, "Intensity"));
        activities.add(activity);
        return activity;
    }

    private void validateActivity(String name, double baseFee, int capacity, String room, Coach coach)
            throws ClubException {
        String cleanName = Validators.requireText(name, "Activity name");
        Validators.requirePositive(baseFee, "Base fee");
        Validators.requireRange(capacity, 1, 200, "Capacity");
        Validators.requireText(room, "Room");
        if (coach == null) {
            throw new ValidationException("Coach", "Select a coach for the activity.");
        }
        boolean duplicated = activities.stream()
                .anyMatch(a -> a.getName().equalsIgnoreCase(cleanName)
                        && a.getCoach() != null && a.getCoach().equals(coach));
        if (duplicated) {
            throw new DuplicateEntityException("Activity", cleanName + " / " + coach.getFullName());
        }
    }

    public void updateActivity(SportsActivity activity, String name, double baseFee, int capacity,
                               String room, Coach coach) throws ClubException {
        validateActivity(name, baseFee, capacity, room, coach);
        activity.setName(name.trim());
        activity.setBaseMonthlyFee(baseFee);
        activity.setCapacity(capacity);
        activity.setRoom(room.trim());
        activity.setCoach(coach);
    }

    public void removeActivity(String activityId) throws ClubException {
        SportsActivity activity = findActivity(activityId);
        boolean hasEnrollments = enrollments.stream()
                .anyMatch(e -> e.getActivity().equals(activity) && e.getStatus() == EnrollmentStatus.ACTIVE);
        if (hasEnrollments) {
            throw new ClubException("Activity \"" + activity.getName()
                    + "\" still has active members. Cancel the subscriptions first.");
        }
        schedules.removeIf(s -> activity.equals(s.getActivity()));
        activities.remove(activity);
    }

    public SportsActivity findActivity(String activityId) throws EntityNotFoundException {
        return activities.stream()
                .filter(a -> a.getActivityId().equalsIgnoreCase(activityId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Activity", activityId));
    }

    // ------------------------------------------------------------------
    // Schedules
    // ------------------------------------------------------------------

    public List<Schedule> getSchedules() {
        return List.copyOf(schedules);
    }

    public Schedule addSchedule(SportsActivity activity, DayOfWeek day, LocalTime start,
                                LocalTime end, String room) throws ClubException {
        if (activity == null) {
            throw new ValidationException("Activity", "Select an activity.");
        }
        LocalTime startTime = Validators.requireTimeRange(start, end);
        String cleanRoom = Validators.requireText(room, "Room");
        Schedule candidate = new Schedule(String.format("S-%03d", scheduleCounter + 1),
                activity, day, startTime, end, cleanRoom);

        for (Schedule existing : schedules) {
            if (existing.conflictsWith(candidate)) {
                throw new ScheduleConflictException(cleanRoom,
                        existing.getActivity().getName() + " already runs "
                                + existing.getStartTime() + "-" + existing.getEndTime()
                                + " on " + existing.getDay() + ".");
            }
        }
        scheduleCounter++;
        schedules.add(candidate);
        return candidate;
    }

    public void removeSchedule(String scheduleId) throws EntityNotFoundException {
        Schedule schedule = schedules.stream()
                .filter(s -> s.getScheduleId().equalsIgnoreCase(scheduleId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Schedule", scheduleId));
        schedules.remove(schedule);
    }

    public List<Schedule> getSchedulesSorted() {
        List<Schedule> copy = new ArrayList<>(schedules);
        copy.sort(Comparator.comparing(Schedule::getDay)
                .thenComparing(Schedule::getStartTime));
        return copy;
    }

    // ------------------------------------------------------------------
    // Enrollments
    // ------------------------------------------------------------------

    public List<Enrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }

    public Enrollment enroll(Member member, SportsActivity activity) throws ClubException {
        if (member == null || activity == null) {
            throw new ValidationException("Enrollment", "Select both a member and an activity.");
        }
        if (!member.isActive()) {
            throw new ClubException("Member " + member.getFullName()
                    + " is " + member.getStatus() + " and cannot be enrolled.");
        }
        boolean alreadyEnrolled = enrollments.stream()
                .anyMatch(e -> e.getMember().equals(member)
                        && e.getActivity().equals(activity)
                        && e.getStatus() == EnrollmentStatus.ACTIVE);
        if (alreadyEnrolled) {
            throw new DuplicateEntityException("Enrollment",
                    member.getFullName() + " / " + activity.getName());
        }
        if (countActiveEnrollments(activity) >= activity.getCapacity()) {
            throw new CapacityExceededException(activity.getName(), activity.getCapacity());
        }
        Enrollment enrollment = new Enrollment(String.format("E-%03d", ++enrollmentCounter),
                member, activity, LocalDate.now());
        enrollments.add(enrollment);
        return enrollment;
    }

    public void cancelEnrollment(String enrollmentId) throws EntityNotFoundException {
        Enrollment enrollment = findEnrollment(enrollmentId);
        enrollment.cancel();
    }

    public Enrollment findEnrollment(String enrollmentId) throws EntityNotFoundException {
        return enrollments.stream()
                .filter(e -> e.getEnrollmentId().equalsIgnoreCase(enrollmentId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Enrollment", enrollmentId));
    }

    public int countActiveEnrollments(SportsActivity activity) {
        int count = 0;
        for (Enrollment e : enrollments) {
            if (e.getActivity().equals(activity) && e.getStatus() == EnrollmentStatus.ACTIVE) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------
    // Payments
    // ------------------------------------------------------------------

    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    /**
     * Applies a payment to a subscription and stores the receipt.
     *
     * @throws EntityNotFoundException when the subscription does not exist
     * @throws PaymentException        when the amount is invalid
     */
    public Payment recordPayment(String enrollmentId, double amount, PaymentMethod method, String note)
            throws ClubException {
        Enrollment enrollment = findEnrollment(enrollmentId);
        enrollment.recordPayment(amount);
        Payment payment = new Payment(String.format("P-%04d", ++paymentCounter),
                enrollment.getMember(), enrollment.getEnrollmentId(), amount,
                LocalDate.now(), method, note);
        payments.add(payment);
        return payment;
    }

    public List<Payment> getPaymentsSorted() {
        List<Payment> copy = new ArrayList<>(payments);
        copy.sort(Comparator.comparing(Payment::getPaymentDate).reversed()
                .thenComparing(Payment::getPaymentId));
        return copy;
    }

    public List<Payment> getPaymentsOfMember(String memberId) {
        List<Payment> result = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getMemberId().equalsIgnoreCase(memberId)) {
                result.add(p);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Statistics for the dashboard and the report
    // ------------------------------------------------------------------

    public long countActiveMembers() {
        return members.stream().filter(Member::isActive).count();
    }

    public long countActiveEnrollments() {
        return enrollments.stream().filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE).count();
    }

    public long countAdmins() {
        return users.stream().filter(u -> u.getRole() == Role.ADMIN).count();
    }

    public double totalRevenue() {
        return payments.stream().mapToDouble(Payment::getAmount).sum();
    }

    public double outstandingBalance() {
        return enrollments.stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                .mapToDouble(Enrollment::getBalance)
                .sum();
    }

    public double monthlyPayroll() {
        return coaches.stream().mapToDouble(Coach::getMonthlySalary).sum();
    }

    /** Activity name to number of active subscriptions, ordered by activity name. */
    public Map<String, Long> enrollmentsByActivity() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (SportsActivity activity : getActivitiesSortedByName()) {
            stats.put(activity.getName(), (long) countActiveEnrollments(activity));
        }
        return stats;
    }

    /** Full text report used by the Reports screen and the PDF export. */
    public String buildTextReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("SPORTS CLUB MANAGEMENT SYSTEM - REPORT\n");
        sb.append("Generated: ").append(LocalDate.now()).append("\n\n");

        sb.append("1. MEMBERS (").append(members.size()).append(")\n");
        sb.append(String.format("%-8s %-24s %-30s %-14s %-12s %s%n",
                "ID", "Name", "Email", "Phone", "Status", "Joined"));
        ActivitySorter.sort(members, Comparator.comparing(Member::getFullName, String.CASE_INSENSITIVE_ORDER))
                .forEach(m -> sb.append(m.reportLine()).append('\n'));

        sb.append("\n2. COACHES (").append(coaches.size()).append(")\n");
        sb.append(String.format("%-8s %-24s %-30s %-14s %-18s %s%n",
                "ID", "Name", "Email", "Phone", "Specialization", "Salary"));
        coaches.forEach(c -> sb.append(c.reportLine()).append('\n'));

        sb.append("\n3. ACTIVITIES (").append(activities.size())
                .append(") - sorted by name\n");
        sb.append(String.format("%-8s %-24s %-10s %-10s %8s %6s %-14s%n",
                "ID", "Name", "Category", "Coach", "Fee", "Cap.", "Room"));
        getActivitiesSortedByName().forEach(a -> sb.append(a.reportLine()).append('\n'));

        sb.append("\n4. SCHEDULES (").append(schedules.size()).append(")\n");
        for (Schedule s : getSchedulesSorted()) {
            sb.append(s.reportLine()).append('\n');
        }

        sb.append("\n5. SUBSCRIPTIONS (").append(enrollments.size()).append(")\n");
        for (Enrollment e : enrollments) {
            sb.append(e.reportLine()).append('\n');
        }

        sb.append("\n6. PAYMENTS (").append(payments.size()).append(")\n");
        for (Payment p : getPaymentsSorted()) {
            sb.append(p.reportLine()).append('\n');
        }

        sb.append("\n7. SUMMARY\n");
        sb.append(String.format("Active members      : %d%n", countActiveMembers()));
        sb.append(String.format("Active subscriptions: %d%n", countActiveEnrollments()));
        sb.append(String.format("Total revenue       : %.2f EGP%n", totalRevenue()));
        sb.append(String.format("Outstanding balance : %.2f EGP%n", outstandingBalance()));
        sb.append(String.format("Monthly payroll     : %.2f EGP%n", monthlyPayroll()));
        return sb.toString();
    }
}
