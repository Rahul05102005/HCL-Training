# Testing explanation

## Unit testing and integration-style web testing

A unit test checks one class or small unit in isolation. `GradeCalculatorTest` tests grade and pass/fail rules without starting Spring. `StudentServiceTest` uses Mockito to replace its repository and grade calculator dependencies, so it can check service behavior and interactions.

`GradeControllerTest` is an MVC slice test. Spring creates the controller and MVC infrastructure, while `StudentService` is mocked. MockMvc sends requests through Spring MVC's routing, JSON conversion, validation, and exception handling without opening a network port. This tests the HTTP boundary; it does not test the real database wiring.

## JUnit 5 annotations

- `@Test` marks a test method.
- `@BeforeEach` creates a fresh calculator before each unit test.
- `@DisplayName` gives the test report a readable description.
- `@ParameterizedTest` repeats a test body with several supplied inputs.
- `@CsvSource` lists each marks, expected grade, and pass result in one place.
- `@ExtendWith(MockitoExtension.class)` starts Mockito support for the service unit tests.

## Parameterized testing

The grade-boundary test uses the required marks 0, 49, 50, 74, 75, and 100. A single assertion pattern is run for each row. This keeps boundary values together and avoids six nearly identical methods. Separate tests cover -1 and 101.

## Mockito and mocking

`@Mock` creates fake dependencies, and `@InjectMocks` constructs the service with those fakes. `when(...).thenReturn(...)` gives a dependency a controlled answer. `verify(...)` checks that the service called the expected repository method. `assertThrows(...)` checks missing-student behavior.

## MockMvc

MockMvc sends requests to `/api/grades/{marks}` and `/api/students` without starting an external server. The tests check JSON response fields, HTTP status codes, rejected invalid marks, and a successful student creation. The API advice formats validation and business-rule errors as JSON with HTTP 400; missing students map to HTTP 404.
