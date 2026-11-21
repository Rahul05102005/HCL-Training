# Streams Notes

## Creating streams

```java
orders.stream();                         // from a collection
Stream.of("a", "b");                    // from values
Arrays.stream(new int[] {1, 2, 3});      // from an array
Stream.empty();                          // no values
```

A stream describes work over data; it does not store the data. A stream is normally consumed once.

## Intermediate and terminal operations

Intermediate operations return another stream and are lazy. A terminal operation starts the pipeline.

```java
List<String> names = orders.stream()
    .filter(order -> order.getRevenue() > 50)       // keep matching orders
    .map(Order::getCustomerName)                    // transform to names
    .distinct().sorted().limit(5)                   // unique, ordered, bounded
    .collect(Collectors.toList());                  // terminal collection
```

`flatMap` replaces each item with a stream and joins those streams into one:

```java
List<String> products = orders.stream()
    .flatMap(order -> order.getItems().stream())
    .map(OrderLine::getProductName).distinct().toList();
```

`forEach` performs a terminal action; use it mainly to display results. `count` counts matches. `anyMatch`, `allMatch`, and `noneMatch` check predicates and stop early when possible. `findFirst` returns the first value as an `Optional`. `max` and `min` select extrema. `reduce` combines values, such as `map(Order::getRevenue).reduce(0.0, Double::sum)`.

## Laziness and reuse

Building `orders.stream().filter(...)` does not evaluate the filter yet. Calling `count`, `collect`, or another terminal operation does. A terminal operation consumes that stream; create a new stream from the collection for another report.

Avoid external mutation such as adding each result to a shared list in `forEach`. Use collectors to build results. This is important for correctness and especially for parallel streams. The example's `peek` only prints one selected debug line; it is not used to alter data.

## Collectors

```java
orders.stream().collect(Collectors.toList());
orders.stream().map(Order::getCustomerName).collect(Collectors.toSet());
orders.stream().collect(Collectors.groupingBy(Order::getStatus));
orders.stream().collect(Collectors.partitioningBy(o -> o.getStatus() == OrderStatus.COMPLETED));
orders.stream().collect(Collectors.toMap(Order::getOrderId, o -> o));
orders.stream().map(Order::getCustomerName).collect(Collectors.joining(", "));
orders.stream().collect(Collectors.summarizingDouble(Order::getRevenue));
```

`groupingBy` creates groups keyed by a classifier. `partitioningBy` creates two groups keyed by a boolean predicate. `toMap` builds key/value pairs and needs a merge rule when keys may collide. `joining` formats strings. `summarizingDouble` returns count, sum, minimum, average, and maximum. Downstream collectors such as `summingDouble` compute an aggregate per group.

## Sequential and parallel streams

Sequential streams process elements on the calling thread. `parallelStream` can split CPU-heavy work across threads, but splitting and coordination can cost more than they save for small or inexpensive tasks. Use parallel streams only after measuring realistic workloads. Avoid shared mutable state and make each mapping operation independent. Day 14 measures both approaches with the same data, warm-up, repeated runs, a consumed checksum, and a result-equality check.
