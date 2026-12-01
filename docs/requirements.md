# Requirements

Project: **Sports Club Management System** (Members, coaches, sports activities, schedules, payments)
Course: CSE 331s / 339s Advanced Computer Programming - Fall 2026
Source: `ref/Project.pdf`

Priority legend: **M** = mandatory (named in the project statement), **D** = derived from the
mandatory list so the system is usable, **N** = nice to have (kept small on purpose).

## 1. Requirements taken directly from the project statement

| ID | Requirement | Priority | Where it is satisfied |
|----|-------------|----------|-----------------------|
| R1 | Select the *Sports Club Management System* idea and implement it | M | Whole project |
| R2 | Follow the Object-Oriented Programming paradigm | M | Every package is a class with private state and public behaviour |
| R3 | Design following the class design guidelines of Chapter 13 (cohesion, consistency, encapsulation, clarity, instance vs static) | M | see `design.md` §5 and `oop-mapping.md` |
| R4 | Demonstrate **inheritance** with concrete or abstract superclasses | M | `Person` -> `Member`/`Coach`; `SportsActivity` -> `TeamSport`/`IndividualSport`/`FitnessClass` |
| R5 | Demonstrate **polymorphism** | M | `getRole()`, `calculateMonthlyFee()`, `getCategory()`, `describe()`, `reportLine()` |
| R6 | Have **at least one interface** | M | `Payable`, `Reportable`, `Comparable<SportsActivity>` |
| R7 | The bold objects (**sports activities**) must be **sorted with the generic sort method** | M | `SportsActivity implements Comparable`, sorted through `ActivitySorter.sort(...)` -> `Collections.sort` |
| R8 | Proper **exception handling** | M | `exception` package (8 checked types), validation in the service layer, dialogs in the UI |
| R9 | Proper **UI** | M | JavaFX 21 desktop application, 8 screens + login |
| R10 | Be ready to explain the design, the OOP concepts and the student's role | M | `report.html`, `decks/project-presentation.deck.json` |
| R11 | Be ready to answer "extensions with minimal changes" | M | `decisions.md` §4 lists prepared extension points |
| R12 | Correct functionality (demo during presentation) | M | `test.bat` self test (27 checks) + demo data |

## 2. Domain requirements (what the club actually needs)

| ID | Requirement | Priority | Where |
|----|-------------|----------|-------|
| R13 | Register, edit and retire **members** with a unique e-mail | M ("Members") | `MembersView`, `ClubManager.addMember/updateMember/removeMember` |
| R14 | Register, edit and retire **coaches** with specialization and salary | M ("coaches") | `CoachesView`, `ClubManager.addCoach/...` |
| R15 | Define **sports activities** of different kinds with capacity and price | M ("sports activities") | `ActivitiesView`, abstract `SportsActivity` + 3 subclasses |
| R16 | Build the weekly **schedule** of each activity (day, start, end, room) | M ("schedules") | `SchedulesView`, `Schedule` |
| R17 | Enrol a member in an activity, respecting capacity | D | `EnrollmentsView`, `ClubManager.enroll` |
| R18 | Collect **payments**, keep a receipt history and a balance | M ("payments") | `PaymentsView`, `Enrollment implements Payable`, `Payment` |
| R19 | Show the amount owed per subscription and per member | D | `EnrollmentsView` balance column, `ClubManager.outstandingBalance()` |
| R20 | Dashboard with the club's key indicators | D | `DashboardView` |
| R21 | Consolidated printable report | D | `ReportsView`, `ClubManager.buildTextReport()` |

## 3. Non-functional requirements

| ID | Requirement | Priority | Where |
|----|-------------|----------|-------|
| R22 | Runs on **Java 21** with **JavaFX** | M | `pom.xml`, `build.bat`, `lib/` |
| R23 | Data survives a restart | D | `PersistenceService` (`data/club.dat`) |
| R24 | Two roles: administrator and reception staff | N | `Role`, `User`, `AuthService` |
| R25 | Every invalid action produces a clear message, never a crash | M (R8) | checked exceptions + `UiKit.handle` |
| R26 | Same result on any machine without a database server | D | serialized store, seeded demo data |

## 4. Open points turned into assumptions

The PDF leaves these open; the assumptions below were used and must be agreed with the
instructor if they differ.

1. **Team size** - assumed 3 to 5 students; the project is written so that one person can
   own the code end to end and explain every part.
2. **Deadline** - week 14 (20/12 - 26/12). The project is delivered complete and tested.
3. **Technology** - the statement only fixes the language family (Java) and asks for a UI;
   JavaFX 21 was chosen by the student, no database is required by the statement.
4. **Authentication and roles** - not requested by the statement, implemented in a minimal
   form because a club back-office always needs it.
5. **Storage** - no DBMS mentioned, so the whole object graph is serialized to one file.
6. **Submission** - source code + documentation + presentation; the demo runs from `run.bat`.
