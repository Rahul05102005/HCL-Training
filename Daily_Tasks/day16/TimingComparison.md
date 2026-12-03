# Timing Comparison

Measured in the captured JDK 21 run using `System.nanoTime()` and three simulated one-second suppliers. Values are from `output/run-output.txt`; future runs can vary.

| Approach | Execution Time | Result |
|---|---:|---|
| Sequential | 3107 ms | A $19.99, B $21.49, C $20.75 |
| ExecutorService | 1029 ms | A $19.99, B $21.49, C $20.75 |
| CompletableFuture | 1043 ms | A $19.99, B $21.49, C fallback $20.75 (C failure handled) |

The suppliers in the first two approaches each sleep for one second, one after another in sequential mode and concurrently in the executor. CompletableFuture starts independent calls concurrently; the demonstration deliberately fails supplier C to show recovery. Network conditions, machine load, and runtime scheduling affect timing. One measurement is not a benchmark or a universal performance claim.
