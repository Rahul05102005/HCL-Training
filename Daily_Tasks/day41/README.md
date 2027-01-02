# Day 41 – Mockito

Mockito creates test doubles so a service can be tested without a database, email server, or other external dependency. A mock is different from a real object: it has no real implementation until a test stubs a response.

`OrderServiceTest` demonstrates:

- `@Mock` for `OrderRepository` and `NotificationSender`.
- `@InjectMocks` for the service under test.
- `when(...).thenReturn(...)` for success and `thenThrow(...)` for failure.
- `verify`, `times(1)`, and `never()` for interaction contracts.
- `ArgumentCaptor<Order>` to inspect the exact entity sent to `save`.
- BDDMockito `given`, `willReturn`, and `then`.

Only dependencies are mocked; `OrderService` and `Order` remain real. Do not mock everything: value objects and simple domain rules are clearer as real objects.

Run the exercise:

```powershell
mvn -f Daily_Tasks/day41/pom.xml test
```

The existing SportX backend also contains Mockito unit tests for `AuthService` and `TeamService`. They use `@Mock`, repository stubbing, and exception assertions without connecting to MySQL.
