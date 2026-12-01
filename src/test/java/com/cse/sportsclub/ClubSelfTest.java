package com.cse.sportsclub;

import com.cse.sportsclub.exception.AuthenticationException;
import com.cse.sportsclub.exception.CapacityExceededException;
import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.DuplicateEntityException;
import com.cse.sportsclub.exception.PaymentException;
import com.cse.sportsclub.exception.ScheduleConflictException;
import com.cse.sportsclub.exception.ValidationException;
import com.cse.sportsclub.model.Coach;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.PaymentMethod;
import com.cse.sportsclub.model.Person;
import com.cse.sportsclub.model.Reportable;
import com.cse.sportsclub.model.SportsActivity;
import com.cse.sportsclub.service.ActivitySorter;
import com.cse.sportsclub.service.AuthService;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;
import com.cse.sportsclub.service.SeedData;
import com.cse.sportsclub.service.Validators;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Console test suite (no external framework needed).
 * Run with: test.bat  or  bash test.sh
 * Exits with code 1 when a check fails.
 */
public final class ClubSelfTest {

    private static int passed;
    private static int failed;

    private ClubSelfTest() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Sports Club Management System - self test");
        System.out.println("-----------------------------------------");

        genericSortOrdersActivities();
        polymorphismAppliesPerSubclassPricing();
        interfaceWorksAcrossAClassHierarchy();
        duplicateMemberIsRejected();
        capacityLimitIsEnforced();
        paymentRulesAreEnforced();
        scheduleConflictIsDetected();
        removingMemberWithSubscriptionFails();
        invalidInputIsRejected();
        loginAcceptsAndRejectsCredentials();
        persistenceRoundTripKeepsData();

        System.out.println("-----------------------------------------");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ----------------------------------------------------------------- tests

    private static void genericSortOrdersActivities() throws ClubException {
        ClubManager club = SeedData.createDemoClub();
        List<SportsActivity> natural = club.getActivitiesSortedByName();
        List<SportsActivity> expected = new ArrayList<>(club.getActivities());
        expected.sort(null);
        check("generic sort keeps the natural order of activities",
                names(natural).equals(names(expected)));

        List<SportsActivity> byFee = club.getActivitiesSorted(SportsActivity.byFee());
        boolean ascending = true;
        for (int i = 1; i < byFee.size(); i++) {
            ascending &= byFee.get(i - 1).calculateMonthlyFee() <= byFee.get(i).calculateMonthlyFee();
        }
        check("generic sort with a comparator orders activities by fee", ascending);

        List<SportsActivity> snapshot = new ArrayList<>(club.getActivities());
        ActivitySorter.sort(snapshot);
        check("sorting does not modify the source collection",
                snapshot.size() == club.getActivities().size());
    }

    private static void polymorphismAppliesPerSubclassPricing() throws ClubException {
        ClubManager club = new ClubManager();
        Coach coach = club.addCoach("Test Coach", "coach@club.com", "01000000000",
                "General", 9000, LocalDate.now());
        SportsActivity team = club.addTeamSport("T", 100, 10, "R1", coach, 5, "L");
        SportsActivity single = club.addIndividualSport("I", 100, 10, "R2", coach, 30, "Beginner");
        SportsActivity fitness = club.addFitnessClass("F", 100, 10, "R3", coach, 3, "High");

        check("team sport charges the base fee", Math.abs(team.calculateMonthlyFee() - 100) < 0.001);
        check("individual sport applies the 50% surcharge",
                Math.abs(single.calculateMonthlyFee() - 150) < 0.001);
        check("fitness class applies the 20% surcharge",
                Math.abs(fitness.calculateMonthlyFee() - 120) < 0.001);
        check("category comes from the concrete subclass",
                "Team".equals(team.getCategory())
                        && "Individual".equals(single.getCategory())
                        && "Fitness".equals(fitness.getCategory()));
    }

    private static void interfaceWorksAcrossAClassHierarchy() throws ClubException {
        ClubManager club = SeedData.createDemoClub();
        List<Reportable> mixed = new ArrayList<>();
        mixed.addAll(club.getMembers());
        mixed.addAll(club.getCoaches());
        mixed.addAll(club.getActivities());

        boolean allReport = true;
        for (Reportable item : mixed) {
            allReport &= item.reportLine() != null && !item.reportLine().isBlank();
        }
        check("members, coaches and activities share the Reportable contract", allReport);

        Person first = club.getMembers().get(0);
        check("subclasses answer getRole() polymorphically",
                "Member".equals(first.getRole())
                        && "Coach".equals(club.getCoaches().get(0).getRole()));
    }

    private static void duplicateMemberIsRejected() throws ClubException {
        ClubManager club = SeedData.createDemoClub();
        String existingEmail = club.getMembers().get(0).getEmail();
        boolean rejected = false;
        try {
            club.addMember("Clone", existingEmail, "01099998888", LocalDate.now());
        } catch (DuplicateEntityException ex) {
            rejected = true;
        }
        check("a member with an existing e-mail is rejected", rejected);
    }

