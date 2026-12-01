# Plan

The work was cut into vertical slices. Each slice ends with something that runs and can be
shown, and each slice has a check that proves it is finished before the next one starts.

## Slice 0 - Read the statement (0.5 day)

- Read `ref/Project.pdf` and the six lectures of the course.
- Output: `docs/requirements.md`, `docs/scope.md`.
- **Done when:** every sentence of the statement maps to a requirement id, and every lecture
  topic has a place in `docs/scope.md` §3.

## Slice 1 - Domain model (1 day)

- `Person`, `Member`, `Coach`, abstract `SportsActivity` + 3 subclasses, `Schedule`,
  `Enrollment`, `Payment`, `User`, enums, `Payable`, `Reportable`.
- Output: the `model` package.
- **Done when:** `javac` accepts the package and the class diagram matches the code.

## Slice 2 - Rules and errors (1 day)

- `ClubManager` (ids, uniqueness, capacity, conflicts, balances), `Validators`,
  `ActivitySorter`, the 9 exception classes.
- Output: the `service` and `exception` packages.
- **Done when:** `bash test.sh` passes the rule checks (duplicate, capacity, payment, conflict,
  delete protection).

## Slice 3 - Storage and demo data (0.5 day)

- `PersistenceService`, `SeedData`, `AuthService`.
- **Done when:** save / load round trip keeps members, payments and calculated fees
  (`persistenceRoundTripKeepsData`).

## Slice 4 - Shell and login (0.5 day)

- `Main`, `LoginView`, `MainView`, `BaseScreen`, `UiKit`, `app.css`.
- **Done when:** `run.bat` opens the login window and the demo accounts reach the dashboard.

## Slice 5 - CRUD screens (1.5 days)

- Members, Coaches, Activities (with the sort control), Schedules.
- **Done when:** each screen lists the seeded data, an invalid form shows the exception message
  and the dialog stays open.

## Slice 6 - Money screens (1 day)

- Subscriptions, Payments, Dashboard, Reports.
- **Done when:** a partial payment lowers the balance, an overpayment is refused, the dashboard
  totals change accordingly.

## Slice 7 - Verification (0.5 day)

- `ClubSelfTest` (27 checks) and `UiSnapshotTest` (renders every screen to
  `docs/screenshots/`).
- **Done when:** `test.sh` reports 0 failures and all eight screenshots look correct.

## Slice 8 - Documentation and presentation (1 day)

- `design.md`, `decisions.md`, `oop-mapping.md`, UML diagrams, `report.html`,
  the slide deck, `README.md`.
- **Done when:** the report and the deck contain no claim that the code does not support.

## Slice 9 - Submission

- Repository pushed, `.gitignore` verified, build repeated from a clean clone.
- **Done when:** a fresh clone runs `run.bat` without editing anything.

## Timeline (student working alone)

| Week | Work | Deliverable |
|------|------|-------------|
| 1 | Slices 0 - 2 | Model + rules compiling, tests green |
| 2 | Slices 3 - 5 | Application opens, CRUD works, data persists |
| 3 | Slices 6 - 7 | Money flows + verification + screenshots |
| 4 | Slice 8 | Report, UML, deck ready |
| Week 14 (20-26 Dec) | Slice 9 | Submission + demo rehearsal |

## Risk and mitigation

| Risk | Mitigation |
|------|------------|
| JavaFX missing on a lab machine | `lib/` ships the four JavaFX jars, `build.bat` needs only a JDK |
| Data file corrupted during a demo | `SeedData` recreates the club if `data/club.dat` is unreadable |
| Examiner asks for an extension | `decisions.md` §13 lists six prepared extensions with their size |
| Running out of time | Each screen is independent; the mandatory ones (members, coaches, activities, schedules, payments) come before the dashboard and reports |
