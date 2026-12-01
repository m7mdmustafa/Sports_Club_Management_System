# Design

## 1. Layers

```
JavaFX views  (ui)
      |  calls, catches ClubException
Business rules (service)   ClubManager, AuthService, ActivitySorter, Validators
      |  works on
Domain model   (model)     Person, Member, Coach, SportsActivity + 3 subclasses,
      |                    Schedule, Enrollment, Payment, User, Payable, Reportable
      |  persisted by
Storage        (service)   PersistenceService  ->  data/club.dat
Errors         (exception) ClubException + 8 subclasses
```

See `docs/uml/architecture.png`.

## 2. Class responsibilities

| Class | Responsibility | Why it is not merged with a neighbour |
|-------|----------------|---------------------------------------|
| `Person` (abstract) | Shared identity and contact data of every human | Members and coaches share four fields and one report line |
| `Member` / `Coach` | Role specific data | A coach has a salary, a member has a status and a join date |
| `SportsActivity` (abstract) | Identity, price base, capacity, room, coach, ordering | Holds the `compareTo` used by the generic sort |
| `TeamSport` / `IndividualSport` / `FitnessClass` | Pricing rule and category of one kind of sport | The price rule is the polymorphism the rubric asks for |
| `Schedule` | One weekly slot and conflict test | Conflict logic belongs with the data it inspects |
| `Enrollment` | A subscription, its balance and its payment rule | Implements `Payable`: the club invoices subscriptions |
| `Payment` | Immutable receipt | A receipt must never change once issued |
| `ClubManager` | Owns every collection, generates ids, enforces all rules | Single business entry point, like `LibraryManager` in the sample design |
| `ActivitySorter` | Generic sorting | The project statement asks for *a* generic sort method, not sort code inside the manager |
| `Validators` | Reusable input rules | Keeps validation out of the JavaFX code |
| `PersistenceService` | Save / load the club | Storage can change without touching the model |
| `AuthService` | Login and password hashing | Security rule in one place |
| `SeedData` | Demo club on first launch | Keeps `ClubManager` free of demo content |

## 3. Entity relationships (ERD)

`docs/uml/er-diagram.png` - six persistent entities:

- `COACH 1 - * ACTIVITY` (a coach can lead several sports)
- `ACTIVITY 1 - * SCHEDULE` (an activity runs in several weekly slots)
- `MEMBER 1 - * ENROLLMENT * - 1 ACTIVITY`
- `MEMBER 1 - * PAYMENT`, `ENROLLMENT 1 - * PAYMENT`

For a relational database the three sport subclasses map to one `ACTIVITY` table with a
discriminator column (single-table inheritance), which is why the ERD lists the subtype
attributes (`team_size`, `league`, `session_minutes`, ...) in the same table.

## 4. Screens

| Screen | Content | Main actions |
|--------|---------|--------------|
| Login | Card with username / password | Sign in, demo accounts hint |
| Dashboard | Six stat cards, bar chart, latest receipts | Read only |
| Members | Table + search | Add / edit / delete |
| Coaches | Table | Add / edit / delete |
| Activities | Table + sort control + details line | Add (3 types) / edit / delete |
| Schedules | Timetable table | Add slot / delete |
| Subscriptions | Table with due, paid, balance | Enrol / take payment / cancel |
| Payments | Receipt table + totals | New payment |
| Reports | Monospaced report | Refresh / export .txt |

Screenshots are in `docs/screenshots/`.

## 5. Class design guidelines (Chapter 13) - where each one is applied

| Guideline | Application |
|-----------|-------------|
| **Cohesion** | `Schedule` only knows slots and conflicts; `Payment` only holds a receipt; `Validators` only validates |
| **Consistency** | All getters `getX()`, all setters `setX()`, all booleans `isX()`; every list exposed as `List.copyOf` |
| **Encapsulation** | No public field anywhere; `amountPaid` is private and only `recordPayment` changes it, after checking the amount |
| **Clarity** | Names say what they do (`calculateMonthlyFee`, `countActiveEnrollments`, `conflictsWith`) |
| **Instance vs static** | `ActivitySorter.sort`, `Validators.requireEmail`, `AuthService.hash` are static (no instance state). Everything holding club data is an instance: `ClubManager`, `Enrollment`, `SportsActivity` |
| **No-arg constructor policy** | Classes that need coherent state (`Person`, `SportsActivity`, `Enrollment`) do not offer a no-arg constructor; the reason is documented in their Javadoc |
| **Immutability** | `Payment` is immutable, so a receipt cannot be altered after the fact |
| **Defensive copies** | `ClubManager.getMembers()` and friends return an unmodifiable copy |

## 6. Main flows

**Enrol a member.** `EnrollmentsView` -> `ClubManager.enroll()` -> checks member is active,
not already enrolled, and the activity has a free place -> creates `Enrollment` with
`amountDue = activity.calculateMonthlyFee()`.

**Collect a payment.** `PaymentsView` -> `ClubManager.recordPayment()` -> `findEnrollment` ->
`Enrollment.recordPayment(amount)` (rejects non-positive, overpayment, already settled) ->
creates an immutable `Payment` -> `PersistenceService.save`.
See `docs/uml/sequence-payment.png`.

**Sort activities.** `ActivitiesView` sort box -> `Comparator` -> `ClubManager.getActivitiesSorted`
-> `ActivitySorter.sort` -> `Collections.sort` -> `SportsActivity.compareTo`.

## 7. Exception strategy

Three layers, three jobs:

1. `Validators` throws `ValidationException` with the field name.
2. `ClubManager` throws the precise business exception (`CapacityExceededException`,
   `ScheduleConflictException`, `DuplicateEntityException`, `EntityNotFoundException`,
   `PaymentException`, `AuthenticationException`).
3. The UI catches `ClubException` once, per action, and shows the message; the dialog stays
   open so the user can correct the input. Nothing is swallowed silently and the application
   never crashes on user input.

`PersistenceException` wraps `IOException` so that a broken file is reported, not printed to
the console.
