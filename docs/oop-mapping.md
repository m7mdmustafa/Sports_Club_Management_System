# OOP Requirements - Where to Point During the Presentation

This page is the answering sheet for the grading criteria in `Project.pdf`.

## 1. Inheritance (abstract and concrete superclasses)

| Superclass | Kind | Subclasses |
|------------|------|-----------|
| `Person` | abstract | `Member`, `Coach` |
| `SportsActivity` | abstract | `TeamSport`, `IndividualSport`, `FitnessClass` |

Shared state lives in the superclass (`id`, `fullName`, `email`, `phone` in `Person`;
`activityId`, `name`, `baseMonthlyFee`, `capacity`, `room`, `coach` in `SportsActivity`), so no
subclass repeats it. `super.reportLine()` in `Member` and `Coach` extends the parent output
instead of rewriting it.

Open: `src/main/java/com/cse/sportsclub/model/Person.java`, `.../SportsActivity.java`.

## 2. Polymorphism

```java
for (SportsActivity activity : club.getActivitiesSortedByName()) {
    double price = activity.calculateMonthlyFee();   // 3 different implementations
    String kind = activity.getCategory();            // "Team" / "Individual" / "Fitness"
    System.out.println(activity.describe());         // 3 different texts
}
```

| Call | TeamSport | IndividualSport | FitnessClass |
|------|-----------|-----------------|--------------|
| `calculateMonthlyFee()` | base | base x 1.5 | base x 1.2 |
| `getCategory()` | "Team" | "Individual" | "Fitness" |

Also `Person.getRole()` returns "Member" or "Coach" without any `instanceof`.

## 3. Interfaces

| Interface | Implemented by | Purpose |
|-----------|----------------|---------|
| `Payable` | `Enrollment` | anything the club can invoice: `getTotalDue`, `getBalance`, `isFullyPaid`, `recordPayment` |
| `Reportable` | `Person`, `SportsActivity`, `Schedule`, `Enrollment`, `Payment` | one report loop over a mixed list |
| `Comparable<SportsActivity>` | `SportsActivity` | source of the natural ordering used by the generic sort |

```java
List<Reportable> all = new ArrayList<>();
all.addAll(club.getMembers());
all.addAll(club.getCoaches());
all.addAll(club.getActivities());
all.forEach(item -> System.out.println(item.reportLine()));
```

## 4. The generic sort of the bold object (sports activities)

`src/main/java/com/cse/sportsclub/service/ActivitySorter.java`

```java
public static <T extends Comparable<? super T>> List<T> sort(List<T> items) {
    List<T> copy = new ArrayList<>(items);
    Collections.sort(copy);
    return copy;
}
```

`SportsActivity` provides `compareTo` (name, then id) and three ready comparators
(`byFee`, `byCapacity`, `byCoachName`) for the *Sort by* control on the Activities screen.
The source list is never modified - the method returns a sorted copy.

## 5. Exception handling

```
ClubException                    (checked root)
├── ValidationException          bad field, carries the field name
├── DuplicateEntityException     duplicate e-mail / activity / enrolment
├── EntityNotFoundException      lookup by id failed
├── CapacityExceededException    activity is full
├── ScheduleConflictException    two slots in the same room
├── PaymentException             zero, negative, over-payment, already settled
├── AuthenticationException      wrong user or password
└── PersistenceException         the data file cannot be read or written
```

Three levels:

1. `Validators` throws `ValidationException` with the offending field.
2. `ClubManager` throws the business exception (capacity, conflict, duplicate, balance).
3. `BaseScreen.runSafely` / `UiKit.handle` catches `ClubException` and shows an alert; the dialog
   stays open (`event.consume()`) so the user corrects the value.

Resource safety: `PersistenceService` uses try-with-resources, so the stream is closed even when
deserialization fails.

## 6. Class design guidelines (Chapter 13)

| Guideline | Evidence |
|-----------|----------|
| Cohesion | `Schedule.conflictsWith` only knows slots; `Validators` only validates |
| Consistency | every getter is `getX`, every boolean `isX`; lists are returned with `List.copyOf` |
| Encapsulation | no public field; `amountPaid` is private |
| Clarity | `countActiveEnrollments`, `outstandingBalance`, `removeMember` |
| Instance vs static | static: pure helpers (`ActivitySorter`, `Validators`, `AuthService.hash`); instance: everything with club state |

## 7. The UI

JavaFX 21, eight screens plus login, one stylesheet (`src/main/resources/styles/app.css`).
Every table is filled from `ClubManager`; every form validates through the service layer.
Screenshots: `docs/screenshots/`.

## 8. Demo script (5 minutes)

1. Sign in as `admin / admin123`.
2. Dashboard: 7 members, 4 coaches, 6 activities, revenue and outstanding.
3. Activities: switch *Sort by* from *Name* to *Monthly fee* - the generic sort reorders the table.
4. Add an activity of each kind, show the pricing line under the table.
5. Schedules: try to add a slot that overlaps `Field A` Monday 17:00 - `ScheduleConflictException`.
6. Subscriptions: enrol a member, then pay 100 of 300 - balance 200.
7. Payments: try to pay 500 - `PaymentException`, dialog stays open.
8. Reports: refresh, export.
