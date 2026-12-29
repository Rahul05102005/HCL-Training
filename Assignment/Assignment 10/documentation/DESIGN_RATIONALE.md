# Design Rationale and Tradeoffs

## SRP refactoring
- **Problem:** one class changes when validation, storage, or email behavior changes.
- **Why appropriate:** the example has three independent jobs.
- **Participants:** `OriginalStudentManager`; then `StudentValidator`, `StudentRepository`, `EmailService`, and `StudentService`.
- **Benefits:** focused code and smaller tests.
- **Limitations:** coordination uses several objects; this is useful when responsibilities change independently.

## Strategy
- **Problem:** conditionals can accumulate algorithm details in checkout code.
- **Why appropriate:** payment behavior varies while checkout stays the same.
- **Participants:** `PaymentStrategy`, `CreditCardPayment`, `UPIPayment`, `PaymentService`.
- **Benefits:** interchangeable algorithms and isolated changes.
- **Limitations:** adds a type per strategy and has little value when behavior never varies.

## Constructor dependency injection
- **Problem:** a service that creates its own concrete sender cannot easily use an alternative.
- **Why appropriate:** sending capability varies independently from reminder logic.
- **Participants:** `MessageSender`, email/SMS implementations, `ReminderService`.
- **Benefits:** explicit dependencies and simple substitution/testing.
- **Limitations:** callers assemble dependencies; a large object graph may need a composition tool, which this small project does not need.

## Factory
- **Problem:** callers may repeat object selection and construction rules.
- **Why appropriate:** a channel selects one of a known set of notification types.
- **Participants:** `Notification`, `EmailNotification`, `SMSNotification`, `NotificationFactory`.
- **Benefits:** one place owns the creation choice.
- **Limitations:** adding a type changes the switch; a dynamic registry might be needed at larger scale.

## Adapter
- **Problem:** application code expects `Notification.send`, while a legacy dependency exposes `dispatchText(destination, body)`.
- **Why appropriate:** the mismatch is at a clear boundary and the legacy class need not change.
- **Participants:** `Notification`, `LegacyTextGateway`, `LegacyTextNotificationAdapter`.
- **Benefits:** compatible integration and isolated translation.
- **Limitations:** each distinct mismatch needs an adapter; it should not hide business rules.

## Repository
- **Problem:** business code tied to map/database details is harder to replace.
- **Why appropriate:** student storage operations form a clear boundary.
- **Participants:** `StudentRepository`, `InMemoryStudentRepository`, `StudentDirectory`, and `StudentService`.
- **Benefits:** storage is behind a contract; in-memory implementation is easy to test.
- **Limitations:** an extra interface can be needless for a tiny script; avoid layers with no real boundary.

## Builder
- **Problem:** constructors with many optional values are hard to read and call correctly.
- **Why appropriate:** a profile has required ID/name and several optional properties.
- **Participants:** `StudentProfile` and its nested `Builder`.
- **Benefits:** readable named settings and validation at build time.
- **Limitations:** extra code; a simple constructor is better for a small object with few values.

## When patterns hurt
A pattern without a real design need adds indirection: unnecessary abstractions create extra files, additional classes increase the number of places to read, and delegation can obscure simple behavior. A one-off fixed payment method does not need a strategy hierarchy. Start with the simplest clear design and add a pattern when a real variation, boundary, or construction problem appears.
