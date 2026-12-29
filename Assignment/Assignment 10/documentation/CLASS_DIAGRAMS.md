# Class Diagrams
These Mermaid diagrams match the Java types and relationships in this project.

## Original class with multiple responsibilities
```mermaid
classDiagram
class OriginalStudentManager {
  -List~Student~ students
  +register(Student)
  +count() int
}
class Student
OriginalStudentManager --> Student
```

## Refactored SRP implementation
```mermaid
classDiagram
class StudentService { -StudentValidator validator; -StudentRepository repository; -EmailService emailService; +register(Student) String }
class StudentValidator { +validate(Student) void }
class StudentRepository { <<interface>> +save(Student) void }
class InMemoryStudentRepository { +save(Student) void }
class EmailService { +sendWelcomeEmail(Student) String }
StudentService --> StudentValidator
StudentService --> StudentRepository
StudentService --> EmailService
InMemoryStudentRepository ..|> StudentRepository
```

## Strategy
```mermaid
classDiagram
class PaymentStrategy { <<interface>> +pay(BigDecimal) String }
class CreditCardPayment
class UPIPayment
class PaymentService { -PaymentStrategy strategy; +checkout(BigDecimal) String }
CreditCardPayment ..|> PaymentStrategy
UPIPayment ..|> PaymentStrategy
PaymentService --> PaymentStrategy
```

## Constructor dependency injection
```mermaid
classDiagram
class MessageSender { <<interface>> +send(String) String }
class EmailMessageSender
class SmsMessageSender
class ReminderService { -MessageSender sender; +ReminderService(MessageSender); +remind(String) String }
EmailMessageSender ..|> MessageSender
SmsMessageSender ..|> MessageSender
ReminderService --> MessageSender
```

## Factory
```mermaid
classDiagram
class Notification { <<interface>> +send(String) String }
class EmailNotification
class SMSNotification
class NotificationFactory { +create(String) Notification }
EmailNotification ..|> Notification
SMSNotification ..|> Notification
NotificationFactory ..> Notification
```

## Adapter
```mermaid
classDiagram
class Notification { <<interface>> +send(String) String }
class LegacyTextGateway { +dispatchText(String, String) String }
class LegacyTextNotificationAdapter { -LegacyTextGateway gateway; +send(String) String }
LegacyTextNotificationAdapter ..|> Notification
LegacyTextNotificationAdapter --> LegacyTextGateway
```

## Repository
```mermaid
classDiagram
class StudentRepository { <<interface>> +save(Student) void; +findById(String) Optional; +findAll() List }
class InMemoryStudentRepository
class StudentDirectory { -StudentRepository repository; +register(Student) Student }
InMemoryStudentRepository ..|> StudentRepository
StudentDirectory --> StudentRepository
```

## Builder
```mermaid
classDiagram
class StudentProfile { -String studentId; -String name; -String email; -String department; -int age }
class Builder { +Builder(String, String); +email(String) Builder; +department(String) Builder; +age(int) Builder; +build() StudentProfile }
StudentProfile *-- Builder
```
