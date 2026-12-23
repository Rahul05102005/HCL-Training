# Day 40 – JUnit 5

This day introduces practical JUnit 5 unit testing and applies the same ideas to the SportX core module.

## JUnit 5 ideas

- A test follows Arrange–Act–Assert: prepare data, call the method, then verify the result.
- `assertEquals`, `assertTrue`, and `assertFalse` check values and conditions.
- `assertThrows` verifies that invalid input raises the expected exception.
- `assertAll` groups independent assertions while reporting every failure.
- `@BeforeEach` and `@AfterEach` prepare and release each test fixture. `@BeforeAll` and `@AfterAll` run once for the test class.
- `@DisplayName` makes reports readable.
- `@ParameterizedTest` runs the same behaviour against multiple inputs. `@CsvSource` is concise for input/output rows; `@MethodSource` is useful when the input set needs Java code.

## FeeCalculator

`FeeCalculator` accepts zero participants, rejects negative counts and counts over 100, and calculates a base fee of 500 plus 100 per participant. Early-bird bookings receive a 10% discount. `FeeCalculatorTest` contains eight meaningful `@CsvSource` cases plus invalid-boundary cases from `@MethodSource`.

## Run

```powershell
mvn -f Daily_Tasks/day40/pom.xml test
mvn -f Sports_tournament/core-java/pom.xml test
```

The second command includes the new `ScoringRuleStrategyTest`, which verifies football, cricket and basketball strategies and the scoring-rule factory using the existing SportX implementation.
