# Optional and Date/Time Notes

## Optional

`Optional<T>` represents a value that might be present. It is useful as a method return type when a lookup may find nothing.

```java
Optional<String> known = Optional.of("Asha");       // value must not be null
Optional<String> maybe = Optional.ofNullable(input); // null becomes empty
Optional<String> missing = Optional.empty();         // explicitly unavailable
```

`map()` transforms a present value. `flatMap()` is useful when the transformation already returns an Optional, so the result stays a single Optional:

```java
Optional<Integer> length = known.map(String::length);
Optional<String> upper = maybe.flatMap(SubscriptionCalculator::uppercaseIfPresent);
```

`orElse()` returns a fallback value, but evaluates its argument immediately. `orElseGet()` calls a supplier only when the Optional is empty:

```java
String a = value.orElse(makeFallback());
String b = value.orElseGet(() -> makeFallback());
```

Use `orElseThrow()` when the value is required. A lookup can supply a domain-specific exception:

```java
Subscription subscription = repository.findById(id)
    .orElseThrow(() -> new SubscriptionNotFoundException(id));
```

`isPresent()` checks whether there is a value; `ifPresent()` acts only when there is one; `filter()` keeps a value only when it meets a condition. Prefer these or the fallback methods over unchecked `get()`. Return `Optional.empty()` for a missing result, not `null`. Optional generally belongs in return types, not entity fields or parameters.

## Date and time

- `LocalDate` represents a calendar date without a time or time zone.
- `LocalDateTime` represents a local date and clock time without a zone.
- `ZonedDateTime` includes a time zone and its rules.
- `Period` represents calendar years, months, and days.
- `Duration` represents elapsed time in seconds and smaller units.
- `DateTimeFormatter` parses or displays date/time values.

```java
LocalDate expiry = start.plus(Period.ofMonths(12));
long days = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
Duration elapsed = Duration.between(startTime, endTime);
String label = expiry.format(DateTimeFormatter.ofPattern("dd MMM uuuu"));
```

To convert an instant from UTC to India, keep the same instant and change its zone. `Asia/Kolkata` applies the zone's rules:

```java
ZonedDateTime ist = utc.withZoneSameInstant(ZoneId.of("Asia/Kolkata"));
```

The example uses fixed dates for subscription and time-zone calculations, while the displayed current status uses today's date.
