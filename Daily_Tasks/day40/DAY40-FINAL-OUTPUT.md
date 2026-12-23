# Day 40 – JUnit 5 Final Output

## Concepts covered

JUnit 5 test classes demonstrate Arrange–Act–Assert, `assertEquals`, `assertTrue`, `assertFalse`, `assertThrows`, `assertAll`, `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`, `@DisplayName`, `@ParameterizedTest`, `@CsvSource`, and `@MethodSource`.

## FeeCalculator

`FeeCalculator` calculates a registration fee of 500 plus 100 per participant, supports zero participants, applies a 10% early-bird discount, and rejects negative counts or counts above 100. `FeeCalculatorTest` contains 8 CSV parameterized cases and 4 MethodSource invalid-input cases.

## Sports Tournament classes tested

`ScoringRuleStrategyTest` tests the existing `FootballScoringRule`, `CricketScoringRule`, `BasketballScoringRule`, and `ScoringRuleFactory`. It covers normal wins, draws, losses, sport-specific boundaries, and null/unknown factory fallback behaviour. No production business logic was invented or replaced.

## Assertions and lifecycle

The tests use all requested assertion forms and all four lifecycle levels. Test names and display names describe the business behaviour being verified.

## Test execution evidence

Run these commands from the repository root:

```powershell
mvn -f Daily_Tasks/day40/pom.xml test
mvn -f Sports_tournament/core-java/pom.xml test
```

Actual execution on 23 December 2026:

- `Daily_Tasks/day40`: **18 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS**.
- `Sports_tournament/core-java`: **16 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS**.
  - Existing `CoreJavaTest`: 9 tests passed.
  - New `ScoringRuleStrategyTest`: 7 tests passed.

## Bugs discovered and fixed

No production bug was found or changed for Day 40. The tests document the existing strategy behaviour, including the factory's documented football fallback.

## Files created or updated

- `Daily_Tasks/day40/pom.xml`
- `Daily_Tasks/day40/README.md`
- `Daily_Tasks/day40/FeeCalculator.java`
- `Daily_Tasks/day40/FeeCalculatorTest.java`
- `Daily_Tasks/day40/DAY40-FINAL-OUTPUT.md`
- `Sports_tournament/core-java/src/test/java/com/sportx/core/ScoringRuleStrategyTest.java`

## Remaining issues

The core module still prints existing compiler warnings about missing `serialVersionUID` fields on its custom exception classes; these do not fail the build and were outside the Day 40 scope. No commit or push was performed. Proposed commit message: `day-40: junit-5`.
