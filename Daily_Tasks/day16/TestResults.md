# Day 16 Test Results

| Test/check | Expected result | Actual result | Status |
|---|---|---|---|
| Compile application | JDK 21 compilation succeeds | `javac` exit code 0 | PASS |
| Sequential suppliers | Three prices returned in order | A, B, C returned; measured 3107 ms | PASS |
| Callable/Future | Three values retrieved; `get()` may wait | Three prices returned; explanatory wait message printed; 1029 ms | PASS |
| Executor shutdown | Pool is shut down after use | `shutdown()` is in `finally` | PASS |
| CompletableFuture transforms and combine | `thenApply` processes values; `thenCombine` combines A and B | Processed A/B and combined line printed | PASS |
| `allOf` completion | Wait for A, B, C and combined stage | Joined successfully and all results printed | PASS |
| Supplier failure and recovery | Failure visible and fallback used | Supplier C failure printed; fallback $20.75 returned | PASS |
| Measured timing | All three values measured via nanoTime | 3107, 1029, 1043 ms in captured run | PASS |
| Existing tournament integration | Reuse safe concurrency point or document why not changed | Existing analytics is already async; ordered writes left sequential | PASS (source review) |
