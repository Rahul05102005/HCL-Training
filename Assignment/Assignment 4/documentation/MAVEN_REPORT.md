# Maven Report

## External dependency

The project uses **JUnit Jupiter 5.10.2** (`org.junit.jupiter:junit-jupiter`) with Maven scope `test`. JUnit is a widely used Java testing framework. It was selected so the average and input validation can be checked automatically. The dependency is used in `src/test/java/com/hcl/assignment4/GradeCalculatorTest.java`; it is not required by the application at runtime.

## Compile phase

The corrected project compiled successfully with Java release 21. The captured command output is in `output/compile-after-fix.txt` and ends with `BUILD SUCCESS` and exit code `0`. The initial defective version also compiled; compilation checks syntax and types, not whether the average is mathematically correct. Its output is in `output/compile-before-fix.txt`.

## Test phase

The command `mvn test` passed all three JUnit tests:

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
EXIT CODE: 0
```

See `output/test-output.txt` for the full Maven output. The tests cover the decimal average and rejection of empty or null mark arrays.

## Package phase

The command `mvn package` reran the tests and produced:

```text
MavenProject/target/assignment4-maven-debugging-1.0-SNAPSHOT.jar
BUILD SUCCESS
EXIT CODE: 0
```

The generated JAR exists in `MavenProject/target/`. Full output is in `output/package-output.txt`.

## Build process

Maven's `compile` phase compiles files under `src/main/java`. The `test` phase compiles test sources and runs JUnit via Surefire. The `package` phase runs earlier phases and packages the compiled application as a JAR. The compiler plugin is configured for Java 21; Surefire discovers the JUnit 5 tests.
