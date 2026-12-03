# Concurrency Notes

- **Thread vs executor:** A thread is an execution path. An executor manages worker threads and task submission, so the caller does not need to create and manage each thread manually.
- **Runnable vs Callable:** `Runnable` performs work without returning a value. `Callable<T>` returns a value and may throw a checked exception.
- **ExecutorService:** A task manager such as `Executors.newFixedThreadPool(3)`. Call `shutdown()` when submissions are finished.
- **Future and `get()`:** A `Future<T>` represents a result that may arrive later. `get()` waits if the result is not ready, tying up the calling thread during that wait.

```java
Future<String> result = pool.submit(() -> "price"); // Callable
String price = result.get();                        // waits if needed
```

- **CompletableFuture:** A composable future that can start work asynchronously and attach later steps.
- **`supplyAsync`:** Starts a computation that returns a value.
- **`thenApply`:** Transforms a completed value, such as formatting a price.
- **`thenCombine`:** Combines two independent completed results.
- **`allOf`:** Completes when all supplied futures complete; it does not itself collect their values, so call `join()`/`get()` on the individual futures afterward.
- **`exceptionally`:** Maps a failed computation to a fallback value (or another recovery result).

```java
CompletableFuture<String> price = CompletableFuture
    .supplyAsync(() -> "19.99")
    .thenApply(value -> "Price: $" + value)
    .exceptionally(error -> "Price unavailable");
```

Asynchronous work helps when independent operations spend meaningful time waiting on I/O. It usually does not help one tiny computation or ordered dependent work, and introduces scheduling and failure-handling overhead.
