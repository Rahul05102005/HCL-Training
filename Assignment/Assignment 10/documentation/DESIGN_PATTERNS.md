# Design Patterns Demonstrated

## Strategy
`PaymentStrategy` is the algorithm contract. `CreditCardPayment` and `UPIPayment` are interchangeable strategies. `PaymentService` delegates to whichever it receives. The demo uses no card or account details.

## Constructor dependency injection
`ReminderService` receives a `MessageSender` in its constructor. The caller supplies an email or SMS sender. Dependency injection means giving an object its collaborators from outside. Constructor injection makes required dependencies visible, keeps the object initialized, and makes alternatives easy to test. Depending on an interface supports DIP.

## Factory
`NotificationFactory.create(channel)` chooses `EmailNotification` or `SMSNotification`. Callers request the common abstraction without repeating construction choices. Unsupported values fail clearly.

## Adapter
The dummy `LegacyTextGateway` exposes `dispatchText(destination, body)`. `LegacyTextNotificationAdapter` implements the app's `Notification` interface and translates `send(message)` to that legacy call. The legacy service remains unchanged.

## Repository
`StudentRepository` describes save/find operations. `InMemoryStudentRepository` stores records in a map, and `StudentDirectory` depends only on the interface. The abstraction hides storage details from business-facing code.

## Builder
`StudentProfile.Builder` requires student ID and name, then allows email, department, and age to be set with readable chained calls. Defaults apply to omitted fields. A builder helps when several optional values exist; for a tiny object with only a couple of fields, a constructor is simpler.

## SRP refactoring
The original manager validates, stores, and sends email. The refactoring separates those jobs into a validator, repository, email service, and coordinator as shown in `CLASS_DIAGRAMS.md`.
