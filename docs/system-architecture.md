# System Architecture – Impulse Sports Club Management System

## 1. Architectural style

The system uses a **layered architecture**. Each layer only talks to the layer directly below it.
That is why the JavaFX member app and the console demo can share exactly the same business logic,
and why the JUnit tests can test the model classes without starting the GUI.

```mermaid
flowchart TB
    subgraph PL["Presentation layer"]
        direction LR
        GUI["JavaFX member app<br/>sign in · join · 8 member pages"]
        MAIN["Main<br/>(console demo)"]
    end

    subgraph SL["Service layer (business rules)"]
        CLUB["SportsClub<br/>register · pay · assign coach · schedule · sort · reports"]
        SEED["DataSeeder<br/>sample data"]
    end

    subgraph DL["Domain model layer"]
        direction LR
        PEOPLE["model<br/>Person · Member · Coach<br/>+ enums"]
        ACT["activity<br/>SportsActivity · TeamSport<br/>Swimming · Tennis · Basketball<br/>Volleyball · Football"]
        PAY["payment<br/>Payment · PaymentStatus<br/>PaymentMethod"]
        SCH["schedule<br/>Schedule"]
    end

    subgraph TL["Tests (folder test/)"]
        TEST["JUnit 5<br/>PaymentTest · FootballTest"]
    end

    subgraph CC["Cross-cutting packages"]
        direction LR
        INT["interfaces<br/>Displayable · Payable"]
        EXC["exceptions<br/>6 checked exceptions"]
        UTIL["util<br/>GenericSort · Validator"]
    end

    GUI --> CLUB
    GUI --> SEED
    MAIN --> CLUB
    MAIN --> SEED
    SEED --> CLUB
    CLUB --> PEOPLE
    CLUB --> ACT
    CLUB --> PAY
    CLUB --> SCH
    DL --> CC
    SL --> CC
    TEST --> PAY
    TEST --> ACT
```

| Layer | Package(s) | Responsibility | Knows about |
|---|---|---|---|
| Presentation | `sportsclub.gui`, `sportsclub` (`Main`) | Show data, read user input, turn exceptions into messages | Service layer (and model objects for display) |
| Service | `sportsclub.service` | Stores the collections and runs the business rules: capacity, duplicates, schedule clashes, coach hours, payments. Also sorting, reports and ID generation | Domain model, util, exceptions |
| Domain model | `model`, `activity`, `payment`, `schedule` | The real-world objects, their data, validation and behaviour (fees, conflicts, registration) | interfaces, util, exceptions |
| Cross-cutting | `interfaces`, `exceptions`, `util` | Shared contracts, error types and helpers | Nothing above them |
| Tests | `test/sportsclub/payment`, `test/sportsclub/activity` | JUnit 5 unit tests for `Payment` and `Football`, kept separate from the real code | The classes they test (no JavaFX) |

**Rule:** no model or service class imports JavaFX, and no GUI class contains a business rule.

## 2. Package structure

```mermaid
flowchart LR
    gui["sportsclub.gui"] --> service
    main["sportsclub<br/>Main"] --> service
    service["sportsclub.service"] --> model["sportsclub.model"]
    service --> activity["sportsclub.activity"]
    service --> payment["sportsclub.payment"]
    service --> schedule["sportsclub.schedule"]
    service --> util["sportsclub.util"]
    model <--> activity
    payment --> model
    payment --> activity
    schedule --> activity
    model --> interfaces["sportsclub.interfaces"]
    activity --> interfaces
    payment --> interfaces
    schedule --> interfaces
    model --> exceptions["sportsclub.exceptions"]
    activity --> exceptions
    payment --> exceptions
    service --> exceptions
    gui --> exceptions
    tests["test/<br/>PaymentTest · FootballTest"] --> payment
    tests --> activity
```

`model` and `activity` depend on each other on purpose: a `Member` holds the activities they
joined, and an activity holds its members and coach. This two-way link is kept consistent
because changes only go through `Member.registerSport(...)` and `SportsActivity.assignCoach(...)`.

