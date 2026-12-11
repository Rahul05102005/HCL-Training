# Reviewing the Java Streams

The prompts below are ready to use in GitHub Copilot. The initial snippets are illustrative drafts written for this exercise.

## 1. Available products

**Requirement.** Return in-stock products above the price threshold, sorted by price and then ID.

**Prompt.** Using the `Product` record, return products with positive stock and a price strictly above the supplied threshold in cents. Break price ties by ascending product ID. Keep the input list unchanged.

**Illustrative draft**

```java
var matches = products.stream()
        .filter(product -> product.stock() > 0 || product.priceCents() >= minimumPriceCents)
        .toList();
var sorted = matches.stream()
        .sorted(Comparator.comparingLong(Product::priceCents))
        .toList();
```

The OR admits a product that meets only one rule. The inclusive comparison also admits the threshold price, and sorting by price alone makes ties depend on input order. Keep filtering and sorting in one pipeline.

**Correction**

```java
return products.stream()
        .filter(product -> product.stock() > 0 && product.priceCents() > minimumPriceCents)
        .sorted(Comparator.comparingLong(Product::priceCents).thenComparingInt(Product::id))
        .toList();
```

**PASS.** Expected IDs 3, 4, 5 in that order. Actual output was Mouse, Desk Lamp, Keyboard. The higher threshold returned an empty list.

## 2. Order totals by status

**Requirement.** Sum every order's amount within its own status.

**Prompt.** Group the `Order` records by their status enum, then sum the amount in cents within each group. Include cancelled orders in the status audit, and return an empty map for empty input.

**Illustrative draft**

```java
return orders.stream()
        .collect(Collectors.groupingBy(Order::status, Collectors.counting()));
```

Counting gives the number of orders in each group. The report needs their amounts added.

**Correction**

```java
return orders.stream()
        .collect(Collectors.groupingBy(Order::status, Collectors.summingLong(Order::amountCents)));
```

**PASS.** Expected and actual amounts were DELIVERED 43000, SHIPPED 2000, and CANCELLED 50000 cents. Empty input returned an empty map.

## 3. Top customers

**Requirement.** Rank customers by delivered spending and return up to three, breaking ties by ID.

**Prompt.** Using the `Customer` and `Order` records, sum delivered amounts by customer ID. Exclude customers without deliveries, sort by spending descending and ID ascending, then take up to three. Use sequential streams and collectors without mutating an external map.

**Illustrative draft**

```java
Map<Integer, Long> totals = new HashMap<>();
orders.parallelStream()
        .forEach(order -> totals.merge(order.customerId(), order.amountCents(), Long::sum));
var top = totals.entrySet().stream()
        .limit(3)
        .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
        .toList();
```

Parallel writes to a shared HashMap can race. The draft also includes shipped and cancelled amounts, cuts the list before ranking, and leaves ties unspecified.

**Correction**

```java
Map<Integer, Long> deliveredTotals = orders.stream()
        .filter(order -> order.status() == Status.DELIVERED)
        .collect(Collectors.groupingBy(Order::customerId, Collectors.summingLong(Order::amountCents)));

return customers.stream()
        .filter(customer -> deliveredTotals.containsKey(customer.id()))
        .map(customer -> new CustomerTotal(customer.id(), customer.name(), deliveredTotals.get(customer.id())))
        .sorted(Comparator.comparingLong(CustomerTotal::amountCents).reversed()
                .thenComparingInt(CustomerTotal::customerId))
        .limit(3)
        .toList();
```

**PASS.** Expected and actual ranking was Aarav 15000, Meera 15000, and Rohan 8000 cents. The smaller input returned only Kavya at 5000 cents.
