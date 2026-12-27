# Assignment 8: Backend Testing and Code Quality

## Project overview

This is a small Student Grade Management System built to demonstrate backend testing techniques. It calculates grades, validates student marks, exposes REST endpoints, and saves students through Spring Data JPA.

## Technologies

- Java 21 and Maven
- Spring Boot 3.3.4, Spring Web, Spring Data JPA, and Bean Validation
- H2 in-memory database
- JUnit 5, Mockito, Spring Boot Test, and MockMvc
- JaCoCo 0.8.12 and Checkstyle 3.4.0

## Grade rules

| Marks | Grade | Result |
| --- | --- | --- |
| 90–100 | A | Pass |
| 75–89 | B | Pass |
| 50–74 | C | Pass |
| 0–49 | F | Fail |

Marks outside 0–100 are rejected.

## Project structure

```text
src/main/java/com/hcl/assignment8/
  controller/       REST endpoints
  domain/           Grade result value
  dto/              Validated request and response objects
  entity/           JPA Student entity
  exception/        API error handling
  repository/       Spring Data repository
  service/          Grade and student business logic
src/test/java/      JUnit, Mockito, and MockMvc tests
config/checkstyle/  Checkstyle rules
documentation/     Testing and quality explanations
reports/            Captured verification summaries
```

## Testing approaches in this project

- **JUnit 5** runs focused checks with readable test names and assertions.
- **Parameterized tests** run one boundary rule against several marks supplied by `@CsvSource`, reducing repeated test code while keeping each input visible.
- **Mockito** replaces `StudentRepository` in service unit tests so the tests can check service decisions and repository interactions without a database.
- **MockMvc** sends HTTP requests to the Spring MVC controller in-process and checks response status and JSON fields.
- **JaCoCo** records executed code and writes an HTML report under `target/site/jacoco/` during `verify`.
- **Checkstyle** checks main and test Java source against the rules in `config/checkstyle/checkstyle.xml`.

## Run the application

From this directory:

```powershell
mvn spring-boot:run
```

Example requests (use another terminal while the app is running):

```powershell
curl http://localhost:8080/api/grades/75
curl -X POST http://localhost:8080/api/students -H "Content-Type: application/json" -d '{"name":"Asha","marks":92}'
```

## Run tests and quality checks

```powershell
mvn clean verify
```

Surefire test XML and text reports are written under `target/surefire-reports/`. Checkstyle runs in the `verify` phase. The JaCoCo HTML report is `target/site/jacoco/index.html`; its XML counterpart is `target/site/jacoco/jacoco.xml`. Copies of the generated JaCoCo HTML, Surefire outputs, and Checkstyle XML from the successful verification are in `reports/`. Summary results are also listed in `reports/` and `documentation/`.

## Documentation

- [Testing explanation](documentation/TESTING_EXPLANATION.md)
- [Code coverage](documentation/CODE_COVERAGE.md)
- [Quality report](documentation/QUALITY_REPORT.md)
- [Test cases](documentation/TEST_CASES.md)
