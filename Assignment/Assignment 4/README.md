# Assignment 4: Maven, IDE, and Debugging

## 1. Assignment Number

**Assignment 4**

## 2. Student Details

- **Name:** ____________________________________
- **Training batch / ID:** ______________________
- **Date:** _____________________________________

These fields are intentionally blank so they can be completed before submission.

## 3. Problem Statement

Create a beginner-friendly Java 21 Maven project, add an external dependency, demonstrate Maven compile/test/package phases, debug an intentional average-calculation defect, and analyse a Java stack trace.

## 4. Approach

The project calculates the average of three student marks. A deliberate integer-division defect was run and inspected with JDB, Java's command-line debugger. The calculation was corrected, then compiled, tested, and packaged with Maven. JUnit 5 tests check the correct average and invalid inputs. A separate small program throws a `NullPointerException` so its stack trace can be analysed.

## 5. Implementation

- Maven project: `MavenProject/`
- External dependency: JUnit Jupiter 5.10.2, used by unit tests only.
- Main code: `GradeCalculator`, `GradeCalculatorApp`, and `StackTraceDemo`.
- Details: [MavenProject README](MavenProject/README.md), [debugging report](documentation/DEBUGGING_REPORT.md), [stack-trace analysis](documentation/STACKTRACE_ANALYSIS.md), and [Maven report](documentation/MAVEN_REPORT.md).

## 6. Output and Test Evidence

Actual terminal output is saved in `output/`:

- `compile-before-fix.txt` and `debug-before-fix.txt`
- `debugger-session.txt`
- `compile-after-fix.txt` and `debug-after-fix.txt`
- `test-output.txt` and `package-output.txt`
- `run-after-fix.txt` and `stacktrace-output.txt`

No screenshots were captured; the output files contain the observed results instead.

## 7. Learning Reflection

Java evaluates `int / int` using integer division even when the result is assigned to a `double`. Casting the total before division preserves the fraction. Maven provides repeatable build phases, and JUnit checks expected behavior automatically. A stack trace points from the exception site toward the calls that led there, so reading the first application frame is a useful starting point.

## Project Structure

```text
Assignment 4/
|-- MavenProject/
|   |-- pom.xml
|   |-- README.md
|   `-- src/
|       |-- main/java/com/hcl/assignment4/
|       `-- test/java/com/hcl/assignment4/
|-- documentation/
|   |-- DEBUGGING_REPORT.md
|   |-- STACKTRACE_ANALYSIS.md
|   `-- MAVEN_REPORT.md
|-- output/
|-- screenshots/
`-- README.md
```

## Run the Maven Phases

Open a terminal in `MavenProject`. These commands use a project-local Maven cache, which worked in this workspace:

```sh
mvn "-Dmaven.repo.local=.maven-repository" clean compile
mvn "-Dmaven.repo.local=.maven-repository" test
mvn "-Dmaven.repo.local=.maven-repository" package
mvn "-Dmaven.repo.local=.maven-repository" -Dexec.mainClass=com.hcl.assignment4.GradeCalculatorApp exec:java
```

The project-local cache is ignored by Git. On a machine with a working standard Maven local repository, the `-Dmaven.repo.local` option can be omitted.
