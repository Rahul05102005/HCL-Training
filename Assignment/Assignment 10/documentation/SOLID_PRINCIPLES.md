# SOLID Principles

SOLID guidelines help keep object-oriented software understandable as requirements change. Each addresses a different source of coupling or fragility.

## 1. Single Responsibility Principle (SRP)
**Definition:** A class should have one main responsibility and one kind of reason to change.

**Real-world explanation:** a student registration class should not also own validation rules, storage details, and email delivery. `OriginalStudentManager` combines these. The refactoring uses `StudentValidator`, `StudentRepository`, and `EmailService`, coordinated by `StudentService`.

**Small Java example:** `StudentValidator.validate(student)` checks input. A changed email rule belongs in that class; a changed storage technology belongs in a repository implementation.

**Prevents:** unrelated edits from breaking each other and oversized classes that are hard to test.

**Maintainability:** changes are localized and collaborators can be tested separately.

## 2. Open/Closed Principle (OCP)
**Definition:** Software entities should be open to extension and closed to repeated modification.

**Real-world explanation:** add a payment option by implementing `PaymentStrategy`, rather than rewriting checkout logic for every new choice.

**Small Java example:** `PaymentStrategy.pay` is implemented by `CreditCardPayment` and `UPIPayment`; `PaymentService` delegates to the supplied implementation.

**Prevents:** growing conditional blocks and risky edits to stable service code.

**Maintainability:** new behavior can be added behind the existing contract. This simple notification factory still requires updating its switch for each new channel so the choice stays visible to beginners.

## 3. Liskov Substitution Principle (LSP)
**Definition:** An implementation should be usable wherever its abstraction is expected without breaking the abstraction's promised behavior.

**Real-world explanation:** callers using `PaymentStrategy` may use either demo payment method and receive a result without knowing its concrete class.

**Small Java example:** both payment classes implement `pay(BigDecimal)` and return a result for the supplied amount.

**Prevents:** implementations that claim to satisfy an interface but surprise callers by changing or narrowing its contract.

**Maintainability:** callers rely on one stable abstraction instead of special-casing implementations.

## 4. Interface Segregation Principle (ISP)
**Definition:** Clients should not depend on operations they do not use.

**Real-world explanation:** a reminder service only needs the ability to send a message, not a large interface for reporting, scheduling, and account management.

**Small Java example:** `MessageSender` declares only `send(String)`; `ReminderService` uses only that operation.

**Prevents:** dummy methods and coupling to irrelevant operations.

**Maintainability:** small contracts are easier to understand, implement, and change.

## 5. Dependency Inversion Principle (DIP)
**Definition:** High-level policy should depend on abstractions; details should implement those abstractions.

**Real-world explanation:** student directory logic should use a `StudentRepository`, not know whether records live in a map or database.

**Small Java example:** `StudentDirectory(StudentRepository repository)` accepts the in-memory implementation today. Another implementation can be supplied without changing directory logic.

**Prevents:** business rules becoming tied to replaceable technology and difficult-to-swap dependencies.

**Maintainability:** implementations can be changed for tests or later storage while the business-facing code stays stable.

## Together
SRP splits responsibilities; DIP lets coordinators use contracts; OCP permits new implementations; LSP makes substitutions reliable; ISP keeps each contract focused. These are guidelines, not a requirement to create an interface for every class.
