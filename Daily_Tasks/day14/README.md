# Day 14: Streams API

## Objective
Use Java 21 streams to summarize deterministic sales data and practice stream pipelines and collectors.

## Topics and features
`SalesAnalytics.java` creates exactly 1,000 immutable orders. Orders have one or two product lines, so revenue, quantities, category summaries, and flattened product names reflect the full basket. It demonstrates collection streams, `Stream.of`, `Arrays.stream`, and empty streams; filtering, mapping, flattening, sorting, distinct values, limiting, debug-only `peek`, and all requested terminal operations.

Collectors include `toList`, `toSet`, `groupingBy`, `partitioningBy`, `toMap`, `joining`, `summarizingDouble`, `summingDouble`, and reduction. The application also compares sequential and parallel CPU-heavy mappings after warm-up and verifies equivalent results. Parallel streams are workload and machine dependent; the observed run is not a guarantee of faster parallel execution.

## Existing tournament reports
The tournament project already implements player leaderboards and tournament analytics with streams. No manual filtering, grouping, sorting, or aggregation loop was found inside a suitable report that needed conversion. Operational scheduling and fixture-generation loops were left alone. See `StreamsProjectReview.md`.

## Compile and run
From the repository root with JDK 21:

```powershell
$out = 'Daily_Tasks/day14/compile-check'
if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force $out | Out-Null
javac -encoding UTF-8 -d $out Daily_Tasks/day14/src/main/java/streams/SalesAnalytics.java
java -cp $out streams.SalesAnalytics
```

## Verification
Day 14 compiled and ran successfully when compiled to `Daily_Tasks/day14/compile-check`. Its output and observed benchmark are recorded in `TestResults.md`. The tournament production sources compiled with `javac`. Maven tests could not run because Maven reports that it cannot create its local repository at `C:\.m2\repository` (Access denied).

## Conclusion
The example combines common stream operations into readable sales reports while keeping pipelines free of shared mutable state.
