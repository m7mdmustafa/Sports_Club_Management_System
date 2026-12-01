# Scope

## 1. What the system does (in scope)

A desktop back-office for a sports club. One window, eight screens plus a login screen:

1. **Sign in** - administrator or reception staff.
2. **Dashboard** - active members, coaches, activities, subscriptions, revenue, outstanding
   money, subscriptions per activity (bar chart) and the latest receipts.
3. **Members** - list, search, create, edit, delete.
4. **Coaches** - list, create, edit, delete (a coach assigned to an activity cannot be deleted).
5. **Sports Activities** - three kinds (team, individual, fitness) with different pricing,
   a *Sort by* control that runs the generic sort, and a details line explaining the price rule.
6. **Schedules** - weekly slots, with room/time conflict detection.
7. **Subscriptions** - enrol a member, cancel, show due / paid / balance.
8. **Payments** - collect an amount against a subscription, receipt history, totals.
9. **Reports** - one consolidated text report, exportable.

## 2. What is deliberately out of scope

| Excluded | Why |
|----------|-----|
| Web or mobile front end | The statement asks for one application; JavaFX desktop is the chosen UI |
| Client/server, database server, REST API | Not requested; a single serialized file keeps the demo one click |
| Payments through a real gateway (Visa, Fawry) | Out of the course; payments are recorded, not processed |
| Photo/ID attachments, SMS or e-mail notification | Would add libraries and no credit on the rubric |
| Attendance tracking, tournaments, locker booking | Possible extensions, listed in `decisions.md` §4 |
| Multi-club / multi-branch | Single club instance |

## 3. Coverage of the curriculum (every lecture topic is used somewhere)

| Lecture topic (CSE 331s) | Where it appears in the project |
|--------------------------|--------------------------------|
| **L2** Classes, objects, data fields, methods, constructors | Every model class has private fields, a constructor and accessors; `Main` creates one `ClubManager` object |
| **L2** Encapsulation | All fields private; changes only through methods that validate (`Member.setStatus`, `Enrollment.recordPayment`) |
| **L2** UML class diagram | `docs/uml/class-diagram.puml` / `.png` |
| **L3** Association / aggregation / composition | Association: `Enrollment` -> `Member`, `SportsActivity` -> `Coach`. Composition: `Schedule` owns its slot, `Payment` is a value record, `ClubManager` owns every collection |
| **L3** Immutable objects | `Payment` fields are final; `Payment` keeps the member name at the moment of the receipt |
| **L3** Designing a class properly | `Enrollment` hides the balance rule and exposes `getBalance()` / `recordPayment()` |
| **L4** Superclasses and subclasses | `Person` -> `Member`, `Coach`; `SportsActivity` -> `TeamSport`, `IndividualSport`, `FitnessClass` |
| **L4** Visibility modifiers | `protected` constructor of `Person` and `SportsActivity`; `private` state; `public` behaviour |
| **L4** Polymorphism and dynamic binding | A `List<SportsActivity>` calls `calculateMonthlyFee()`, `getCategory()`, `describe()`; the right subclass runs |
| **L4** Casting and `instanceof` | `PersistenceService` checks `read instanceof ClubManager` before casting a deserialized object |
| **L5** Abstract classes and abstract methods | `Person.getRole()`, `SportsActivity.calculateMonthlyFee()/getCategory()/describe()` |
| **L5** `Comparable` and generic sorting | `SportsActivity implements Comparable<SportsActivity>`, `ActivitySorter.sort(List<T extends Comparable<? super T>>)` uses `Collections.sort` |
| **L5** Interfaces | `Payable`, `Reportable`; `Enrollment` implements both `Payable` and `Reportable` |
| **L5** Class design guidelines | see §5 of `design.md` (cohesion, consistency, encapsulation, clarity, instance vs static) |
| **L6** try / throw / catch, propagation | Service layer throws, UI layer catches and shows a dialog (`BaseScreen.runSafely`, `UiKit.handle`) |
| **L6** Custom exception classes | `ClubException` and its 8 subclasses |
| **L6** Finally / resource safety | `try (ObjectInputStream ...)` in `PersistenceService` closes the stream even on failure |

## 4. Realistic ceiling for the deliverable

The system is intentionally small (about 40 classes, ~3,000 lines) so that every line can be
explained in the presentation. The rubric rewards *understanding*, not size: each requested
OOP concept appears in a place the examiner can point at, and every screen is exercised by the
console self test or the demo data.
