# Day 26 – Spring Boot Fundamentals

The goal is to start a small web service, change its response through configuration, and see what Spring Boot sets up for us. The lab uses Java 21, Maven, and Spring Boot 3.3.4, matching the versions in the SportX backend.

## What Spring Boot does

Spring Boot starts a Spring application with sensible defaults. Its starters collect dependencies that work together so you can add a feature with one Maven dependency.

| Dependency | What it adds to this lab |
| --- | --- |
| Spring Web starter | Spring MVC, an embedded Tomcat server, and JSON responses |
| Actuator starter | Health and application information endpoints |
| DevTools | Restart support when compiled classes change during development |

Auto-configuration checks the classpath, application settings, and registered beans before configuring features. For example, Spring Boot sets up web infrastructure when it finds Spring MVC in a servlet application. A conditional bean can be created only when a certain class is present or when the application has not already provided a matching bean. To see which conditions matched in this lab, start it with `--debug` and look for **CONDITIONS EVALUATION REPORT**. The report shows positive and negative matches. Use this for local investigation.

## Project structure

```text
day26/
├── README.md
└── spring-boot-app/
    ├── pom.xml
    └── src/main/
        ├── java/com/hcl/domainservice/
        │   ├── DomainServiceApplication.java
        │   ├── config/AppProperties.java
        │   ├── controller/HomeController.java
        │   └── service/DomainService.java
        └── resources/
            ├── application.yml
            ├── application-dev.yml
            └── application-prod.yml
```

| Class | What it does |
| --- | --- |
| `DomainServiceApplication` | `@SpringBootApplication` starts Boot and enables auto-configuration and component scanning. `@ConfigurationPropertiesScan` finds the settings record. |
| `AppProperties` | `@ConfigurationProperties(prefix = "app")` binds the name, version, and welcome message. Spring maps `welcome-message` to `welcomeMessage`. The record holds immutable values. |
| `HomeController` | `@RestController` writes return values to the HTTP response body. `@RequestMapping` and `@GetMapping` map GET /api/info. |
| `DomainService` | `@Service` registers the class as a bean. It builds a response using the settings it receives through its constructor. The controller also receives its dependency through its constructor. |

## Configuration and profiles

`application.yml` holds the shared settings. The default profile is `dev` when no active profile is supplied. The matching `application-dev.yml` or `application-prod.yml` overrides shared values, so you can change the welcome message without editing Java. Development enables package-level debug logging. Production uses INFO logging and disables DevTools restart and development defaults. The packaged JAR excludes DevTools by default.

DevTools restarts the local application when compiled files on the classpath change. Saving a Java file triggers a restart only if the IDE or build tool also updates the compiled class.

## Run and test

Use JDK 21 and Maven. From `Daily_Tasks/day26/spring-boot-app`, start the default development profile.

```powershell
mvn spring-boot:run
```

Open [the application endpoint](http://localhost:8080/api/info), [Actuator health](http://localhost:8080/actuator/health), and [Actuator info](http://localhost:8080/actuator/info). Stop the server with Ctrl+C before starting the other profile on the same port.

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=prod"
```

To see the auto-configuration report in the default profile, restart with debug enabled.

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug"
```

You can also package and run it as a JAR.

```powershell
mvn package
java -jar target/domain-service-1.0.0.jar --spring.profiles.active=prod
```

## Expected responses

**GET /api/info** in development

```json
{
  "name": "domain-service",
  "version": "1.0.0",
  "welcomeMessage": "Development Environment"
}
```

In production, the welcome message changes to `Production Environment`. The name and version remain the same.

Spring Boot Actuator provides operational endpoints. This lab exposes health and info on the web. Health details are hidden, and the info response contains only the configured app name and version.

**GET /actuator/health**

```json
{"status":"UP"}
```

**GET /actuator/info**

```json
{"app":{"name":"domain-service","version":"1.0.0"}}
```

## Common errors

| Symptom | What to check |
| --- | --- |
| Port 8080 is already in use | Stop the earlier instance or add `--server.port=8081` to the run arguments. Use that port in the URLs. |
| Java release 21 is unsupported | Run `mvn -version` and check that Maven is using JDK 21. |
| The response says Development Environment during a production test | Check the startup line for an active `prod` profile and verify the quoted Maven argument. |
| Unresolved Maven dependencies | The first build needs Maven Central access or a local cache with the dependencies. |
| Actuator returns 404 | Check the URL prefix and the exposure list. Health and info are the two enabled endpoints. |

The lab shows how to follow an HTTP request from controller to service, bind settings once, switch environments, and inspect the infrastructure that Boot configured.

## Verification

Maven 3.9.6 compiled and packaged the app using Java 21. I started the packaged JAR twice with separate local ports and checked the responses over HTTP.

| Check | Observed result |
| --- | --- |
| Default profile | Startup selected `dev`, and /api/info returned HTTP 200 with Development Environment. |
| Explicit production profile | Startup selected `prod`, and /api/info returned HTTP 200 with Production Environment. |
| Shared settings | Both responses contained `domain-service` and `1.0.0`. |
| Actuator health and info | Both profiles returned HTTP 200 for both endpoints. Health was UP, and info contained the app name and version. |
| Actuator exposure | /actuator/env returned HTTP 404 in both profiles. |
| Auto-configuration | The debug startup log included positive and negative condition matches. |

DevTools is declared as an optional runtime dependency. IDE-triggered restarts were outside the packaged-JAR checks.

References for the Spring Boot features used here. [Auto-configuration](https://docs.spring.io/spring-boot/3.3/reference/using/auto-configuration.html), [Actuator endpoints](https://docs.spring.io/spring-boot/3.3/reference/actuator/endpoints.html), [DevTools](https://docs.spring.io/spring-boot/3.3/reference/using/devtools.html).