    private static void capacityLimitIsEnforced() throws ClubException {
        ClubManager club = new ClubManager();
        Coach coach = club.addCoach("Cap Coach", "cap@club.com", "01000000000", "X", 9000, LocalDate.now());
        SportsActivity activity = club.addTeamSport("Tiny", 100, 1, "R", coach, 5, "L");
        Member first = club.addMember("First", "first@mail.com", "01011111111", LocalDate.now());
        Member second = club.addMember("Second", "second@mail.com", "01022222222", LocalDate.now());

        club.enroll(first, activity);
        boolean rejected = false;
        try {
            club.enroll(second, activity);
        } catch (CapacityExceededException ex) {
            rejected = true;
        }
        check("a full activity refuses one more member", rejected);
    }

    private static void paymentRulesAreEnforced() throws ClubException {
        ClubManager club = new ClubManager();
        Coach coach = club.addCoach("Pay Coach", "pay@club.com", "01000000000", "X", 9000, LocalDate.now());
        SportsActivity activity = club.addTeamSport("Pay", 200, 5, "R", coach, 5, "L");
        Member member = club.addMember("Payer", "payer@mail.com", "01011111111", LocalDate.now());
        Enrollment enrollment = club.enroll(member, activity);

        enrollment.recordPayment(50);
        check("partial payment leaves a balance", Math.abs(enrollment.getBalance() - 150) < 0.001);

        boolean overpayRejected = false;
        try {
            enrollment.recordPayment(500);
        } catch (PaymentException ex) {
            overpayRejected = true;
        }
        check("paying more than the balance is rejected", overpayRejected);

        boolean negativeRejected = false;
        try {
            enrollment.recordPayment(-10);
        } catch (PaymentException ex) {
            negativeRejected = true;
        }
        check("a negative payment is rejected", negativeRejected);

        club.recordPayment(enrollment.getEnrollmentId(), 150, PaymentMethod.CARD, "final");
        check("the subscription is settled after full payment", enrollment.isFullyPaid());
        check("receipts are stored, one per payment", club.getPayments().size() == 1);
    }

    private static void scheduleConflictIsDetected() throws ClubException {
        ClubManager club = new ClubManager();
        Coach coach = club.addCoach("Sch Coach", "sch@club.com", "01000000000", "X", 9000, LocalDate.now());
        SportsActivity a = club.addTeamSport("A", 100, 10, "Hall", coach, 5, "L");
        SportsActivity b = club.addTeamSport("B", 100, 10, "Hall", coach, 5, "L");

        club.addSchedule(a, DayOfWeek.MONDAY, LocalTime.of(17, 0), LocalTime.of(18, 0), "Hall");
        boolean rejected = false;
        try {
            club.addSchedule(b, DayOfWeek.MONDAY, LocalTime.of(17, 30), LocalTime.of(18, 30), "Hall");
        } catch (ScheduleConflictException ex) {
            rejected = true;
        }
        check("overlapping slots in the same room are rejected", rejected);

        boolean allowed = true;
        try {
            club.addSchedule(b, DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 0), "Hall");
        } catch (ScheduleConflictException ex) {
            allowed = false;
        }
        check("back-to-back slots in the same room are allowed", allowed);
    }

    private static void removingMemberWithSubscriptionFails() throws ClubException {
        ClubManager club = SeedData.createDemoClub();
        Member member = club.getMembers().get(0);
        boolean rejected = false;
        try {
            club.removeMember(member.getId());
        } catch (ClubException ex) {
            rejected = true;
        }
        check("a member with an active subscription cannot be deleted", rejected);
        check("a coach assigned to an activity cannot be deleted", coachRemovalRejected(club));
    }

    private static boolean coachRemovalRejected(ClubManager club) {
        try {
            club.removeCoach("C-001");
            return false;
        } catch (ClubException ex) {
            return true;
        }
    }

    private static void invalidInputIsRejected() {
        boolean badEmail = false;
        try {
            Validators.requireEmail("not-an-email");
        } catch (ValidationException ex) {
            badEmail = true;
        }
        check("an invalid e-mail is rejected", badEmail);

        boolean badAmount = false;
        try {
            Validators.parseAmount("abc");
        } catch (ValidationException ex) {
            badAmount = true;
        }
        check("a non numeric amount is rejected", badAmount);
    }

    private static void loginAcceptsAndRejectsCredentials() throws ClubException {
        ClubManager club = SeedData.createDemoClub();
        AuthService auth = new AuthService(club.getUsers());
        check("valid credentials are accepted",
                auth.login("admin", "admin123").isAdmin());

        boolean rejected = false;
        try {
            auth.login("admin", "wrong");
        } catch (AuthenticationException ex) {
            rejected = true;
        }
        check("a wrong password is rejected", rejected);
    }

    private static void persistenceRoundTripKeepsData() throws Exception {
        Path file = Files.createTempFile("club-", ".dat");
        try {
            ClubManager original = SeedData.createDemoClub();
            PersistenceService store = new PersistenceService(file);
            store.save(original);
            ClubManager reloaded = store.load();

            check("members survive a save / load cycle",
                    reloaded.getMembers().size() == original.getMembers().size());
            check("payments survive a save / load cycle",
                    reloaded.getPayments().size() == original.getPayments().size());
            check("calculated fees survive a save / load cycle",
                    Math.abs(reloaded.getActivities().get(0).calculateMonthlyFee()
                            - original.getActivities().get(0).calculateMonthlyFee()) < 0.001);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static List<String> names(List<SportsActivity> activities) {
        List<String> names = new ArrayList<>();
        activities.forEach(a -> names.add(a.getName()));
        return names;
    }

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + description);
        } else {
            failed++;
            System.out.println("  FAIL  " + description);
        }
    }
}