```
src/sportsclub/
├── Main.java                      ← console demo
├── interfaces/   Displayable, Payable
├── model/        Person, Member, Coach, SkillLevel, MembershipType, ActivityStatus, SportType
├── activity/     SportsActivity, TeamSport, Swimming, Tennis, Basketball, Volleyball, Football
├── payment/      Payment, PaymentStatus, PaymentMethod
├── schedule/     Schedule
├── service/      SportsClub, DataSeeder
├── exceptions/   EntityNotFound, DuplicateEntity, ActivityFull, MemberNotEligible,
│                 InvalidAssignment, Payment
├── util/         GenericSort, Validator
└── gui/          Launcher, ImpulseApp, Theme, WelcomePage, JoinPage,
                  MemberPage, HomePage, ActivitiesPage, MyActivitiesPage, TimetablePage,
                  PaymentsPage, PayPage, CoachesPage, ProfilePage, fonts/, images/

test/sportsclub/
├── payment/      PaymentTest
└── activity/     FootballTest
```

## 3. Member app structure

The app is used by **members**: they only see and change their own data.

```mermaid
flowchart LR
    L[Launcher] --> A["ImpulseApp<br/>club · signed-in member · scene"]
    A --> W["WelcomePage<br/>sign in"]
    W -- "Join Impulse" --> J["JoinPage<br/>join form"]
    J -- "Back to sign in" --> W
    W -- "authenticate()" --> H
    J -- "addMember()" --> H
    subgraph MP["MemberPage: sidebar · title · message · content"]
        H[HomePage]
        AC[ActivitiesPage]
        MA[MyActivitiesPage]
        T[TimetablePage]
        P[PaymentsPage]
        PP["PayPage<br/>pay one bill"]
        CO[CoachesPage]
        PR[ProfilePage]
    end
    H & AC -- "reserve()" --> P
    MA & P -- "Pay now" --> PP
    PP -- "after paying" --> P
    MP --> CLUB[SportsClub]
    MP -- "Sign out" --> W
```

* **One scene, many pages.** `ImpulseApp` keeps one `Scene` and changes its root: `app.showPage(new HomePage(app))`.
  Every page builds itself in its constructor. To show new data after a change, the page is simply created again.
* **Sign-in:** a member signs in with their membership ID and email (`SportsClub.authenticate`). Joining creates a new `Member` with a generated ID (`SportsClub.addMember`, which rejects an email already in use). The signed-in member is kept in `ImpulseApp` (`setMember` / `getMember`).
* **`MemberPage`:** the superclass of the 8 member pages. It builds the sidebar (logo, member card, one button per page, sign out), the title, a message label and the `content` box. It also has the methods several pages need: `reserve()`, `myPayments()`, `amountDue()`, `myPriceFor()`, `mySessions()`, `receiptText()`.
* **Messages instead of dialogs:** `showMessage(text)` (green) and `showError(text)` (red) show a label at the top of the page. There are no pop-up windows.
* **Event handling:** lambdas in `setOnAction` (buttons, combo boxes, check boxes) and `setOnMouseEntered` / `setOnMouseExited` (button hover colour).
* **Property binding:** on `JoinPage` and `PayPage` the main button is disabled until a check box is ticked.
* **Styling:** the green palette of onevill.org, the Mulish font and the Impulse logo. All styles are `String` constants in `Theme.java`, applied with `setStyle(...)` (no CSS file).

## 4. Main flows

### 4.1 A member reserves an activity

```mermaid
sequenceDiagram
    actor U as Member
    participant V as ActivitiesPage (MemberPage.reserve)
    participant C as SportsClub
    participant M as Member
    participant A as SportsActivity
    participant P as Payment

    U->>V: clicks Reserve on an activity card
    V->>C: registerMemberToActivity(memberId, activityId)
    C->>C: findMemberById() / findActivityById()
    Note right of C: EntityNotFoundException if an ID is wrong
    C->>M: registerSport(activity)
    M->>M: status ACTIVE? already registered?
    Note right of M: MemberNotEligibleException / DuplicateEntityException
    M->>A: addParticipant(member)
    A->>A: hasAvailableSlots()?
    Note right of A: ActivityFullException if full
    A-->>M: ok
    M-->>C: "registered" message
    C->>P: new Payment(id, member, activity)
    P->>A: calculateFee()  (polymorphic – Swimming, Tennis, ...)
    P->>P: − membership discount + private-session fee
    C-->>V: Payment (PENDING)
    alt no exception
        V-->>U: PaymentsPage with a green message "Your place is reserved!" and the new bill
    else an exception was caught
        V-->>U: red message at the top of the Activities page (e.g. "Football U-16 is full (22/22).")
    end
```

### 4.2 Paying (PayPage, with a background thread)

