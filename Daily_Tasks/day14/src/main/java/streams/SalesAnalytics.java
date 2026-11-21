package streams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.DoubleSummaryStatistics;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SalesAnalytics {
    private static final List<String> CUSTOMERS = List.of("Asha", "Ravi", "Meera", "Arjun", "Neha",
            "Kabir", "Isha", "Dev", "Tara", "Vikram");
    private static final List<String> CATEGORIES = List.of("Books", "Electronics", "Home", "Sports");
    private static final List<String> PRODUCTS = List.of("Java Guide", "SQL Handbook", "Headphones",
            "Keyboard", "Coffee Maker", "Desk Lamp", "Yoga Mat", "Water Bottle");
    private static final List<Double> PRICES = List.of(19.99, 24.50, 79.95, 49.99, 39.90, 18.75, 29.95, 12.50);

    public enum OrderStatus { COMPLETED, PROCESSING, CANCELLED }

    public static final class OrderLine {
        private final String category;
        private final String productName;
        private final int quantity;
        private final double unitPrice;

        public OrderLine(String category, String productName, int quantity, double unitPrice) {
            this.category = required(category, "category");
            this.productName = required(productName, "productName");
            if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive");
            if (!Double.isFinite(unitPrice) || unitPrice < 0) throw new IllegalArgumentException("unitPrice must be non-negative");
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getCategory() { return category; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public double getRevenue() { return quantity * unitPrice; }
    }

    public static final class Order {
        private final String orderId;
        private final String customerName;
        private final List<OrderLine> items;
        private final OrderStatus status;

        public Order(String orderId, String customerName, List<OrderLine> items, OrderStatus status) {
            this.orderId = required(orderId, "orderId");
            this.customerName = required(customerName, "customerName");
            if (items == null || items.isEmpty() || items.stream().anyMatch(Objects::isNull))
                throw new IllegalArgumentException("items must contain at least one valid line");
            this.items = List.copyOf(items);
            this.status = Objects.requireNonNull(status, "status is required");
        }

        public String getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public List<OrderLine> getItems() { return items; }
        public OrderStatus getStatus() { return status; }
        public String getCategory() { return items.get(0).getCategory(); }
        public String getProductName() { return items.get(0).getProductName(); }
        public int getQuantity() { return items.stream().mapToInt(OrderLine::getQuantity).sum(); }
        public double getUnitPrice() { return items.get(0).getUnitPrice(); }
        public double getRevenue() { return items.stream().mapToDouble(OrderLine::getRevenue).sum(); }

        @Override public String toString() {
            return "%s | %s | %s | %s | qty=%d | revenue=$%.2f".formatted(
                    orderId, customerName, status, getProductName(), getQuantity(), getRevenue());
        }
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    public static List<Order> createSampleOrders() {
        List<Order> orders = new ArrayList<>(1_000);
        for (int i = 0; i < 1_000; i++) {
            int first = i % PRODUCTS.size();
            int second = (i * 3 + 1) % PRODUCTS.size();
            List<OrderLine> items = new ArrayList<>();
            items.add(new OrderLine(CATEGORIES.get(first % CATEGORIES.size()), PRODUCTS.get(first),
                    1 + (i * 7 % 5), PRICES.get(first)));
            if (i % 3 == 0) items.add(new OrderLine(CATEGORIES.get(second % CATEGORIES.size()), PRODUCTS.get(second),
                    1 + (i * 11 % 3), PRICES.get(second)));
            orders.add(new Order("ORD-%04d".formatted(i + 1), CUSTOMERS.get((i * 7) % CUSTOMERS.size()),
                    items, OrderStatus.values()[i % OrderStatus.values().length]));
        }
        return List.copyOf(orders);
    }

    private static double cpuHeavy(Order order) {
        double value = order.getRevenue();
        for (int i = 1; i <= 4_000; i++) value = Math.sqrt(value * value + i * 0.0001);
        return value;
    }

    private static long benchmark(List<Order> orders, boolean parallel) {
        long start = System.nanoTime();
        double checksum = (parallel ? orders.parallelStream() : orders.stream()).mapToDouble(SalesAnalytics::cpuHeavy).sum();
        long elapsed = System.nanoTime() - start;
        if (!Double.isFinite(checksum)) throw new IllegalStateException("benchmark result is invalid");
        return elapsed;
    }

    private static String millis(double nanos) { return "%.3f ms".formatted(nanos / 1_000_000.0); }

    public static void main(String[] args) {
        List<Order> orders = createSampleOrders();
        if (orders.size() != 1_000) throw new IllegalStateException("Expected exactly 1,000 orders");

        // Collection, Stream.of, arrays, and empty stream creation.
        long streamSources = Stream.of(orders.stream().count(), Stream.of("one", "two").count(),
                Arrays.stream(new int[]{1, 2, 3}).count(), Stream.empty().count()).count();

        Map<String, Double> categoryRevenue = orders.stream().flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(OrderLine::getCategory, LinkedHashMap::new,
                        Collectors.summingDouble(OrderLine::getRevenue)));
        Map<String, Double> customerRevenue = orders.stream().collect(Collectors.groupingBy(Order::getCustomerName,
                Collectors.summingDouble(Order::getRevenue)));
        List<Map.Entry<String, Double>> topCustomers = customerRevenue.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                .limit(3).toList();
        Map<Boolean, List<Order>> completion = orders.stream()
                .collect(Collectors.partitioningBy(o -> o.getStatus() == OrderStatus.COMPLETED));
        double averageBasketSize = orders.stream().mapToInt(Order::getQuantity).average().orElse(0.0);
        String productList = orders.stream().flatMap(o -> o.getItems().stream()).map(OrderLine::getProductName)
                .distinct().sorted().collect(Collectors.joining(", "));
        long orderCount = orders.stream().count();
        boolean hasCancelled = orders.stream().anyMatch(o -> o.getStatus() == OrderStatus.CANCELLED);
        boolean allOrdersHaveItems = orders.stream().allMatch(o -> !o.getItems().isEmpty());
        boolean noOrdersArePending = orders.stream().noneMatch(o -> o.getStatus() == null);
        String firstOrder = orders.stream().findFirst().orElseThrow().getOrderId();
        Order highestValue = orders.stream().max(Comparator.comparingDouble(Order::getRevenue)
                .thenComparing(Order::getOrderId, Comparator.reverseOrder())).orElseThrow();
        List<Order> completedBooks = orders.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .filter(o -> o.getItems().stream().anyMatch(line -> line.getCategory().equals("Books"))).toList();
        List<String> transformed = orders.stream().limit(3).map(o -> o.getOrderId() + ":" + o.getCustomerName()).toList();
        List<String> collectedCustomers = orders.stream().map(Order::getCustomerName).distinct()
                .sorted().collect(Collectors.toList());
        List<String> sampleProducts = orders.stream().flatMap(o -> o.getItems().stream())
                .map(OrderLine::getProductName).distinct().sorted().limit(5).toList();
        Map<String, Order> orderMap = orders.stream().limit(5)
                .collect(Collectors.toMap(Order::getOrderId, o -> o, (first, duplicate) -> first, LinkedHashMap::new));
        DoubleSummaryStatistics revenueStats = orders.stream().collect(Collectors.summarizingDouble(Order::getRevenue));
        double totalRevenue = orders.stream().map(Order::getRevenue).reduce(0.0, Double::sum);
        Set<String> productSet = orders.stream().flatMap(o -> o.getItems().stream())
                .map(OrderLine::getProductName).collect(Collectors.toSet());
        List<Order> sortedSample = orders.stream().sorted(Comparator.comparingDouble(Order::getRevenue).reversed())
                .limit(5).toList();
        List<Order> debugSample = orders.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .peek(o -> { if (o.getOrderId().endsWith("0001")) System.out.println("Debug peek: " + o.getOrderId()); })
                .limit(1).toList();
        Stream<Order> lazyStream = orders.stream().filter(o -> o.getRevenue() > 0);
        long lazyResult = lazyStream.count();

        System.out.println("Orders: " + orderCount);
        System.out.println("Stream sources demonstrated: " + streamSources + " (collection, Stream.of, array, empty)");
        System.out.println("Revenue by category: " + categoryRevenue);
        categoryRevenue.forEach((category, revenue) -> System.out.println("  " + category + " => $" + "%.2f".formatted(revenue)));
        System.out.println("Top 3 customers: " + topCustomers);
        System.out.println("Completed orders: " + completion.get(true).size() + "; non-completed orders: " + completion.get(false).size());
        System.out.println("Average basket size (units/order): " + "%.2f".formatted(averageBasketSize));
        System.out.println("Distinct product list: " + productList);
        System.out.println("Has cancelled order: " + hasCancelled);
        System.out.println("All orders have items: " + allOrdersHaveItems + "; no invalid status: " + noOrdersArePending + "; first order: " + firstOrder);
        System.out.println("Highest-value order: " + highestValue);
        System.out.println("Completed orders containing Books: " + completedBooks.size());
        System.out.println("Mapped order labels: " + transformed);
        System.out.println("Collectors.toList() customers: " + collectedCustomers);
        System.out.println("Flattened, sorted, distinct, limited products: " + sampleProducts);
        System.out.println("Order map sample size: " + orderMap.size() + "; product set size: " + productSet.size());
        System.out.println("Top five orders: " + sortedSample.stream().map(Order::getOrderId).toList());
        System.out.println("Debug sample count: " + debugSample.size());
        System.out.println("Revenue statistics: " + revenueStats);
        System.out.println("Reduced total revenue: $" + "%.2f".formatted(totalRevenue));
        System.out.println("Laziness: the filter pipeline was defined before count() ran; matching orders=" + lazyResult);

        // Warm up both pipelines, then average three measurements over identical input.
        benchmark(orders, false); benchmark(orders, true);
        long sequentialTotal = 0, parallelTotal = 0;
        for (int i = 0; i < 3; i++) {
            sequentialTotal += benchmark(orders, false);
            parallelTotal += benchmark(orders, true);
        }
        double sequentialAverage = sequentialTotal / 3.0;
        double parallelAverage = parallelTotal / 3.0;
        double sequentialResult = orders.stream().mapToDouble(SalesAnalytics::cpuHeavy).sum();
        double parallelResult = orders.parallelStream().mapToDouble(SalesAnalytics::cpuHeavy).sum();
        boolean equivalent = Math.abs(sequentialResult - parallelResult) < 0.0001;
        System.out.println("Sequential average (3 runs): " + millis(sequentialAverage));
        System.out.println("Parallel average (3 runs): " + millis(parallelAverage));
        System.out.println("Sequential/parallel result equality: " + equivalent);
        if (!equivalent || lazyResult != orderCount)
            throw new IllegalStateException("Stream verification failed");
    }
}
