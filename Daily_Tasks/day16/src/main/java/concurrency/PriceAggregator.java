package concurrency;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Compares sequential, ExecutorService, and CompletableFuture price lookups. */
public class PriceAggregator {
    private static final int DELAY_MILLIS = 1_000;

    private record TimedResult<T>(T value, long elapsedMillis) { }

    public static void main(String[] args) throws Exception {
        TimedResult<List<String>> sequential = sequential();
        TimedResult<List<String>> executor = withExecutor();
        TimedResult<List<String>> async = withCompletableFuture();

        System.out.println("\n=== Measured comparison (milliseconds) ===");
        print("Sequential", sequential);
        print("ExecutorService", executor);
        print("CompletableFuture", async);
    }

    private static String fetchPrice(String supplier, double price) throws InterruptedException {
        Thread.sleep(DELAY_MILLIS);
        return "%s: $%.2f".formatted(supplier, price);
    }

    private static TimedResult<List<String>> sequential() throws InterruptedException {
        long start = System.nanoTime();
        System.out.println("=== Sequential ===");
        List<String> prices = List.of(fetchPrice("Supplier A", 19.99),
                fetchPrice("Supplier B", 21.49), fetchPrice("Supplier C", 20.75));
        prices.forEach(System.out::println);
        return timed(prices, start);
    }

    private static TimedResult<List<String>> withExecutor() throws Exception {
        long start = System.nanoTime();
        System.out.println("\n=== ExecutorService + Callable/Future ===");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            List<Callable<String>> tasks = List.of(
                    () -> fetchPrice("Supplier A", 19.99),
                    () -> fetchPrice("Supplier B", 21.49),
                    () -> fetchPrice("Supplier C", 20.75));
            List<Future<String>> futures = tasks.stream().map(pool::submit).toList();
            System.out.println("Calling Future.get() waits here if that supplier is not finished.");
            List<String> prices = futures.stream().map(future -> {
                try { return future.get(); }
                catch (Exception exception) { throw new RuntimeException("Price lookup failed", exception); }
            }).toList();
            prices.forEach(System.out::println);
            return timed(prices, start);
        } finally {
            pool.shutdown();
        }
    }

    private static TimedResult<List<String>> withCompletableFuture() {
        long start = System.nanoTime();
        System.out.println("\n=== CompletableFuture ===");
        CompletableFuture<String> a = CompletableFuture
                .supplyAsync(() -> fetch("Supplier A", 19.99)).thenApply(price -> "Processed " + price);
        CompletableFuture<String> b = CompletableFuture
                .supplyAsync(() -> fetch("Supplier B", 21.49)).thenApply(price -> "Processed " + price);
        CompletableFuture<String> c = CompletableFuture.<String>supplyAsync(
                () -> { throw new IllegalStateException("Supplier C is temporarily unavailable"); })
                .exceptionally(error -> {
                    System.out.println("Supplier C failed: " + error.getMessage());
                    return "Supplier C: fallback price $20.75";
                });
        CompletableFuture<String> pair = a.thenCombine(b, (first, second) -> first + " | " + second);
        CompletableFuture.allOf(a, b, c, pair).join();
        System.out.println("Combined A and B: " + pair.join());
        List<String> prices = List.of(a.join(), b.join(), c.join());
        prices.forEach(System.out::println);
        return timed(prices, start);
    }

    private static String fetch(String supplier, double price) {
        try { return fetchPrice(supplier, price); }
        catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while contacting " + supplier, exception);
        }
    }

    private static <T> TimedResult<T> timed(T value, long startNanos) {
        return new TimedResult<>(value, (System.nanoTime() - startNanos) / 1_000_000);
    }

    private static void print(String label, TimedResult<List<String>> result) {
        System.out.printf("%-18s %4d ms | %s%n", label, result.elapsedMillis(), result.value());
    }
}
