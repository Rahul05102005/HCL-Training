# Assignment 10: SOLID Principles and Design Patterns

## Objective
This Core Java project shows how SOLID principles and useful patterns make code easier to change and test. It uses in-memory data and dummy messages or payments; it does not connect to a database, send real messages, or process real payments.

## Technologies
- Java 21 and Maven
- JUnit 5 (Mockito is unnecessary for these small, deterministic examples)

## Structure
```text
src/main/java/com/hcl/solidpatterns/
  srp/                    validation, repository contract and student service
  strategy/               interchangeable payment algorithms
  dependencyinjection/    interface and constructor-injected implementations
  factory/                notification interface, implementations and factory
  adapter/                legacy text gateway and adapter
  repository/             business-facing StudentDirectory
  builder/                StudentProfile builder
  Main.java               runnable demonstration
src/test/java/            JUnit 5 behavior tests
documentation/            SOLID guide, rationale, diagrams and test report
ASSIGNMENT_10_FINAL_SUMMARY.md
```

## SOLID overview
- **SRP:** `StudentValidator`, `StudentRepository`, and `EmailService` have separate responsibilities; `StudentService` coordinates them. `OriginalStudentManager` shows the combined design.
- **OCP:** `PaymentService` uses the `PaymentStrategy` interface. Another payment algorithm can be added without changing its logic.
- **LSP:** `CreditCardPayment` and `UPIPayment` both honor the `PaymentStrategy` contract and can replace one another.
- **ISP:** small interfaces such as `PaymentStrategy` and `MessageSender` expose only the operation a client needs.
- **DIP:** `StudentDirectory` depends on `StudentRepository`; `ReminderService` depends on `MessageSender` and receives it in its constructor.

Definitions, beginner examples, and problems prevented are in [SOLID_PRINCIPLES.md](documentation/SOLID_PRINCIPLES.md).

## Patterns
- **Strategy:** choose an algorithm by passing a strategy to `PaymentService`.
- **Constructor injection:** pass an email or SMS `MessageSender` into `ReminderService`.
- **Factory:** `NotificationFactory` chooses email or SMS notification by channel.
- **Adapter:** translate the app's `Notification.send` call to a legacy `dispatchText(destination, body)` call.
- **Repository:** `StudentRepository` hides storage behind a contract; an in-memory implementation is supplied.
- **Builder:** create a profile with required ID/name and readable optional fields.

See [DESIGN_RATIONALE.md](documentation/DESIGN_RATIONALE.md) for use cases and tradeoffs and [CLASS_DIAGRAMS.md](documentation/CLASS_DIAGRAMS.md) for implementation diagrams.

## Run
From `Assignment/Assignment 10`:
```powershell
mvn clean verify
java -cp target/classes com.hcl.solidpatterns.Main
```

Expected demo output (Maven also prints its own status):
```text
SRP: Welcome email sent to asha@example.com
Repository: 1 student stored
Strategy: Demo credit card payment of INR 250.00
Strategy: Demo UPI payment of INR 125.00
Constructor injection: Email: Class at 10
Constructor injection: SMS: Class at 10
Factory: Email notification: Welcome
Adapter: Legacy text to 000-0000: Demo only
Builder: StudentProfile[id=S102, name=Ravi, email=ravi@example.com, department=Computer Science, age=21]
DIP: Student[id=S103, name=Mina, email=mina@example.com]
```

`mvn clean verify` compiles and runs all JUnit tests. The recorded result is in [TESTING_REPORT.md](documentation/TESTING_REPORT.md).
