<p align="center"><img src="docs/assets/impulse-logo.png" alt="Impulse Sports Club" width="220"></p>

# Impulse – Sports Club Management System

**CSE 331s / 339s – Advanced Computer Programming Project (Fall 26)**

**Impulse Sports Club** is a Java application, built with object-oriented design, for a sports club with
**members, coaches, sports activities, schedules and payments**. It has four parts:

* the **model and business logic**: plain Java with no dependencies
* a **JavaFX member app**: club members sign up or sign in, enter their details, browse and reserve activities, pay online, and follow their timetable. The GUI code is kept simple so that a beginner can read it.
* a **console demo** that walks through every OOP concept and every exception, including the club-side operations such as adding coaches and activities
* **JUnit 5 unit tests** for the `Payment` class and the `Football` activity class (see [section 11](#11-unit-testing-with-junit-5))

| Document | Content |
|---|---|
| [docs/class-diagram.md](docs/class-diagram.md) | UML class diagrams (Mermaid) for the model, the GUI and the unit tests, with an explanation of every relationship |
| [docs/class-diagram.puml](docs/class-diagram.puml) | The same three class diagrams in PlantUML |
| [docs/system-architecture.md](docs/system-architecture.md) | Layers, packages, page flow, sequence diagrams (reserve, pay with a thread), payment states, error handling, testing |
| [docs/assets/](docs/assets/) | The Impulse logo (transparent PNG + original) |
| [docs/screenshots/](docs/screenshots/) | Screenshots of every page |

---

## 1. How to build and run

Requirements: **JDK 17 or newer** (tested with JDK 27). The GUI also needs the **JavaFX SDK**
(tested with JavaFX 27, from <https://gluonhq.com/products/javafx/>).

### Member app (Windows)

Double-click **`run-gui.bat`**, or run it from a terminal:

```bat
run-gui.bat                                   :: uses JAVAFX_HOME, or the SDK in Downloads
run-gui.bat C:\path\to\javafx-sdk-27.0.1.1    :: or point to the SDK explicitly
```

Sign in with the demo account **member ID `1003`, email `karim@mail.com`**, or create a new account with the *New here? Join Impulse* button.
Other demo members: `1001` / `hana@mail.com`, `1002` / `nour@mail.com`, … `1008` / `mariam@mail.com`.
To pay by card, use the test number **4111 1111 1111 1111**, any future expiry date (MM/YY) and any 3-digit CVV.

By hand (any OS; replace `FX` with your SDK's `lib` folder):

```bash
javac --module-path "$FX" --add-modules javafx.controls -d out $(find src -name "*.java")
cp -r src/sportsclub/gui/fonts src/sportsclub/gui/images out/sportsclub/gui/
java  --module-path "$FX" --add-modules javafx.controls -cp out sportsclub.gui.Launcher
```

**IntelliJ IDEA:**
1. *File → Project Structure → Libraries → + Java* → select the SDK's `lib` folder.
2. Mark `src` as the *Sources Root*. IntelliJ copies the font and image files automatically.
3. Run `sportsclub.gui.Launcher` with VM options:
   `--module-path "C:\path\to\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls`

### Console demo (no JavaFX needed)

Double-click **`run-console.bat`**, or:

```bash
javac -d out-console $(find src -name "*.java" -not -path "*/gui/*")
java  -cp out-console sportsclub.Main
```

It prints 7 sections: initial data, polymorphism, generic sort, registration and payments,
schedules, exception handling (11 error cases, each caught and explained) and the final state.

### Unit tests (no JavaFX needed)

Double-click **`run-tests.bat`**, or:

```bash
javac -cp lib/junit-platform-console-standalone-1.11.4.jar -d out-test $(find src test -name "*.java" -not -path "*/gui/*")
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path out-test --scan-class-path
```

The JUnit 5 jar is included in [lib/](lib/). The result is a tree of all tests, with ✔ for each test that passed
(see [section 11](#11-unit-testing-with-junit-5)).

**IntelliJ IDEA:** mark `test` as the *Test Sources Root*, add `lib/junit-platform-console-standalone-1.11.4.jar`
as a library (or let IntelliJ add *JUnit 5* when it offers to), then right-click `PaymentTest` or `FootballTest` → *Run*.

---

## 2. The member app (GUI)

The GUI is for **club members** (the users), not for staff. Members only see and change their own data.
Club-side work (adding coaches, activities and sessions) is done through the `SportsClub` service. The console demo and `DataSeeder` show it.

| Page | What the member can do |
|---|---|
| **Welcome** | **Sign in** with member ID + email. The *New here? Join Impulse* button opens the join page. |
| **Join Impulse** | Enter name, age, phone, email, skill level, membership plan and private-session preference. The *Create my account* button only works after ticking *I agree to the club rules*. A member ID is generated. |
| **Home** | Greeting, four key numbers (activities, sessions this week, amount due, plan), the member's sessions this week, and recommended activities (cheapest first, using the generic sort) with *Reserve* |
| **Activities** | Every activity as a card showing **the member's own price** (discount and extras applied), coach, training time, weekly sessions and free places. Filter by sport; sort by price (**`Comparable` + generic sort**), name or free places (**`Comparator` + generic sort**). *Reserve* creates the first bill and opens the Payments page. |
| **My activities** | Reserved activities with sessions, this month's bill and status, *Pay now*, *Cancel reservation* |
| **Timetable** | The member's week as 7 day columns. A checkbox shows the whole club's week, with the member's sessions marked. Today is highlighted. |
| **Payments** | Amount due, total paid and plan; *Pay now* for each unpaid bill; payment history with a *Receipt* button for each payment |
| **Pay a bill** | Choose credit/debit card, mobile wallet or bank transfer (the card fields are disabled for the other methods), tick *I confirm…* to enable *Pay now*, then the payment is processed and the receipt is shown |
| **Our coaches** | Meet the coaches: speciality, experience, private sessions; the member's own coaches are marked |
| **My profile** | Edit personal information; choose another membership plan (Basic 0 % … Platinum 30 %) |

Messages (success in green, errors in red) appear **at the top of the page**. There are no pop-up windows.

![Home](docs/screenshots/home.png)

| | |
|---|---|
| ![Sign in](docs/screenshots/welcome-signin.png) | ![Join](docs/screenshots/welcome-join.png) |
| ![Activities](docs/screenshots/activities.png) | ![My activities](docs/screenshots/my-activities.png) |
| ![Timetable](docs/screenshots/timetable.png) | ![Payments](docs/screenshots/payments.png) |
| ![Coaches](docs/screenshots/coaches.png) | ![Profile](docs/screenshots/my-profile.png) |
| ![After reserving](docs/screenshots/reserved.png) | ![Pay a bill](docs/screenshots/pay.png) |
| ![Payment done, with receipt](docs/screenshots/pay-done.png) | ![Error message](docs/screenshots/welcome-error.png) |

### Design

* **Colour palette.** Taken from the stylesheet of [onevill.org](https://onevill.org/): forest greens, a lime accent and a warm paper background. It also matches the Impulse logo.

  | forest | forest 2 | forest 3 | lime | olive | green | deep green | paper | line | ink | body |
  |---|---|---|---|---|---|---|---|---|---|---|
  | `#0E2A22` | `#143529` | `#1B4232` | `#C6E86B` | `#55700F` | `#2FA04A` | `#0D5C2E` | `#F3F1E7` | `#E0DCCC` | `#14201A` | `#47544C` |

  Each sport has its own green (cards, chips, timetable blocks). The colours and styles are defined once, in [Theme.java](src/sportsclub/gui/Theme.java).
* **Typography.** The **Mulish** font (the same as onevill.org) is bundled in [gui/fonts](src/sportsclub/gui/fonts/) under the SIL Open Font License. Headings are large: page titles 38 px, hero greeting 38 px, section titles 22 px, prices 24 px.
* **Shapes.** Pill-shaped buttons and badges; white cards with 18 px rounded corners. Buttons turn lighter when the mouse is over them.
* **Logo.** The Impulse shield, cut out of its background ([docs/assets/impulse-logo.png](docs/assets/impulse-logo.png)). It is used on the welcome and join pages, in the sidebar and as the window icon.

### How the GUI code is written (beginner-friendly)

The GUI only uses what the JavaFX labs (Lab 9, 10 and 11) cover:

| Lab topic | Where it is used |
|---|---|
| **Stage, Scene, root** | `ImpulseApp.start()` creates one `Scene`. To change the page we only change its root: `scene.setRoot(new HomePage(app))`. |
| **Panes** | `HBox`, `VBox`, `GridPane` (forms), `FlowPane` (activity and coach cards), `BorderPane` (sidebar on the left, page in the centre), `ScrollPane` |
| **Controls** | `Label`, `Button`, `TextField`, `ComboBox`, `CheckBox` |
| **Style with `setStyle`** | `label.setStyle(Theme.TITLE)`. Every style is a `String` constant in `Theme`. There is no CSS file. |
| **Image / ImageView** | the logo: `new ImageView(new Image("sportsclub/gui/images/impulse-logo.png"))` |
| **Property binding** | `createButton.disableProperty().bind(rulesBox.selectedProperty().not())` on the join page, and the same for *Pay now* and the *I confirm…* box on the pay page |
| **Event handling with lambdas** | `button.setOnAction(e -> signIn())`, `comboBox.setOnAction(e -> showCards())`, `checkBox.setOnAction(e -> showWeek())` |
| **Mouse events** | `button.setOnMouseEntered(...)` / `setOnMouseExited(...)` change a button's colour when the mouse is over it |
| **Thread + `Platform.runLater`** | `PayPage` processes the payment in a background `Thread` (it waits 1 second, as if talking to the bank). Then `Platform.runLater(...)` saves the payment and shows the receipt on the JavaFX thread, because only that thread may change the screen. |

* **One class per page.** Each page builds everything in its **constructor**. To show new data after a change
  (a reservation, a payment, a saved profile) we simply **create the page again** and show it, e.g.
  `app.showPage(new PaymentsPage(app))`.
* **`MemberPage` is the superclass** of the 8 member pages (`extends BorderPane`). It builds the sidebar, the title, the
  message label and the `content` box; each subclass only adds its own boxes to `content` (**inheritance**). It also has
  the methods that several pages need: `reserve(activity)`, `myPayments()`, `myPriceFor(activity)` (which calls the
  **polymorphic** `calculateFee()` of each sport and applies the membership discount), `mySessions()`, `receiptText(payment)`.
* **Exceptions are caught where they happen.** Every button that calls the service has its own `try / catch`, with
  **one `catch` for each exception** the method declares, e.g. reserving catches `EntityNotFoundException`,
  `MemberNotEligibleException`, `DuplicateEntityException` and `ActivityFullException`. The error text is shown in a red
  label at the top of the page with `showError(e.getMessage())`. The form keeps what the user typed, so a wrong card number can be corrected.
* The GUI contains **no business rules**. It only calls `SportsClub`.

---

## 3. Project requirements and where they are met

| Requirement (from the project sheet) | Where in the code |
|---|---|
| Members, coaches, sports activities, schedules, payments | `model.Member`, `model.Coach`, `activity.*`, `schedule.Schedule`, `payment.Payment` |
| Inheritance with **abstract superclasses** | `Person` → `Member`, `Coach`; `SportsActivity` → `TeamSport` → `Basketball`, `Volleyball`, `Football`; `SportsActivity` → `Swimming`, `Tennis`; GUI: `MemberPage` → 8 pages |
| **Polymorphism** | `calculateFee()`, `trainingDuration()`, `equipment()`, `getSportType()`, `getRole()`, `getDetails()` are called through superclass or interface references |
| **At least one interface** | `Payable`, `Displayable` (our own) + `Comparable<T>` (Java) |
| **Sports activities sorted using the generic sort method** | `util.GenericSort.sort(E[])` with `E extends Comparable<? super E>`, called by `SportsClub.getActivitiesSortedByPrice()` (Activities page, Home recommendations) |
| Class design guidelines (Chapter 13) | See [section 7](#7-class-design-guidelines-chapter-13) |
| Exception handling | `exceptions` package, `Validator`, a `try / catch` in every GUI action (see [section 6](#6-exception-handling)) |
| UI | JavaFX member app (see [section 2](#2-the-member-app-gui)) |
| Unit testing | JUnit 5 tests for `Payment` (`test/sportsclub/payment/PaymentTest.java`) and `Football` (`test/sportsclub/activity/FootballTest.java`), see [section 11](#11-unit-testing-with-junit-5) |

---

## 4. From our notes to the final design

We built the design from our group's handwritten notes. Most of it was used exactly as written.
The table lists what we **added or changed**, and why.

| In the notes | In the code | Why |
|---|---|---|
| `SportsActivity` abstract with `sportId, sportName, price, capacity, participantsCount` | Same, but `participantsCount` is taken from a `List<Member> participants` | The club must know *who* joined, not only how many. A separate counter could get out of sync with the list. |
| `teamSize` repeated in Basketball, Volleyball, Football | New abstract class **`TeamSport`** holds `teamSize` | Avoids duplicate code; this gives a second level of inheritance. |
| Swimming `noOF --- : int` (unreadable) | `noOfLanes` | Most likely meaning. |
| Football: only `teamSize` | Added `fieldType` (grass / artificial turf) | Gives Football its own behaviour: grass fields add a maintenance fee. |
| Tennis: `equipmentProvided()` | Kept, plus `courtType`; rental fee when equipment is provided | Gives Tennis its own `calculateFee()`. |
| `displayInfo()` abstract void | Interface **`Displayable`**: abstract `getDetails(): String` + default `displayInfo()` that prints it | The GUI needs the text as a String. Each class still overrides its own version (polymorphism). |
| `Payable` with `calculateFee(), getPrice(), processPayment()`; `Payment implements Payable` | Exactly that, plus `cancelPayment()` | As in the notes. |
| `skillLevel`, `membershipType`, `activityStatus`, `status` as `String` | **Enums**: `SkillLevel`, `MembershipType` (holds the discount %), `ActivityStatus`, `PaymentStatus`, plus `PaymentMethod`, `SportType` | Typos become impossible (a String could hold "gld"), and the compiler checks the values. |
| `specialitySport: String` (Coach) | `SportType` enum + `canCoach(activity)` | Lets us reject a tennis coach being assigned to football. |
| `privateSessions(): boolean` in Member and Coach | `hasPrivateSessions()` in both; a member pays the private-session fee only if the coach offers them | Connects the two fields with a real rule. |
| `registerSport(): String` | `registerSport(SportsActivity): String`, keeps both sides of the link in sync | |
| Schedule (proposed class) | Used as proposed; added `conflictsWith()` (same location/coach/activity), `Comparable` (day, time), `getDurationMinutes()` | Overlapping times alone are fine (two different pools); a real clash needs a shared resource. |
| A manager class was not in the notes | **`SportsClub`** (like `LibraryManager` in the example) | One place for all collections and business rules, used by both the GUI and the console. |
| Exception hierarchy slide | 6 checked exceptions (each `extends Exception`) + `IllegalArgumentException` for bad input | |
| Coach `workingHours` | Used as the maximum hours per week; schedules/assignments that go over it are rejected | Gives the field a purpose. |
| `id: int  « club membership id »` | Members sign in with this ID + their email (`SportsClub.authenticate`); each email can be used only once | Lets the GUI serve the member who is using it. |

---

## 5. Classes explained

### 5.1 Interfaces (`sportsclub.interfaces`)
* **`Payable`**: `getPrice()`, `calculateFee()`, `processPayment()`. Implemented by `Payment`.
* **`Displayable`**: `getDetails()` (abstract) and `displayInfo()` (default method). Implemented by `Person`, `SportsActivity`, `Payment` and `Schedule`, four classes with no other link, so one `List<? extends Displayable>` can print any of them.
* **`Comparable<T>`** (Java): `SportsActivity` compares by **price**; `Schedule` by **day, then start time**.

### 5.2 People (`sportsclub.model`)
* **`Person`** *(abstract)*: `id` (club membership ID, `final`), `name`, `age`, `phone`, `email`, with validating setters. Abstract `getRole()`. `equals/hashCode` use the ID.
* **`Member`**: `skillLevel`, `membershipType`, `privateSessions`, `activityStatus`, `registeredActivities`. `registerSport()` checks that the status is ACTIVE, that the member is not already registered, and that the activity has room. Also has `suspend()` and `activate()`.
* **`Coach`**: `specialitySport`, `yearsOfExperience`, `salary`, `workingHours`, `privateSessions`, `assignedActivities`. `canCoach()`, `assignActivity()`, `calculateMonthlyPay()` (salary + 150 per year of experience).

### 5.3 Sports activities (`sportsclub.activity`)
* **`SportsActivity`** *(abstract)*: common data and behaviour: `hasAvailableSlots()`, `addParticipant()`, `assignCoach()`, `compareTo()` (by price). It declares the abstract methods `trainingDuration()`, `equipment()`, `getSportType()` and `specificDetails()`. `getDetails()` is a final **template method**: it combines the common text with each subclass's `specificDetails()`.
* **`TeamSport`** *(abstract)*: `teamSize`, `getNumberOfTeams()`, and adds a team-kit fee.
* **`Swimming`**: `poolDepth`, `hasLifeGuard`, `noOfLanes`, `noOfPools`. Adds a lifeguard fee.
* **`Tennis`**: `equipmentProvided`, `courtType`. Adds a rental fee when equipment is provided.
* **`Basketball`** (`basketHeight`), **`Volleyball`** (`netHeight`), **`Football`** (`fieldType`, adds a grass-field fee).

**Monthly fee calculation (polymorphic):**

| Activity | `calculateFee()` |
|---|---|
| Swimming | price + 50 if a lifeguard is on duty |
| Tennis | price + 80 if the club provides the equipment |
| Basketball / Volleyball | price + 30 team kit (inherited from `TeamSport`) |
| Football | `super.calculateFee()` (price + 30) + 40 for a natural-grass field |

**Final payment amount** = `activity.calculateFee()` × (1 − membership discount) + 200 if the member wants private sessions **and** the coach offers them.
Membership discounts: BASIC 0 %, SILVER 10 %, GOLD 20 %, PLATINUM 30 %. Amounts are shown in EGP.

### 5.4 Payments (`sportsclub.payment`)
* **`Payment`** implements `Payable`: `paymentId`, `member`, `activity`, `amount` (fixed when the payment is created), `status`, `method`, dates.
  `processPayment()` / `processPayment(PaymentMethod)` (overloaded) work only when PENDING. `cancelPayment()` turns PENDING into CANCELLED and COMPLETED into REFUNDED.
* **`PaymentStatus`**: PENDING, COMPLETED, CANCELLED, REFUNDED. **`PaymentMethod`**: CASH, cards, bank transfer, mobile wallet. The member app offers the online methods; cash is paid at the reception.

### 5.5 Schedules (`sportsclub.schedule`)
* **`Schedule`**: `scheduleId`, `activity`, `day` (`DayOfWeek`), `startTime`, `endTime` (`LocalTime`), `location`.
  `isValid()`, `hasTimeConflict()` (same day + overlapping times), `conflictsWith()` (overlap **and** same location/activity/coach), `displaySchedule()`.

### 5.6 Service (`sportsclub.service`)
* **`SportsClub`**: the manager. Add/remove/find members, coaches, activities and schedules; `authenticate(id, email)`; `assignCoach`; `registerMemberToActivity` (creates a PENDING payment); `processPayment` / `cancelPayment`; sorting (`getActivitiesSortedByPrice`, `getActivitiesSorted(Comparator)`, `getWeeklySchedule`); reports; ID generation for new records. Getters return **read-only** lists.
* **`DataSeeder`**: `createSampleClub()` (5 coaches, 6 activities, 7 sessions, 4 members). `addSampleRegistrations()` adds 4 more members, 5 sessions, and some bookings and payments for the GUI.

### 5.7 Utilities (`sportsclub.util`)
* **`GenericSort`**: generic selection sort / insertion sort:
  ```java
  public static <E extends Comparable<? super E>> void sort(E[] list)
  public static <E> void sort(E[] list, Comparator<? super E> comparator)
  public static <E extends Comparable<? super E>> void sort(List<E> list)
  public static <E> void sort(List<E> list, Comparator<? super E> comparator)
  ```
  The same method sorts `SportsActivity[]`, `Schedule` lists, `Integer[]` and `String[]`. With `? super E` it also accepts a `Swimming[]`, even though `compareTo` is written in `SportsActivity`.
* **`Validator`**: reusable checks: text, numbers, ranges, email, phone, and the payment details (**card number with the Luhn checksum**, expiry date `MM/YY`, CVV).

### 5.8 GUI (`sportsclub.gui`)
* **`Launcher`** → **`ImpulseApp`** (`extends Application`): loads the fonts and the sample data, keeps the signed-in `Member`, and shows a page with `showPage(page)` (changes the root of the scene). `signOut()` goes back to the welcome page.
* **`Theme`**: palette, style strings for `setStyle`, sport colours, font loading, logo, and small helpers (`label`, `card`, `button`, `badge`, `money`, `pretty`).
* **`WelcomePage`** (`extends HBox`): logo panel + sign-in form. **`JoinPage`** (`extends HBox`): logo panel + join form (`GridPane`).
* **`MemberPage`** (`extends BorderPane`): sidebar + title + message + `content`, and the shared member methods.
* `MemberPage` → `HomePage`, `ActivitiesPage`, `MyActivitiesPage`, `TimetablePage`, `PaymentsPage`, `PayPage`, `CoachesPage`, `ProfilePage`.
* Resources: `fonts/Mulish-*.ttf`, `images/impulse-logo.png`.

---

## 6. Exception handling

```
Exception
├── RuntimeException
│   └── IllegalArgumentException        ← invalid input (Validator, setters, constructors):
│       └── NumberFormatException          empty name, bad email/phone, wrong card number,
│                                          expired card, "abc" typed as an age, ...
├── EntityNotFoundException             unknown ID, or wrong member ID / email at sign-in
├── DuplicateEntityException            ID or email already used, member already registered
├── ActivityFullException               activity has no free places
├── MemberNotEligibleException          suspended / inactive member tries to reserve
├── InvalidAssignmentException          wrong coach speciality, coach over max hours,
│                                       or a session that clashes with another one
└── PaymentException                    pay twice, cancel an already cancelled payment
```

* **Checked exceptions for business rules.** Each of the 6 extends `Exception` directly. Each method **declares exactly the exceptions it can throw**, e.g.
  `registerMemberToActivity(...) throws EntityNotFoundException, MemberNotEligibleException, DuplicateEntityException, ActivityFullException`. The compiler forces the caller to handle each one.
* **Unchecked exceptions for bad input.** These are data-entry mistakes. Validating in every setter and constructor means an object can never be in an invalid state.
* **Console**: `Main` uses **multi-catch** (`catch (EntityNotFoundException | PaymentException e)`) and `try / catch / finally`.
* **GUI**: every action has its own `try / catch` with a separate `catch` for each exception; the message is shown in a red label at the top of the page. When a `catch` for `NumberFormatException` and one for `IllegalArgumentException` are both needed (e.g. the age field), `NumberFormatException` comes first because it is a subclass.
* **Unit tests**: `assertThrows` checks that `Payment` throws `PaymentException` and `IllegalArgumentException`, and that `Football` throws `ActivityFullException`, `InvalidAssignmentException` and `IllegalArgumentException`, in the right cases (see [section 11](#11-unit-testing-with-junit-5)).

---

## 7. Class design guidelines (Chapter 13)

| Guideline | How we applied it |
|---|---|
| **Cohesion**: one class, one purpose | `Payment` only handles payments, `Schedule` only time slots, `Validator` only validation, `GenericSort` only sorting, `SportsClub` only coordination, `Theme` only the look, each GUI page class only one page. |
| **Consistency** | Same naming everywhere (`getX/setX`, `findXById`, `addX/removeX`); every class has a constructor that sets all fields, plus `toString`, and `equals/hashCode` based on the ID. |
| **Encapsulation** | All fields are `private`. Collections are returned as `Collections.unmodifiableList(...)`. IDs are `final`. `participantsCount` is calculated, not stored. |
| **Clarity** | Clear names; behaviour is not split between classes (`calculateFee` lives in the activity, the discount in `MembershipType`). |
| **Completeness** | Classes offer the operations a user would expect (reserve *and* cancel, pay *and* see receipts, sign up *and* sign in). |
| **Instance vs static** | Static only where state is not needed (`GenericSort`, `Validator`, `Theme`, constants like `LIFEGUARD_FEE`). |
| **Inheritance vs aggregation** | *is-a* → inheritance (`Member` is a `Person`, `Football` is a `TeamSport`, `HomePage` is a `MemberPage`). *has-a* → aggregation (`SportsClub` has members; an activity has a coach; `ImpulseApp` has the signed-in member). |
| **Interfaces vs abstract classes** | Abstract classes for a strong *is-a* with shared state (`Person`, `SportsActivity`, `TeamSport`). Interfaces for abilities that unrelated classes share (`Payable`, `Displayable`, `Comparable`). |
| **Avoid invalid states** | Validation in constructors and setters. The profile form builds a temporary `Member` first, so an edit is never half-applied. `Schedule.setTimes()` changes start and end together. |
| **Separation of concerns** | Model and service never touch JavaFX. The GUI never contains business rules. |

---

## 8. OOP concepts at a glance (for the presentation)

| Concept | Example in the code |
|---|---|
| Abstraction | `Person`, `SportsActivity`, `TeamSport` are abstract; `Payable` hides *how* a fee is calculated |
| Encapsulation | private fields + validating setters + read-only lists |
| Inheritance | 3 levels: `SportsActivity → TeamSport → Football`; GUI: `BorderPane → MemberPage → HomePage` |
| Polymorphism (overriding / dynamic binding) | `activity.calculateFee()` in `Payment` runs the subclass version; `Football.calculateFee()` calls `super.calculateFee()` |
| Polymorphism (overloading) | `processPayment()` / `processPayment(PaymentMethod)`; four overloads of `GenericSort.sort` |
| Interfaces | `Payable`, `Displayable` (with a default method), `Comparable<T>`; `Comparator` lambdas in the Activities page |
| Generics | `GenericSort` with the bounded type `<E extends Comparable<? super E>>`; `List<Payment>`, `ComboBox<PaymentMethod>` in the GUI |
| Exception handling | 6 checked exceptions + unchecked validation + `try/catch/finally` + multi-catch |
| Enums with behaviour | `MembershipType` stores its own discount rate |
| Template method pattern | `SportsActivity.getDetails()` (final) calls abstract `specificDetails()` |
| Unit testing | `PaymentTest` and `FootballTest` (JUnit 5): `@BeforeEach`, `@Test`, `@DisplayName`, `@RepeatedTest`, `assertEquals`, `assertThrows`, `assertAll` |
| Event handling | lambdas in `setOnAction`, `setOnMouseEntered` / `setOnMouseExited` |
| Multithreading | `PayPage`: a `Thread` with a `Runnable` lambda, `Thread.sleep`, `Platform.runLater` |

---

## 9. Possible extensions and how small the change is

These are likely discussion questions. The design keeps each change local.

| Extension | What to change |
|---|---|
| **Add a new sport** (e.g. Handball) | 1 new class `Handball extends TeamSport` + 1 enum constant in `SportType` + a colour in `Theme.sportColor`. Cards, filters, prices, reservations and the timetable work automatically. |
| New membership plan (e.g. STUDENT 15 %) | 1 line in `MembershipType`. The sign-up form and the profile plan cards pick it up automatically. |
| New payment method (e.g. InstaPay) | 1 line in `PaymentMethod` + add it to the `methodBox` list in `PayPage`. |
| Different sort order | Pass a `Comparator` to `getActivitiesSorted(...)` and add 1 option to the "Sort by" box. |
| Another payable thing (equipment shop, locker rental) | New class `implements Payable`. |
| New page (e.g. Notifications) | New class `extends MemberPage` + 1 sidebar button (2 lines) in `MemberPage.createSidebar`. |
| More unit tests | New test class in `test/` (same package as the class under test). `run-tests.bat` finds it automatically. |
| Staff / admin app | Admin pages with their own sidebar (like `MemberPage`); the same `SportsClub` service already has all the admin methods. |
| Passwords | Add a hashed password field to `Member` and check it in `SportsClub.authenticate`. |
| Change the look | Edit the colours and style strings in `Theme.java`. |
| Save data to files / database | Add a `repository` package used by `SportsClub`. Model and GUI stay the same. |

---

## 10. Project structure

```
advanced programming project/
├── README.md                     ← this file
├── run-gui.bat                   ← build + start the member app
├── run-console.bat               ← build + run the console demo
├── run-tests.bat                 ← build + run the JUnit tests
├── lib/                          ← junit-platform-console-standalone-1.11.4.jar (JUnit 5)
├── test/sportsclub/              ← unit tests (separate from the real code)
│   ├── payment/PaymentTest.java  ← tests for Payment
│   └── activity/FootballTest.java← tests for Football
├── docs/
│   ├── class-diagram.md          ← UML class diagrams (Mermaid)
│   ├── class-diagram.puml        ← UML class diagram (PlantUML)
│   ├── system-architecture.md    ← architecture, flows, error strategy
│   ├── assets/                   ← impulse-logo.png (transparent) + original
│   └── screenshots/              ← every page
├── Project-1_...pdf              ← project sheet + our design notes
└── src/sportsclub/
    ├── Main.java                 ← console demo
    ├── interfaces/  Displayable, Payable
    ├── model/       Person, Member, Coach, SkillLevel, MembershipType, ActivityStatus, SportType
    ├── activity/    SportsActivity, TeamSport, Swimming, Tennis, Basketball, Volleyball, Football
    ├── payment/     Payment, PaymentStatus, PaymentMethod
    ├── schedule/    Schedule
    ├── service/     SportsClub, DataSeeder
    ├── exceptions/  EntityNotFound, DuplicateEntity, ActivityFull, MemberNotEligible,
    │                InvalidAssignment, Payment  (all extend Exception)
    ├── util/        GenericSort, Validator
    └── gui/         Launcher, ImpulseApp, Theme, WelcomePage, JoinPage,
                     MemberPage, HomePage, ActivitiesPage, MyActivitiesPage, TimetablePage,
                     PaymentsPage, PayPage, CoachesPage, ProfilePage, fonts/, images/
```

## 11. Unit testing with JUnit 5

**What is unit testing?** Testing one class at a time, on its own, as soon as it is written. Only when every
class works do we test several classes together (integration testing). *Successful compilation is only the first
step*: a test runs the code and checks that the **result** is right.

We tested two classes that contain real logic:

* **`Payment`**: the fee calculation (polymorphic `calculateFee()` of the activity + membership discount +
  private-session fee) and the payment states (PENDING → COMPLETED / CANCELLED → REFUNDED), with exceptions for wrong use.
* **`Football`** (one of the activity classes): its own fee (team-kit fee from `TeamSport` + grass-field fee),
  teams, participants and free places, the coach assignment, sorting with `compareTo`, and the validation of its data.

### Where the tests are

Test code is kept **separate from the real code**, as Maven and Gradle do with `src/main/java` and `src/test/java`:

```
src/sportsclub/payment/Payment.java           ← a class under test
test/sportsclub/payment/PaymentTest.java      ← its test class (same package, different folder)

src/sportsclub/activity/Football.java         ← a class under test
test/sportsclub/activity/FootballTest.java    ← its test class
```

Because each test class is in the same package as its class, it can use that class without an import.

### How a test looks

```java
class PaymentTest {

    private Member member;
    private Swimming swimming;
    private Payment payment;

    @BeforeEach                                   // runs before EVERY test: each test gets fresh objects
    void setUp() throws InvalidAssignmentException {
        ... coach, swimming (750 EGP + 50 EGP lifeguard), BASIC member ...
        payment = new Payment(1, member, swimming);
    }

    @Test                                          // this method is a test
    @DisplayName("Gold member gets 20% off")       // the name shown in the results
    void testGoldMemberDiscount() {
        member.setMembershipType(MembershipType.GOLD);
        Payment goldPayment = new Payment(2, member, swimming);
        assertEquals(640.0, goldPayment.calculateFee(), DELTA, "Gold plan should give 20% off");
    }                  // expected  actual                  allowed difference  message if it fails
}
```

### What we used from JUnit

| JUnit feature | What it does | Used in |
|---|---|---|
| `@Test` | marks a test method | every test |
| `@BeforeEach` | runs before each test (fresh test data) | `setUp()` |
| `@DisplayName("...")` | readable name in the results | every test |
| `@RepeatedTest(5)` | runs the same test several times | a new payment is always PENDING (5×); adding the same member twice (3×) |
| `assertEquals(expected, actual, message)` | checks a value; for `double` we give a small allowed difference (`DELTA = 0.001`) | fees, statuses, messages, team numbers |
| `assertTrue` / `assertFalse` / `assertNull` / `assertNotNull` | checks a condition | private sessions, `isPaid()`, payment date, free places, coach |
| `assertThrows(Exception.class, () -> ...)` | checks that the code **throws** that exception, and returns it so we can check its message | paying twice, full activity, wrong coach, bad constructor data |
| `assertAll("...", () -> ..., () -> ...)` | runs **all** checks even if one fails, and reports every failure together | state after paying, default values of a football activity, invalid constructor arguments |

### PaymentTest (16 test methods, 20 runs)

The test data: *Adult Swimming* with a base price of 750 EGP + 50 EGP lifeguard fee = **800 EGP**; a swimming coach
who offers private sessions; a BASIC member.

| Test | Checks |
|---|---|
| Basic member pays the full activity fee | 800 EGP, and the amount is fixed when the payment is created |
| getPrice returns the base price | 750 EGP (no extras, no discount) |
| Gold member gets 20% off | 800 − 20 % = 640 EGP |
| Platinum member gets 30% off | 800 − 30 % = 560 EGP |
| Private sessions add 200 EGP | 800 + 200 = 1000 EGP when the coach offers them |
| No private session fee without a coach | still 800 EGP |
| A new payment is always PENDING (`@RepeatedTest(5)`) | status PENDING, not paid, no payment date |
| Paying completes the payment (`assertAll`) | COMPLETED, paid, method saved, payment date set |
| `processPayment()` without a method | uses CASH |
| Paying twice | throws `PaymentException` with the message *"Payment #1 cannot be processed: it is COMPLETED."* |
| Paying with `null` as method | throws `IllegalArgumentException` |
| Cancelling a pending payment | CANCELLED |
| Cancelling a paid payment | REFUNDED |
| Cancelling twice | throws `PaymentException` with the message *"Payment #1 is already CANCELLED."* |
| A cancelled payment cannot be paid | throws `PaymentException` |
| Invalid constructor data (`assertAll`) | ID 0, `null` member or `null` activity each throw `IllegalArgumentException` |

### FootballTest (16 test methods, 18 runs)

The test data: *Football U-16* with a base price of 500 EGP and 22 places, on **natural grass**, so its fee is
500 + 30 (team kit) + 40 (grass field) = **570 EGP**; a football coach, a swimming coach and a member.

| Test | Checks |
|---|---|
| Grass field: price + team kit fee + grass fee | 500 + 30 + 40 = 570 EGP |
| Artificial turf: no grass fee | 500 + 30 = 530 EGP |
| Changing the field type changes the fee | `setFieldType("Artificial turf")` → 530 EGP |
| getPrice returns the base price | 500 EGP (no extra fees) |
| Default values (`assertAll`) | team size 11, 22 / 11 = 2 teams, sport FOOTBALL, "120 min x 3 sessions/week", 22 free places, no coach |
| Smaller teams give more teams | team size 5 → 22 / 5 = 4 teams |
| Adding a participant takes one place (`assertAll`) | 1 participant, 21 free places, the member is in the list |
| Adding the same member twice only counts once (`@RepeatedTest(3)`) | still 1 participant |
| Adding a member to a full activity | throws `ActivityFullException` with the message *"Mini Football is full (1/1)."* |
| Removing a participant frees the place | 22 free places again |
| A football coach can be assigned | the activity has the coach, and the coach has the activity |
| A swimming coach cannot coach football | throws `InvalidAssignmentException`; the activity still has no coach |
| Removing the coach (`assertAll`) | no coach, and the coach no longer has the activity |
| `compareTo` puts the cheaper activity first | 350 EGP before 500 EGP; an activity compared with itself gives 0 |
| Team size bigger than the capacity | throws `IllegalArgumentException` with the message *"Team size (30) cannot exceed capacity (22)."* |
| Invalid constructor data (`assertAll`) | ID 0, empty name, negative price, capacity 0, empty field type, or a team of 11 with only 5 places each throw `IllegalArgumentException` |

### Result

```
└─ JUnit Jupiter ✔
   ├─ PaymentTest ✔
   │  ├─ Basic member pays the full activity fee ✔
   │  ├─ Gold member gets 20% off ✔
   │  ├─ A new payment is always PENDING and not paid ✔
   │  │  ├─ repetition 1 of 5 ✔
   │  │  ...
   │  └─ Paying the same payment twice throws PaymentException ✔
   └─ FootballTest ✔
      ├─ Grass field: price + team kit fee + grass fee ✔
      ├─ Adding a member to a full activity throws ActivityFullException ✔
      ├─ A swimming coach cannot coach football ✔
      │  ...
      └─ Wrong constructor values throw IllegalArgumentException ✔

[        38 tests successful      ]
[         0 tests failed          ]
```

**Test design.** A good test suite is not necessarily a large one: a handful of well-designed tests is better than
many random ones.

* `PaymentTest` runs the constructor, `calculateFee()`, `getPrice()`, both `processPayment()` methods,
  `cancelPayment()`, `includesPrivateSessions()` and `isPaid()`, and **every branch** of the fee calculation and of
  the payment states (code coverage). Only the text methods `getDetails()` and `toString()` are not tested.
* `FootballTest` runs both branches of `Football.calculateFee()` (grass / not grass), the code it inherits from
  `TeamSport` (team kit fee, `getNumberOfTeams()`, `setTeamSize()`) and from `SportsActivity` (participants, free
  places, coach, `compareTo`, the constructor checks). The text methods `getDetails()`, `equipment()` and
  `toString()` are not tested.

---

## 12. Next steps

- [ ] Split the presentation parts between team members (each person explains the classes and OOP concepts they built)
- [ ] (Optional) Save and load the club data to a file, so new members and bookings survive a restart
- [x] JUnit tests for `Payment` (fee calculation, discounts, payment states, exceptions)
- [x] JUnit tests for `Football` (fees, teams, participants, coach, sorting, invalid data)
- [ ] (Optional) More JUnit tests: schedule conflicts, card validation and the generic sort
