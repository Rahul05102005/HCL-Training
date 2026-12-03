# Day 16: Concurrency Essentials

## Objective

Compare waiting for independent supplier calls sequentially, with `ExecutorService`, and with `CompletableFuture` using Java 21.

## What it demonstrates

`PriceAggregator` simulates three supplier calls with a one second delay. It prints prices and measures elapsed time with `System.nanoTime()`. The executor approach submits `Callable` tasks and obtains their values with `Future.get()`. The asynchronous approach uses `supplyAsync`, `thenApply`, `thenCombine`, `allOf`, and `exceptionally`. Supplier C fails deliberately in that approach; its exception is reported and a fallback price is returned.

`Future.get()` blocks the calling thread until that future completes. Each approach is useful to compare here because the calls are independent and deliberately slow. Async execution is not beneficial for tiny CPU-only work, a single task, or tasks that must happen in order; it also adds coordination and error-handling complexity.

## Compile and run

From the repository root in PowerShell:

```powershell
$out = 'Daily_Tasks/day16/output'
javac -encoding UTF-8 -d $out Daily_Tasks/day16/src/main/java/concurrency/PriceAggregator.java
java -cp $out concurrency.PriceAggregator
```

The captured run is in `output/run-output.txt`. Actual checks are in `TestResults.md`; timings vary by machine and run.

## Existing project review

No tournament source was changed. The current service already has `generateTournamentAnalyticsAsync`, which returns an asynchronous analytics report, while fixture generation and schedule validation are ordered operations that update repositories and should remain sequential. See `ProjectConcurrencyReview.md`.

## Conclusion

For three independent one-second calls, parallel execution reduced observed elapsed time from about three seconds to about one second in this run. That result is an observation, not a general performance guarantee.
