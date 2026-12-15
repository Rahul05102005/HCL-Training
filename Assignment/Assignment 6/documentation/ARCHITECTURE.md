# Application Architecture

The application is split into small layers, so HTTP handling, business rules, and database access do not all live in the controller.

## Request flow

```text
HTTP client
    -> StudentController
    -> StudentService
    -> StudentRepository
    -> H2 database
```

The response flows back through the service and controller as a DTO.

## Main parts

- `Student` is a JPA entity. JPA maps it to the `students` table.
- `StudentRepository` inherits find, save, and delete operations from `JpaRepository`.
- `StudentService` checks IDs and email uniqueness, applies updates, and maps entities to response DTOs.
- `StudentController` defines the REST URLs, validates request bodies, and chooses HTTP statuses.
- `StudentRequest` represents full create and replace requests. `StudentPatchRequest` has optional fields. The service changes only the non-null values. `StudentResponse` is the public response format.
- `GlobalExceptionHandler` uses `@RestControllerAdvice` to return the same JSON error structure for common failures.

## Dependency injection

Spring discovers the controller, service, and repository. Constructor parameters tell Spring what each class needs. Spring creates and connects these objects at startup. Constructor injection makes dependencies visible and avoids partially initialized objects.

## Auto-configuration

Spring Boot sees the web, data JPA, validation, H2, and springdoc libraries. It configures a web server, JSON conversion, a JPA entity manager, the H2 connection, and validation support. `application.properties` supplies the H2 URL and schema/data initialization settings.

## Data lifetime

The in-memory H2 database is created when the app starts. Hibernate creates the table from the `Student` entity, and `data.sql` adds three sample rows. With `create-drop`, the schema and data are reset when the app stops.
