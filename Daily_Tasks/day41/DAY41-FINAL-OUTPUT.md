# Day 41 – Mockito Final Output

## Objective

Practise Mockito with JUnit 5 and apply isolated service-layer testing to the existing SportX backend.

## Mockito concepts covered

The exercise demonstrates mocks versus real objects, `@Mock`, `@InjectMocks`, `when().thenReturn()`, `thenThrow()`, `verify()`, `times()`, `never()`, `ArgumentCaptor`, and BDDMockito's `given()`, `willReturn()`, and `then()`.

## OrderService implementation

`OrderService` validates a non-null `Order`, saves it through `OrderRepository`, sends a confirmation through `NotificationSender`, and returns the saved entity. Repository failures are wrapped in `OrderProcessingException`; notification is only attempted after a successful save.

## Test coverage

`OrderServiceTest` covers successful save/return/notification, exact repository interaction count, captured order values, BDDMockito success, repository failure, notification suppression, null input, and invalid order data.

## SportX Mockito coverage

The existing backend tests `AuthServiceTest` and `TeamServiceTest` use Mockito with actual SportX service constructors and mocked repositories/dependencies. They cover duplicate registration, invalid roles, inactive Google users, team capacity, missing teams, and successful team creation. No real database is used by these unit tests.

## Actual execution evidence

Run:

```powershell
mvn -f Daily_Tasks/day41/pom.xml test
mvn -f Sports_tournament/backend/pom.xml -Dtest=AuthServiceTest,TeamServiceTest test
```

Actual execution on 1 January 2027:

- Day 41 standalone Mockito module: **5 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS**.
- SportX `AuthServiceTest` and `TeamServiceTest`: **5 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS**.
- Both commands completed without a database connection in the Mockito tests.

## Bugs and remaining issues

No production SportX code was changed for Day 41. The OrderService example is deliberately standalone. A full SportX Maven test run may require the project's configured database/test profile; the isolated Mockito tests do not.
