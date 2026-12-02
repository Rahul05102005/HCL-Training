# Day 15: Optional and Date/Time

## Objective

Practice handling missing values with `Optional` and work with Java's `java.time` API through a small subscription example.

## What the example covers

`SubscriptionCalculator.java` models a subscription with validated values, calculates its expiry and grace-period dates, reports days remaining and status, and formats the dates. The console run also demonstrates `LocalDateTime`, `Duration`, `Period`, a UTC-to-IST conversion, Optional transformations, lazy defaults, and a custom not-found exception.

The expiry date is included in the active period. The grace period starts the next day and includes its end date. Days remaining is zero once the expiry date has passed.

## Existing project review

The Sports Tournament repository and service already return `Optional` for ID lookups, and required records are handled with `orElseThrow()`. Its tournament dates and fixture/match times already use `LocalDate` and `LocalDateTime`. No suitable legacy `Date` or `Calendar` usage was found in the reviewed Java sources, so no tournament source files needed changes. See the two review notes for details.

## Compile and run

From the repository root with JDK 21:

```powershell
$out = 'Daily_Tasks/day15/compile-check'
New-Item -ItemType Directory -Force $out | Out-Null
javac -encoding UTF-8 -d $out Daily_Tasks/day15/src/main/java/datetime/SubscriptionCalculator.java
java -cp $out datetime.SubscriptionCalculator
```

## Verification

The Day 15 compile, console run, status boundary checks, and tournament Maven test results are recorded in `TestResults.md`. All 9 existing tournament tests passed. Maven was pointed at the existing user cache because its default local repository location was inaccessible. The tournament lookup and date/time findings are inspections of the current project source, not changes made by Day 15.

## Conclusion

This day shows how Optional makes missing values explicit and how `java.time` supports clear calendar and time calculations.
