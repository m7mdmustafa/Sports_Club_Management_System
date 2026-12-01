# Technical Decisions

Each decision is written so it can be read aloud when the instructor asks *"why did you do it
this way?"*.

## 1. Platform and language

**Decision.** Java 21 + JavaFX 21.0.4, built with a plain `javac` script and a Maven `pom.xml`,
no Spring, no database.
**Why.** The statement fixes the language family and asks for a UI. JavaFX is bundled as a
module path, so the project runs on the student's Windows machine and on the lab machines with
nothing to install beyond the JDK. Maven is offered for IDE users but is not required, which
removes the "it does not build on my machine" risk during the presentation.
**Alternative rejected.** Swing (weaker layout and styling), a web front end (extra stack the
course does not cover).

## 2. Model first, screens second

**Decision.** The domain model was written and compiled before a single JavaFX class.
**Why.** A wrong model costs a rewrite of every screen; a wrong screen costs one file.

## 3. Three activity subclasses instead of a `type` field

**Decision.** `SportsActivity` is abstract with `TeamSport`, `IndividualSport`, `FitnessClass`.
**Why.** This is where the project statement's *inheritance* and *polymorphism* requirements are
visibly satisfied: one loop over `List<SportsActivity>` produces three different prices
(`base`, `base x 1.5`, `base x 1.2`) without a single `if`.
**Alternative rejected.** One class with a `String type` and a `switch` in `getPrice()` - it
would pass the demo but lose the marks for polymorphism.

## 4. Generic sort rather than `list.sort()` in the view

**Decision.** `ActivitySorter.sort(List<T extends Comparable<? super T>>)` wraps
`Collections.sort`, and `SportsActivity implements Comparable<SportsActivity>`.
**Why.** The statement asks for the bold object to be sorted *with the generic sort method*.
The bounded type parameter shows the generic method explicitly, and the same helper sorts any
future comparable entity.
**Extension proof.** Adding `Comparable` to `Coach` and calling `ActivitySorter.sort(coaches)` is
a three-line change.

## 5. Two interfaces, not one

**Decision.** `Payable` (invoice behaviour) and `Reportable` (report behaviour).
**Why.** One interface is mandatory, but two show that an interface is a *capability*:
`Enrollment` is payable, while members, coaches, activities, schedules and payments are
reportable. The report screen loops over `List<Reportable>` and never asks for a concrete type.

## 6. Checked exceptions with a common root

**Decision.** `ClubException` (checked) and eight subclasses.
**Why.** Checked exceptions force every screen to deal with failure - which is exactly the
"proper discussion of exception handling" the grading scheme mentions. A common root lets the UI
have one `catch (ClubException ex)` per action while still allowing specific reactions.
**Alternative rejected.** `RuntimeException` everywhere (silently ignored by callers),
`throws Exception` (no information for the UI).

## 7. File persistence by serialization

**Decision.** The whole `ClubManager` graph is serialized to `data/club.dat` on every change.
**Why.** No DBMS is required by the statement and no driver has to be downloaded. It keeps the
demo one click and proves that the object graph is coherent.
**Trade-off, stated openly.** Not human readable and not concurrent-safe; a real deployment
would use JDBC or an ORM. The `PersistenceService` boundary means that swap touches one class.

## 8. `ClubManager` as the single business entry point

**Decision.** Views never touch a `List<Member>` directly.
**Why.** It mirrors `LibraryManager` from the sample design in the statement, and it keeps all
invariants (unique e-mail, capacity, schedule conflict, balance) in one place. It also makes the
code testable without JavaFX: the self test drives `ClubManager` with no window.

## 9. Immutable `Payment`

**Decision.** All `Payment` fields are final and the member name is copied into the receipt.
**Why.** An accounting record must not change after the fact, even if the member is renamed.

## 10. Password hashing

**Decision.** SHA-256 with no plain text stored (`AuthService.hash`).
**Why.** It shows basic security awareness without adding a library. A production system would
use a salted adaptive hash (bcrypt/Argon2) - worth one sentence in the presentation.

## 11. Role model kept minimal

**Decision.** Two roles only: ADMIN (can delete) and STAFF (can operate but not delete).
**Why.** Roles are not in the statement; a minimal gate shows the concept without turning the
project into an access-control exercise.

## 12. Demo data on first launch

**Decision.** `SeedData` builds 4 coaches, 7 members, 6 activities, 7 slots, 6 subscriptions and
6 receipts when `data/club.dat` is missing.
**Why.** The presentation never starts on empty tables, and every screen can be demonstrated in
any order.

## 13. Prepared extensions (the "minimal changes" question)

| Extension | Change needed | Size |
|-----------|---------------|------|
| A new sport kind, e.g. `WaterPolo` | New subclass of `SportsActivity` with `calculateMonthlyFee()` | 1 file |
| A coach contract that is invoiced | `CoachContract implements Payable` | 1 file, payment screen unchanged |
| Export to PDF or Excel | New `Exporter` class next to `ReportsView` | 1 class |
| Move to MySQL | Replace the body of `PersistenceService` with JDBC | 1 class |
| Membership fees that change monthly | Change `Enrollment.amountDue` when a new month starts | 1 method |
| Attendance register | New `Attendance` entity + one screen | 2 classes |
| Discounts for families | New field + rule in `Enrollment.recordPayment` | 1 method |
