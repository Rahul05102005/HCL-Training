# Testing Report

## Actual verification

- **Date:** 2026-12-29
- **Command:** `mvn -Dmaven.repo.local="C:\Users\prahu\OneDrive\Desktop\HCL-Training\Assignment\Assignment 10\.maven-repository" clean verify`
- **Result:** BUILD SUCCESS
- **Tests:** 9 run, 0 failures, 0 errors, 0 skipped
- **Main demo:** `java -cp target/classes com.hcl.solidpatterns.Main` completed and printed the SRP, repository, both strategy choices, both injected senders, factory, adapter, builder, and DIP examples.

The JUnit 5 suite covers validation, repository save/find/list, student service behavior, both payment strategies, factory selection, adapter translation, builder values and defaults, constructor injection, and repository abstraction use. Surefire's result is in `target/surefire-reports/com.hcl.solidpatterns.Assignment10Test.txt` after running the command.
