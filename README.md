# Sports Club Management System

Desktop application for a sports club: **members, coaches, sports activities, schedules and
payments**, built with **Java 21** and **JavaFX 21** for the course
*CSE 331s / 339s Advanced Computer Programming - Fall 2026*.

![Dashboard](docs/screenshots/dashboard.png)

## Run it

Requirements: **JDK 21** on `PATH`. JavaFX ships in `lib/`, so nothing else is needed.

```bat
build.bat     :: compiles to out\classes
run.bat       :: starts the application
test.bat      :: runs the console self test (27 checks)
```

On Linux / macOS / Git Bash use `sh build.sh`, `sh run.sh`, `sh test.sh`.

If Maven is installed, `mvn javafx:run` works with the included `pom.xml`.

**Demo accounts:** `admin / admin123` (administrator) and `staff / staff123` (reception, cannot
delete records).

The first launch creates `data/club.dat` with a demo club (4 coaches, 7 members, 6 activities,
7 weekly slots, 6 subscriptions, 6 receipts). Delete the file to start from scratch.

## What it does

| Screen | Capability |
|--------|-----------|
| Login | Role based sign-in, SHA-256 password hashes |
| Dashboard | Active members, coaches, activities, subscriptions, revenue, outstanding, bar chart, latest receipts |
| Members | Search, create, edit, delete (blocked while subscribed) |
| Coaches | Create, edit, delete (blocked while leading an activity) |
| Sports Activities | Three kinds - team, individual, fitness - with different pricing, and a *Sort by* control that runs the generic sort |
| Schedules | Weekly slots per activity with room/time conflict detection |
| Subscriptions | Enrol, cancel, see due / paid / balance |
| Payments | Collect a payment against a subscription, immutable receipts, totals |
| Reports | Consolidated report, export to `.txt` |

## OOP requirements of the project statement

| Requirement | Implementation |
|-------------|----------------|
| Inheritance + polymorphism (concrete or abstract superclass) | `Person` -> `Member`, `Coach`; `SportsActivity` -> `TeamSport`, `IndividualSport`, `FitnessClass`, with `calculateMonthlyFee()`, `getCategory()`, `describe()` overridden |
| At least one interface | `Payable` (implemented by `Enrollment`), `Reportable` (implemented by five classes) |
| Sports activities sorted with the **generic sort method** | `SportsActivity implements Comparable`; `ActivitySorter.sort(List<T extends Comparable<? super T>>)` -> `Collections.sort` |
| Exception handling | `ClubException` + 8 checked subclasses, validated in the service layer, handled in the UI |
| UI | JavaFX 21, nine screens, one stylesheet |

Details and the answering sheet for the presentation: [`docs/oop-mapping.md`](docs/oop-mapping.md).

## Project layout

```
src/main/java/com/cse/sportsclub/
  Main.java                 entry point
  model/                    domain classes, interfaces, enums
  service/                  ClubManager, ActivitySorter, Validators, AuthService,
                            PersistenceService, SeedData
  exception/                checked exception hierarchy
  ui/                       LoginView, MainView, BaseScreen, eight screens, UiKit
src/main/resources/styles/  app.css
src/test/java/              ClubSelfTest (console), UiSnapshotTest (screenshots)
lib/                        JavaFX 21.0.4 jars (win)
docs/                       requirements, scope, design, decisions, plan, oop-mapping,
                            UML sources + PNG, screenshots, report.html
decks/                      presentation deck
```

## Documentation

| File | Content |
|------|---------|
| [`docs/requirements.md`](docs/requirements.md) | Requirements extracted from the statement, with priority and traceability |
| [`docs/scope.md`](docs/scope.md) | In / out of scope and the coverage of every lecture topic |
| [`docs/design.md`](docs/design.md) | Layers, class responsibilities, ERD, screens, design guidelines |
| [`docs/decisions.md`](docs/decisions.md) | Technical decisions with reasons and prepared extensions |
| [`docs/plan.md`](docs/plan.md) | Vertical slices, acceptance checks, timeline |
| [`docs/oop-mapping.md`](docs/oop-mapping.md) | Where every rubric point lives in the code, plus a 5 minute demo script |
| [`docs/uml/`](docs/uml) | Class, service, use case, sequence, ER and architecture diagrams (`.puml` + `.png`) |
| [`docs/report.html`](docs/report.html) | Full written report, printable to PDF |

## Testing

`test.bat` runs `ClubSelfTest`, a dependency-free console suite that covers the generic sort,
polymorphic pricing, the `Reportable`/`Payable` contracts, duplicate detection, capacity limits,
payment rules, schedule conflicts, delete protection, input validation, login and the
save/load round trip.

`UiSnapshotTest` renders every screen to `docs/screenshots/` so the layout can be reviewed
without opening the application.

## Notes

- The data file is plain Java serialization: single user, single machine. A real deployment would
  replace `PersistenceService` with JDBC - that is the only class to touch.
- Passwords are SHA-256 without a salt; a production system would use bcrypt or Argon2.
