# Assignment 6: Spring Student Management REST API

## Project overview

This project is a small REST API for managing student records. It uses a layered structure so each part has a clear job. The API stores its records in an H2 in-memory database, which makes the project easy to run without installing a separate database server.

## Technologies

- Java 21
- Spring Boot 3.3.4
- Spring Web, Spring Data JPA, and Bean Validation
- H2 Database
- Maven
- OpenAPI 3.0 and Swagger UI through springdoc-openapi 2.6.0
- JUnit 5 and MockMvc

Springdoc 2.6.x is the compatible line for Spring Boot 3.3.x. See the [springdoc compatibility guide](https://springdoc.org/v2/).

## Project structure

```text
Assignment 6/
|-- pom.xml
|-- src/
|   |-- main/java/com/hcl/studentapi/
|   |   |-- controller/       HTTP routes and status codes
|   |   |-- dto/              Request and response records
|   |   |-- entity/           JPA Student entity
|   |   |-- exception/        Custom errors and central handler
|   |   |-- repository/       Spring Data JPA interface
|   |   |-- service/          Student business logic
|   |   `-- StudentApiApplication.java
|   |-- main/resources/
|   |   |-- application.properties
|   |   `-- data.sql
|   `-- test/java/com/hcl/studentapi/
|       `-- StudentApiIntegrationTest.java
|-- documentation/
|-- output/
`-- screenshots/
```

## How the layers work

- **Entity:** `Student` maps Java fields to the `students` database table.
- **Repository:** `StudentRepository` extends `JpaRepository`, which provides common database operations without handwritten SQL.
- **Service:** `StudentService` contains create, read, update, patch, and delete logic.
- **Controller:** `StudentController` maps HTTP requests to service calls and returns API responses.
- **DTOs:** `StudentRequest`, `StudentPatchRequest`, and `StudentResponse` define the JSON accepted and returned by the API. The JPA entity is not returned directly.
- **Exception handling:** `GlobalExceptionHandler` converts validation, duplicate email, missing student, and unexpected errors into a consistent JSON shape.

## Dependency injection and auto-configuration

Spring creates the repository, service, and controller objects and supplies their dependencies through constructors. This is constructor-based dependency injection. `@SpringBootApplication` enables component scanning and Spring Boot auto-configuration. Because the required dependencies and H2 settings are present, Boot configures the web server, JPA, the database connection, validation, and JSON support.

## REST endpoints

| Method | Path | Result |
| --- | --- | --- |
| GET | `/api/students` | `200 OK`, list of students |
| GET | `/api/students/{id}` | `200 OK`, student or `404 Not Found` |
| POST | `/api/students` | `201 Created`, new student and `Location` header |
| PUT | `/api/students/{id}` | `200 OK`, all editable details replaced |
| PATCH | `/api/students/{id}` | `200 OK`, only non-null supplied fields changed |
| DELETE | `/api/students/{id}` | `204 No Content` or `404 Not Found` |

Request validation failures return `400 Bad Request`. Duplicate email returns `409 Conflict`. Error responses use `ApiError` with a timestamp, HTTP status, message, path, and field-level validation messages when relevant.

## H2 data and sample students

`application.properties` configures `jdbc:h2:mem:studentdb`. Hibernate creates the table from the entity when the application starts. `data.sql` inserts three example students so GET requests have data immediately. The database is in memory, so its data resets when the application stops.

## Run the application

Open a terminal in this folder and run:

```sh
mvn "-Dmaven.repo.local=.maven-repository" spring-boot:run
```

The service listens at `http://localhost:8080`. Swagger UI is at `http://localhost:8080/swagger-ui.html`. The OpenAPI JSON is at `http://localhost:8080/v3/api-docs`. The H2 console is at `http://localhost:8080/h2-console`, using JDBC URL `jdbc:h2:mem:studentdb`, username `sa`, and an empty password.

## Run the tests

```sh
mvn "-Dmaven.repo.local=.maven-repository" test
```

The integration tests use MockMvc and H2. In this workspace, Maven used the ignored `.maven-repository/` folder inside the project. You can omit that option on a computer where Maven's default local repository is writable. The captured Maven result is saved in `output/test-output.txt`, and the test cases are summarized in `documentation/TESTING_REPORT.md`.

See [API documentation](documentation/API_DOCUMENTATION.md) and [architecture notes](documentation/ARCHITECTURE.md) for more details.
