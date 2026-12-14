# Day 25 – Spring Core Concepts

This console lab shows how Spring creates objects, injects dependencies, and manages bean scopes and lifecycle callbacks. It uses Java 21, Maven, Spring Boot 3.3.4, and Jakarta lifecycle annotations. Both senders simulate notifications by printing to the console.

## Project structure

| Path | Purpose |
| --- | --- |
| `pom.xml` | Java and Spring Boot versions, core starter, and build plugin |
| `src/main/java/com/hcl/notification/NotificationApplication.java` | Starts and closes the Spring context |
| `config/` | Registers a date formatter through a factory method |
| `sender/`, `service/`, and `repository/` | Senders, notification workflow, and in-memory templates |
| `lifecycle/`, `scope/`, and `demo/` | Lifecycle callbacks and reference comparisons |
| `docs/` | Notes, SportX design review, results, and checklist |

## Run the lab

Open this folder as a Maven project with JDK 21. Run `NotificationApplication.main` from your IDE, or run `mvn spring-boot:run` from the Day 25 folder. The lab runs as a console application and needs no database or notification credentials.

## What to expect

1. Spring creates the lifecycle bean and supplies its service before `@PostConstruct`.
2. The application retrieves the configured date formatter and prints `14 Dec 2026`.
3. The welcome message uses the primary email sender. The reminder uses the explicitly qualified SMS sender.
4. The singleton lookups report the same reference and the prototype lookups report different references. Identity hash numbers can vary between runs.
5. Closing the context calls `@PreDestroy`.

The lab shows how constructor parameters describe what a service needs, while the container chooses and supplies the matching beans. See the [core notes](docs/SpringCoreNotes.md), [injection examples](docs/DependencyInjection.md), [lifecycle notes](docs/BeanLifecycle.md), [scope notes](docs/BeanScopes.md), and [SportX design review](docs/ProjectBeanDesign.md). The [test results](docs/TestResults.md) record the observed run.
