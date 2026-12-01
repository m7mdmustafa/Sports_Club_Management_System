package com.cse.sportsclub.service;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.model.Coach;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.FitnessClass;
import com.cse.sportsclub.model.IndividualSport;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.PaymentMethod;
import com.cse.sportsclub.model.Role;
import com.cse.sportsclub.model.SportsActivity;
import com.cse.sportsclub.model.TeamSport;
import com.cse.sportsclub.model.User;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Builds a realistic demo club the first time the application starts, so the
 * screens are never empty during the presentation.
 */
public final class SeedData {

    private SeedData() {
    }

    public static ClubManager createDemoClub() {
        ClubManager club = new ClubManager();
        try {
            seedUsers(club);
            seedCoaches(club);
            seedMembers(club);
            seedActivities(club);
            seedSchedules(club);
            seedEnrollments(club);
        } catch (ClubException ex) {
            throw new IllegalStateException("Demo data could not be created: " + ex.getMessage(), ex);
        }
        return club;
    }

    private static void seedUsers(ClubManager club) {
        club.addUser(new User("admin", AuthService.hash("admin123"), "Club Administrator", Role.ADMIN));
        club.addUser(new User("staff", AuthService.hash("staff123"), "Reception Staff", Role.STAFF));
    }

    private static void seedCoaches(ClubManager club) throws ClubException {
        club.addCoach("Ahmed Hassan", "ahmed.hassan@club.com", "01001234567",
                "Football", 12000, LocalDate.of(2021, 9, 1));
        club.addCoach("Mona Said", "mona.said@club.com", "01009876543",
                "Tennis", 11000, LocalDate.of(2022, 2, 15));
        club.addCoach("Karim Adel", "karim.adel@club.com", "01112223334",
                "Fitness & Conditioning", 10500, LocalDate.of(2022, 10, 3));
        club.addCoach("Sara Nabil", "sara.nabil@club.com", "01223334445",
                "Swimming", 10000, LocalDate.of(2023, 1, 20));
    }

    private static void seedMembers(ClubManager club) throws ClubException {
        club.addMember("Omar Khaled", "omar.khaled@mail.com", "01011112222",
                LocalDate.of(2023, 3, 12));
        club.addMember("Nour Ibrahim", "nour.ibrahim@mail.com", "01022223333",
                LocalDate.of(2023, 5, 4));
        club.addMember("Youssef Tarek", "youssef.tarek@mail.com", "01033334444",
                LocalDate.of(2024, 1, 9));
        club.addMember("Hana Mostafa", "hana.mostafa@mail.com", "01044445555",
                LocalDate.of(2024, 7, 21));
        club.addMember("Ali Sherif", "ali.sherif@mail.com", "01055556666",
                LocalDate.of(2025, 2, 2));
        club.addMember("Mariam Adel", "mariam.adel@mail.com", "01066667777",
                LocalDate.of(2025, 9, 14));
        club.addMember("Ziad Farouk", "ziad.farouk@mail.com", "01077778888",
                LocalDate.of(2026, 1, 6));
    }

    private static void seedActivities(ClubManager club) throws ClubException {
        Coach ahmed = club.findCoach("C-001");
        Coach mona = club.findCoach("C-002");
        Coach karim = club.findCoach("C-003");
        Coach sara = club.findCoach("C-004");

        club.addTeamSport("Football Academy", 300, 22, "Field A", ahmed, 11, "Junior League");
        club.addTeamSport("Basketball Squad", 280, 15, "Court 1", ahmed, 5, "National League");
        club.addIndividualSport("Tennis Private", 400, 8, "Court 2", mona, 45, "Intermediate");
        club.addIndividualSport("Swimming Lessons", 350, 10, "Pool 1", sara, 30, "Beginner");
        club.addFitnessClass("Morning Yoga", 250, 20, "Studio 1", karim, 3, "Low");
        club.addFitnessClass("CrossFit Blast", 300, 16, "Gym Hall", karim, 4, "High");
    }

    private static void seedSchedules(ClubManager club) throws ClubException {
        SportsActivity football = club.findActivity("A-001");
        SportsActivity basketball = club.findActivity("A-002");
        SportsActivity tennis = club.findActivity("A-003");
        SportsActivity swimming = club.findActivity("A-004");
        SportsActivity yoga = club.findActivity("A-005");
        SportsActivity crossfit = club.findActivity("A-006");

        club.addSchedule(football, DayOfWeek.MONDAY, LocalTime.of(17, 0), LocalTime.of(18, 30), "Field A");
        club.addSchedule(football, DayOfWeek.WEDNESDAY, LocalTime.of(17, 0), LocalTime.of(18, 30), "Field A");
        club.addSchedule(basketball, DayOfWeek.TUESDAY, LocalTime.of(18, 0), LocalTime.of(19, 30), "Court 1");
        club.addSchedule(tennis, DayOfWeek.SATURDAY, LocalTime.of(10, 0), LocalTime.of(11, 0), "Court 2");
        club.addSchedule(swimming, DayOfWeek.SUNDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Pool 1");
        club.addSchedule(yoga, DayOfWeek.SUNDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), "Studio 1");
        club.addSchedule(crossfit, DayOfWeek.THURSDAY, LocalTime.of(19, 0), LocalTime.of(20, 0), "Gym Hall");
    }

    private static void seedEnrollments(ClubManager club) throws ClubException {
        Member[] members = club.getMembers().toArray(new Member[0]);
        SportsActivity football = club.findActivity("A-001");
        SportsActivity basketball = club.findActivity("A-002");
        SportsActivity tennis = club.findActivity("A-003");
        SportsActivity yoga = club.findActivity("A-005");

        Enrollment e1 = club.enroll(members[0], football);
        Enrollment e2 = club.enroll(members[1], football);
        Enrollment e3 = club.enroll(members[2], basketball);
        Enrollment e4 = club.enroll(members[3], tennis);
        Enrollment e5 = club.enroll(members[4], yoga);
        Enrollment e6 = club.enroll(members[5], tennis);

        club.recordPayment(e1.getEnrollmentId(), e1.getTotalDue(), PaymentMethod.CARD, "Full payment");
        club.recordPayment(e2.getEnrollmentId(), 200, PaymentMethod.CASH, "Partial payment");
        club.recordPayment(e3.getEnrollmentId(), e3.getTotalDue(), PaymentMethod.BANK_TRANSFER, "Bank transfer");
        club.recordPayment(e4.getEnrollmentId(), 300, PaymentMethod.CARD, "First instalment");
        club.recordPayment(e5.getEnrollmentId(), e5.getTotalDue(), PaymentMethod.CASH, "Full payment");
        club.recordPayment(e6.getEnrollmentId(), 100, PaymentMethod.CASH, "Deposit");
    }
}
