# Class Diagrams – Impulse Sports Club Management System

> Rendered automatically on GitHub and in VS Code (with a Mermaid preview extension).
> A PlantUML version of all three diagrams is in [class-diagram.puml](class-diagram.puml).
>
> 1. [Model, service and exceptions](#1-model-service-and-exceptions)
> 2. [JavaFX member app](#2-javafx-member-app)
> 3. [Unit tests (JUnit 5)](#3-unit-tests-junit-5)

Legend: `+` public, `-` private, `#` protected, *italic / `<<abstract>>`* = abstract,
`<|--` inheritance, `<|..` implements, `-->` association, `o--` aggregation, `..>` dependency.

## 1. Model, service and exceptions

```mermaid
classDiagram
    direction TB

    %% ===================== Interfaces =====================
    class Displayable {
        <<interface>>
        +getDetails() String
        +displayInfo() void
    }
    class Payable {
        <<interface>>
        +getPrice() double
        +calculateFee() double
        +processPayment() void
    }
    class Comparable~T~ {
        <<interface>>
        +compareTo(T other) int
    }

    %% ===================== People =====================
    class Person {
        <<abstract>>
        -id: int
        -name: String
        -age: int
        -phone: String
        -email: String
        #Person(id, name, age, phone, email)
        +getRole()* String
        #basicDetails() String
        +getters / setters()
        +equals(Object) boolean
        +hashCode() int
    }
    class Member {
        -skillLevel: SkillLevel
        -membershipType: MembershipType
        -privateSessions: boolean
        -activityStatus: ActivityStatus
        -registeredActivities: List~SportsActivity~
        +registerSport(SportsActivity) String
        +unregisterSport(SportsActivity) void
        +isRegisteredIn(SportsActivity) boolean
        +hasPrivateSessions() boolean
        +suspend() void
        +activate() void
        +getRole() String
        +getDetails() String
    }
    class Coach {
        -specialitySport: SportType
        -yearsOfExperience: int
        -salary: double
        -workingHours: int
        -privateSessions: boolean
        -assignedActivities: List~SportsActivity~
        +canCoach(SportsActivity) boolean
        +assignActivity(SportsActivity) void
        +unassignActivity(SportsActivity) void
        +calculateMonthlyPay() double
        +hasPrivateSessions() boolean
        +getRole() String
        +getDetails() String
    }

    %% ===================== Activities =====================
    class SportsActivity {
        <<abstract>>
        -sportId: int
        -sportName: String
        -price: double
        -capacity: int
        -coach: Coach
        -participants: List~Member~
        +trainingDuration()* String
        +equipment()* String
        +getSportType()* SportType
        #specificDetails()* String
        +calculateFee() double
        +hasAvailableSlots() boolean
        +getAvailableSlots() int
        +addParticipant(Member) void
        +removeParticipant(Member) void
        +assignCoach(Coach) void
        +removeCoach() void
        +compareTo(SportsActivity) int
        +getDetails() String
        +getParticipantsCount() int
    }
    class TeamSport {
        <<abstract>>
        +TEAM_KIT_FEE: double$
        -teamSize: int
        +getNumberOfTeams() int
        +setTeamSize(int) void
        +calculateFee() double
        #teamDetails() String
    }
    class Swimming {
        -poolDepth: int
        -hasLifeGuard: boolean
        -noOfLanes: int
        -noOfPools: int
        +calculateFee() double
    }
    class Tennis {
        -equipmentProvided: boolean
        -courtType: String
        +equipmentProvided() boolean
        +calculateFee() double
    }
    class Basketball {
        -basketHeight: int
    }
    class Volleyball {
        -netHeight: int
    }
    class Football {
        +DEFAULT_TEAM_SIZE: int$
        +GRASS_FIELD_FEE: double$
        -fieldType: String
        +setFieldType(String) void
        +calculateFee() double
    }

    %% ===================== Payment & Schedule =====================
    class Payment {
        +PRIVATE_SESSION_FEE: double$
        -paymentId: int
        -member: Member
        -activity: SportsActivity
        -amount: double
        -issueDate: LocalDate
        -status: PaymentStatus
        -method: PaymentMethod
        -paidAt: LocalDateTime
        +getPrice() double
        +calculateFee() double
        +processPayment() void
        +processPayment(PaymentMethod) void
        +cancelPayment() void
        +includesPrivateSessions() boolean
        +isPaid() boolean
    }
    class Schedule {
        -scheduleId: int
        -activity: SportsActivity
        -day: DayOfWeek
        -startTime: LocalTime
        -endTime: LocalTime
        -location: String
        +hasTimeConflict(Schedule) boolean
        +conflictsWith(Schedule) boolean
        +isValid() boolean
        +displaySchedule() void
        +getDurationMinutes() long
        +compareTo(Schedule) int
    }

    %% ===================== Enums =====================
    class SkillLevel {
        <<enumeration>>
        BEGINNER
        INTERMEDIATE
        ADVANCED
        PROFESSIONAL
    }
    class MembershipType {
        <<enumeration>>
        BASIC
        SILVER
        GOLD
        PLATINUM
        -discountRate: double
        +getDiscountRate() double
    }
    class ActivityStatus {
        <<enumeration>>
        ACTIVE
        INACTIVE
        SUSPENDED
    }
    class SportType {
        <<enumeration>>
        SWIMMING
        BASKETBALL
        TENNIS
        VOLLEYBALL
        FOOTBALL
    }
    class PaymentStatus {
        <<enumeration>>
        PENDING
        COMPLETED
        CANCELLED
        REFUNDED
    }
    class PaymentMethod {
        <<enumeration>>
        CASH
        CREDIT_CARD
        DEBIT_CARD
        BANK_TRANSFER
        MOBILE_WALLET
    }

    %% ===================== Service & utilities =====================
    class SportsClub {
        -name: String
        -members: List~Member~
        -coaches: List~Coach~
        -activities: List~SportsActivity~
        -schedules: List~Schedule~
        -payments: List~Payment~
        -nextPaymentId: int
        +addMember / removeMember / findMemberById()
        +authenticate(memberId, email) Member
        +addCoach / removeCoach / findCoachById()
        +addActivity / removeActivity / findActivityById()
        +assignCoach(coachId, activityId) void
        +registerMemberToActivity(memberId, activityId) Payment
        +unregisterMemberFromActivity(memberId, activityId) void
        +processPayment(paymentId, PaymentMethod) Payment
        +cancelPayment(paymentId) Payment
        +addSchedule(Schedule) void
        +getActivitiesSortedByPrice() SportsActivity[]
        +getActivitiesSorted(Comparator) SportsActivity[]
        +getWeeklySchedule() List~Schedule~
        +getScheduleOfMember(memberId) List~Schedule~
        +getOutstandingBalance(memberId) double
        +getTotalRevenue() double
        +displayAll...() void
    }
    class GenericSort {
        <<utility>>
        +sort(E[] list)$ void
        +sort(E[] list, Comparator)$ void
        +sort(List~E~ list)$ void
        +sort(List~E~ list, Comparator)$ void
    }
    class Validator {
        <<utility>>
        +requireText()$ String
        +requirePositive()$ int
        +requireEmail()$ String
        +requirePhone()$ String
        +requireRange()$ int
    }
    class DataSeeder {
        +createSampleClub()$ SportsClub
    }
    class Main {
        +main(String[] args)$ void
    }

    %% ===================== Exceptions =====================
    class Exception
    class ActivityFullException
    class PaymentException
    class EntityNotFoundException
    class DuplicateEntityException
    class MemberNotEligibleException
    class InvalidAssignmentException

    %% ===================== Relationships =====================
    Displayable <|.. Person
    Displayable <|.. SportsActivity
    Displayable <|.. Payment
    Displayable <|.. Schedule
    Payable <|.. Payment
    Comparable <|.. SportsActivity
    Comparable <|.. Schedule

    Person <|-- Member
    Person <|-- Coach

    SportsActivity <|-- Swimming
    SportsActivity <|-- Tennis
    SportsActivity <|-- TeamSport
    TeamSport <|-- Basketball
    TeamSport <|-- Volleyball
    TeamSport <|-- Football

    Member "0..*" -- "0..*" SportsActivity : registers in
    Coach "0..1" -- "0..*" SportsActivity : coaches
    Payment "0..*" --> "1" Member : paid by
    Payment "0..*" --> "1" SportsActivity : for
    Schedule "0..*" --> "1" SportsActivity : time slot of

    Member --> SkillLevel
    Member --> MembershipType
    Member --> ActivityStatus
    Coach --> SportType
    SportsActivity ..> SportType
    Payment --> PaymentStatus
    Payment --> PaymentMethod

    SportsClub "1" o-- "0..*" Member
    SportsClub "1" o-- "0..*" Coach
    SportsClub "1" o-- "0..*" SportsActivity
    SportsClub "1" o-- "0..*" Schedule
    SportsClub "1" o-- "0..*" Payment
    SportsClub ..> GenericSort : uses
    SportsClub ..> ActivityFullException : throws
    SportsClub ..> InvalidAssignmentException : throws
    SportsClub ..> EntityNotFoundException : throws
    DataSeeder ..> SportsClub : creates
    Main ..> DataSeeder
    Main ..> SportsClub

    Exception <|-- ActivityFullException
    Exception <|-- PaymentException
    Exception <|-- EntityNotFoundException
    Exception <|-- DuplicateEntityException
    Exception <|-- MemberNotEligibleException
    Exception <|-- InvalidAssignmentException
```

### Reading the diagram

| Relationship | Where | Meaning |
|---|---|---|
| **Inheritance (abstract superclass)** | `Person` → `Member`, `Coach` | Shared personal data lives once in `Person`. |
| **Inheritance (multi-level)** | `SportsActivity` → `TeamSport` → `Basketball` / `Volleyball` / `Football` | `teamSize` is shared by team sports only, so it sits in an intermediate abstract class. |
| **Interface implementation** | `Payment` implements `Payable`; `Person`, `SportsActivity`, `Payment`, `Schedule` implement `Displayable`; `SportsActivity`, `Schedule` implement `Comparable` | Unrelated classes share a contract. |
| **Many-to-many association** | `Member` ↔ `SportsActivity` | A member joins many activities; an activity has many members (bidirectional, kept in sync by `registerSport`). |
| **One-to-many association** | `Coach` ↔ `SportsActivity` | A coach leads several activities; each activity has at most one coach. |
| **Aggregation** | `SportsClub` ◇— everything | The club manages the collections of all objects. |
| **Dependency** | `SportsClub` ..> `GenericSort` | Uses the generic sort to order activities and schedules. |
| **Checked exceptions** | 6 classes `extends Exception` | Each `SportsClub` method declares exactly which ones it can throw. |

## 2. JavaFX member app

The GUI is for **club members**. It is a separate layer (package `sportsclub.gui`) that **uses** the service
(`SportsClub`) and never contains business rules. Each page is one class that builds itself in its constructor;
to show new data the page is simply created again.

```mermaid
classDiagram
    direction TB

    class Application {
        <<JavaFX>>
        +start(Stage)* void
    }
    class HBox {
        <<JavaFX>>
    }
    class BorderPane {
        <<JavaFX>>
    }
    class Launcher {
        +main(String[] args)$ void
    }
    class ImpulseApp {
        -club: SportsClub
        -member: Member
        -scene: Scene
        +start(Stage) void
        +showPage(Parent) void
        +signOut() void
        +getClub() SportsClub
        +getMember() Member
        +setMember(Member) void
        -createClub() SportsClub
    }
    class Theme {
        <<utility>>
        +FOREST, LIME, PAPER, ...: String$
        +TITLE, CARD, BUTTON, FIELD, ...: String$
        +sportColor(SportType)$ String
        +loadFonts()$ void
        +logo(double)$ ImageView
        +label(String, String)$ Label
        +card(Node...)$ VBox
        +button(String)$ Button
        +whiteButton(String)$ Button
        +redButton(String)$ Button
        +badge(String, String, String)$ Label
        +money(double)$ String
        +pretty(String)$ String
    }
    class WelcomePage {
        -app: ImpulseApp
        -idField: TextField
        -emailField: TextField
        -message: Label
        -signIn() void
        +createBrandPanel()$ VBox
    }
    class JoinPage {
        -app: ImpulseApp
        -nameField, ageField, phoneField, emailField: TextField
        -skillBox: ComboBox~SkillLevel~
        -planBox: ComboBox~MembershipType~
        -privateBox: CheckBox
        -rulesBox: CheckBox
        -join() void
    }
    class MemberPage {
        #app: ImpulseApp
        #club: SportsClub
        #member: Member
        #content: VBox
        -message: Label
        +MemberPage(app, title, subtitle)
        +showMessage(String) void
        +showError(String) void
        -createSidebar(String) VBox
        #reserve(SportsActivity) void
        #numberBox(String, String, String) VBox
        #myPayments() List~Payment~
        #amountDue() double
        #myPriceFor(SportsActivity) double
        #mySessions() List~Schedule~
        #receiptText(Payment) String
    }
    class HomePage {
        -createSuggestion(SportsActivity) HBox
    }
    class ActivitiesPage {
        -sportBox: ComboBox~String~
        -sortBox: ComboBox~String~
        -cards: FlowPane
        -showCards() void
    }
    class MyActivitiesPage {
        -cancelReservation(SportsActivity) void
    }
    class TimetablePage {
        -wholeClubBox: CheckBox
        -showWeek() void
    }
    class PaymentsPage {
        +statusBadge(Payment)$ Label
    }
    class PayPage {
        -payment: Payment
        -methodBox: ComboBox~PaymentMethod~
        -cardNumberField, expiryField, cvvField: TextField
        -confirmBox: CheckBox
        -pay() void
        -finishPayment(PaymentMethod) void
    }
    class CoachesPage {
        -createCard(Coach) VBox
    }
    class ProfilePage {
        -saveDetails() void
        -changePlan() void
    }
    class SportsClub
    class Member

    Application <|-- ImpulseApp
    HBox <|-- WelcomePage
    HBox <|-- JoinPage
    BorderPane <|-- MemberPage
    MemberPage <|-- HomePage
    MemberPage <|-- ActivitiesPage
    MemberPage <|-- MyActivitiesPage
    MemberPage <|-- TimetablePage
    MemberPage <|-- PaymentsPage
    MemberPage <|-- PayPage
    MemberPage <|-- CoachesPage
    MemberPage <|-- ProfilePage

    Launcher ..> ImpulseApp : launches
    ImpulseApp --> "1" SportsClub : club
    ImpulseApp --> "0..1" Member : signed-in member
    WelcomePage --> ImpulseApp
    JoinPage --> ImpulseApp
    MemberPage --> ImpulseApp
    WelcomePage ..> JoinPage : opens
    MemberPage ..> SportsClub : calls the service
    PaymentsPage ..> PayPage : Pay now
    MyActivitiesPage ..> PayPage : Pay now
    PayPage ..> PaymentsPage : after paying
    MemberPage ..> Theme : styles
```

| Relationship | Where | Meaning |
|---|---|---|
| **Inheritance from JavaFX classes** | `ImpulseApp extends Application`, `WelcomePage` / `JoinPage extends HBox`, `MemberPage extends BorderPane` | JavaFX supplies the life cycle and the layout. We add the content. |
| **Superclass for the member pages** | `MemberPage` → 8 pages | `MemberPage` builds the sidebar, title, message label and `content` box; each page only adds its own boxes to `content`. It also holds the methods several pages need (`reserve`, `myPayments`, `myPriceFor`, …). |
| **Association** | `ImpulseApp` → `SportsClub`, `Member`; every page → `ImpulseApp` | All pages get the club and the signed-in member from the same `ImpulseApp`, and change page with `app.showPage(...)`. |
| **Dependency** | pages → `Theme` | Every colour and style is a `String` constant in `Theme`, applied with `setStyle(...)`. |
| **Property binding** (Lab 9) | `JoinPage`, `PayPage` | The *Create my account* / *Pay now* button is disabled until its check box is ticked: `button.disableProperty().bind(box.selectedProperty().not())`. |
| **Thread** (Lab 11) | `PayPage.pay()` | A background `Thread` waits 1 second, then `Platform.runLater(...)` calls `finishPayment()` on the JavaFX thread. |

## 3. Unit tests (JUnit 5)

The tests are in a separate folder (`test/`), in the **same package** as the class they test.

```mermaid
classDiagram
    direction LR

    class PaymentTest {
        -DELTA: double = 0.001$
        -coach: Coach
        -swimming: Swimming
        -member: Member
        -payment: Payment
        ~setUp() void
        ~16 test methods with @Test / @RepeatedTest
    }
    class FootballTest {
        -DELTA: double = 0.001$
        -football: Football
        -footballCoach: Coach
        -swimmingCoach: Coach
        -member: Member
        ~setUp() void
        ~16 test methods with @Test / @RepeatedTest
    }
    class Assertions {
        <<JUnit 5>>
        +assertEquals()$
        +assertTrue() / assertFalse()$
        +assertNull() / assertNotNull()$
        +assertThrows()$
        +assertAll()$
    }
    class Payment
    class Football
    class Swimming
    class Coach
    class Member

    PaymentTest ..> Payment : tests
    PaymentTest ..> Swimming
    PaymentTest ..> Coach
    PaymentTest ..> Member
    PaymentTest ..> Assertions
    FootballTest ..> Football : tests
    FootballTest ..> Coach
    FootballTest ..> Member
    FootballTest ..> Assertions
```

| Test class | Class under test | What is tested |
|---|---|---|
| `PaymentTest` (16 methods, 20 runs) | `Payment` | fee with each membership discount and the private-session fee, payment states (PENDING → COMPLETED / CANCELLED → REFUNDED), `PaymentException` and `IllegalArgumentException` |
| `FootballTest` (16 methods, 18 runs) | `Football` (and what it inherits from `TeamSport` and `SportsActivity`) | grass / artificial-turf fee, teams, participants and free places, coach assignment, `compareTo`, `ActivityFullException`, `InvalidAssignmentException`, `IllegalArgumentException` |