```mermaid
sequenceDiagram
    actor U as Member
    participant D as PayPage (JavaFX thread)
    participant W as worker Thread
    participant C as SportsClub
    participant P as Payment
    U->>D: method + card number, expiry, CVV
    U->>D: ticks "I confirm…" (binding enables Pay now) → Pay now
    D->>D: Validator: Luhn check, expiry, CVV
    Note right of D: IllegalArgumentException → red message, the form keeps the input
    D->>D: untick the box (binding disables Pay now), show "Processing your payment..."
    D->>W: new Thread(...).start()
    W->>W: Thread.sleep(1000)
    W->>D: Platform.runLater(finishPayment)
    D->>C: processPayment(paymentId, method)
    C->>P: processPayment(method)
    alt status == PENDING
        P->>P: status = COMPLETED, paidAt = now
        C-->>D: Payment
        D-->>U: PaymentsPage with "Payment successful!" and the receipt
    else already COMPLETED / CANCELLED / REFUNDED
        P-->>D: PaymentException
        D-->>U: red message on the PayPage
    end
```

Only the JavaFX thread may change the screen, so the worker thread does not touch any control. It only waits,
then hands the rest of the work back to the JavaFX thread with `Platform.runLater(...)`.

Payment states:

```mermaid
stateDiagram-v2
    [*] --> PENDING : registerMemberToActivity()
    PENDING --> COMPLETED : processPayment()
    PENDING --> CANCELLED : cancelPayment() / member unregistered
    COMPLETED --> REFUNDED : cancelPayment()
    CANCELLED --> [*]
    REFUNDED --> [*]
```

### 4.3 Adding a schedule (club side, through the service)

1. The `Schedule` constructor checks the input (`isValid()`: start time is before end time, no null fields) → `IllegalArgumentException`.
2. `SportsClub.addSchedule()` checks that the activity belongs to the club → `EntityNotFoundException`, and that the ID is unused → `DuplicateEntityException`.
3. Every existing schedule is checked with `conflictsWith()`: same day **and** times overlap **and** same location, activity or coach → `InvalidAssignmentException` ("time slot not available").
4. The coach's total weekly hours must stay within `workingHours` → `InvalidAssignmentException`.

## 5. Error-handling strategy

```mermaid
flowchart TB
    T[Throwable] --> E[Exception]
    E --> RE[RuntimeException]
    RE --> IAE["IllegalArgumentException<br/>(invalid input – thrown by Validator)"]
    IAE --> NFE["NumberFormatException<br/>(turned into a clear message)"]
    E --> NF[EntityNotFoundException]
    E --> DE[DuplicateEntityException]
    E --> AF[ActivityFullException]
    E --> MN[MemberNotEligibleException]
    E --> IA[InvalidAssignmentException]
    E --> PE[PaymentException]
```

* **Unchecked** `IllegalArgumentException` → bad data (empty name, negative price, invalid email/phone,
  end time before start time, text instead of a number). Thrown by setters and constructors through `Validator`, so an object can never be built in an invalid state.
* **Checked** exceptions (6 classes, each `extends Exception`) → expected situations that break a business rule.
  Each service method declares exactly which of them it can throw, and the compiler forces callers to handle them.
* **Where they are caught:**

  | Caller | How |
  |---|---|
  | `Main` (console) | multi-catch, e.g. `catch (EntityNotFoundException \| PaymentException e)`, and `try / catch / finally` |
  | GUI | each action (sign in, join, reserve, pay, cancel, save profile) has its own `try / catch` with **one `catch` per exception** the service method declares. The message is shown in a red label at the top of the page with `showError(e.getMessage())` |
  | GUI forms | the form stays on screen with what the user typed, so the mistake can be corrected. `NumberFormatException` is caught before `IllegalArgumentException` (it is a subclass) |
  | Unit tests | `assertThrows(...)` checks that `Payment` and `Football` throw the right exception, and `assertEquals` checks its message |

## 6. Testing

```mermaid
flowchart LR
    BAT["run-tests.bat"] --> JC["javac<br/>src (without gui) + test"]
    JC --> JU["JUnit 5 console launcher<br/>lib/junit-platform-console-standalone-1.11.4.jar"]
    JU --> PT["PaymentTest<br/>16 methods · 20 runs"]
    JU --> FT["FootballTest<br/>16 methods · 18 runs"]
    PT --> PAY[Payment]
    FT --> FB["Football<br/>(+ TeamSport, SportsActivity)"]
```

* Test code lives in `test/`, **separate from the real code**, in the same package as the class it tests.
* The tests only use the model classes, so they need **no JavaFX** and run in a fraction of a second.
* Each test class creates fresh objects in a `@BeforeEach` method, so no test depends on another one.
* Result: **38 tests, 0 failed**.
