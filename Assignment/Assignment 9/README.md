# Assignment 9: Logging and Monitoring

## Project overview

This Spring Boot Student Management API demonstrates useful application logs, request correlation IDs, safe logging, and selected Actuator monitoring endpoints. Student records live in a thread-safe in-memory repository so this training project needs no database setup.

## Technologies

- Java 21 and Maven
- Spring Boot 3.3.4 and Spring Web
- SLF4J API with Logback
- Spring Boot Actuator
- Bean Validation, JUnit 5, and MockMvc

## Project structure

```text
src/main/java/com/hcl/assignment9/
  config/       Correlation ID servlet filter
  controller/   Student REST endpoints
  dto/          Validated request and response types
  exception/    Safe API error responses and logging
  model/        Student record
  repository/   Repository interface and in-memory implementation
  service/      Student operations and business logs
src/main/resources/
  application.properties
  logback-spring.xml
src/test/java/  Full application, API, logging, and monitoring tests
documentation/  Logging, security, correlation, monitoring, and test guides
reports/        Actual test summary and sanitized application log sample
```

## SLF4J and log levels

SLF4J is the logging API used by Java classes. Logback is the implementation that writes those messages to the console and a rolling file. The project uses TRACE for detailed request completion and lookup diagnostics, DEBUG for request flow, INFO for student changes and startup, WARN for validation and not-found events, and ERROR for unexpected server failures. See [LOGGING_GUIDE.md](documentation/LOGGING_GUIDE.md).

## Correlation IDs

`CorrelationIdFilter` accepts a safe `X-Correlation-ID` value or creates a UUID. It puts the ID in SLF4J MDC for the request, returns it in the response header, and removes it in a `finally` block. Logback includes the MDC value on each log line. See [CORRELATION_ID.md](documentation/CORRELATION_ID.md).

## Secure logging

Logs include operation names, student IDs, counts, and correlation IDs. They omit request bodies, student names, passwords, tokens, authorization headers, and exception details. The unexpected-error response is generic. See [SECURE_LOGGING.md](documentation/SECURE_LOGGING.md).

## Run the application

From this directory:

```powershell
mvn spring-boot:run
```

To see TRACE and DEBUG application messages during a demonstration:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--logging.level.com.hcl.assignment9=TRACE"
```

Example student requests from another PowerShell terminal:

```powershell
curl.exe -i http://localhost:8080/api/students
curl.exe -i -X POST http://localhost:8080/api/students -H "Content-Type: application/json" -H "X-Correlation-ID: demo-001" -d '{"name":"Asha","course":"Java"}'
curl.exe -i http://localhost:8080/actuator/health
```

The POST response includes the new student ID and the same `X-Correlation-ID` value. Data is kept in memory and resets when the application restarts.

## Actuator endpoints

- `GET /actuator/health` returns basic application availability. Detailed health information is hidden.
- `GET /actuator/info` returns the application info endpoint (no environment details are configured for exposure).
- `GET /actuator/metrics` lists available measurements; `GET /actuator/metrics/http.server.requests` shows HTTP request measurements.

Only `health`, `info`, and `metrics` are exposed over HTTP. Environment, configuration properties, and unrestricted management endpoints are not exposed.

## Tests and results

Run the application tests with:

```powershell
mvn clean verify
```

Surefire writes test XML and text results under `target/surefire-reports/`. The latest actual run is summarized in [TESTING_REPORT.md](documentation/TESTING_REPORT.md) and `reports/test-summary.txt`. The generated Surefire files and a sanitized sample from the successful run are copied under `reports/`. Application log files are written to `logs/assignment9.log` by default; console logging remains enabled if the file appender cannot open its path.

## Production monitoring

See [MONITORING_CHECKLIST.md](documentation/MONITORING_CHECKLIST.md) for practical availability, latency, error, and resource checks.
