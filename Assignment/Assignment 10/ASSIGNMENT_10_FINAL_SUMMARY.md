# Assignment 10 Final Summary

## Deliverable
This Maven project demonstrates all five SOLID principles and the requested design patterns with beginner-friendly Core Java examples. It includes executable demonstrations, Mermaid class diagrams, design rationale, and JUnit 5 tests.

## Design decisions
- Student validation, persistence, and welcome-email behavior are separate SRP responsibilities.
- Interface-based Strategy and constructor injection demonstrate replaceable behavior and DIP.
- Factory, Adapter, Repository, and Builder are shown at clear creation or integration boundaries.
- An in-memory repository and dummy notification/payment output keep the project self-contained and avoid sensitive information.
- JUnit 5 is used without Mockito because collaborators are small and deterministic.

## Verification evidence
`mvn clean verify` completed successfully: 9 tests ran, with 0 failures, 0 errors, and 0 skipped. Running `java -cp target/classes com.hcl.solidpatterns.Main` printed each requested demonstration. See `documentation/TESTING_REPORT.md` for the exact command and test inventory.
