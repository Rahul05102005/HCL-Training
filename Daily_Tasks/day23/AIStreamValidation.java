import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class AIStreamValidation {
    record Product(int id, String name, long priceCents, int stock) {}
    record Order(int id, int customerId, Status status, long amountCents) {}
    record Customer(int id, String name) {}
    record CustomerTotal(int customerId, String name, long amountCents) {}

    enum Status {
        DELIVERED, SHIPPED, CANCELLED
    }

    static List<Product> availableProducts(List<Product> products, long minimumPriceCents) {
        return products.stream()
                .filter(product -> product.stock() > 0 && product.priceCents() > minimumPriceCents)
                .sorted(Comparator.comparingLong(Product::priceCents).thenComparingInt(Product::id))
                .toList();
    }

    static Map<Status, Long> orderTotalsByStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::status, Collectors.summingLong(Order::amountCents)));
    }

    static List<CustomerTotal> topCustomers(List<Customer> customers, List<Order> orders) {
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
    }

    public static void main(String[] args) {
        var notebook = new Product(1, "Notebook", 2500, 4);
        var headphones = new Product(2, "Headphones", 6500, 0);
        var mouse = new Product(3, "Mouse", 4000, 7);
        var lamp = new Product(4, "Desk Lamp", 4000, 3);
        var keyboard = new Product(5, "Keyboard", 7000, 2);
        var products = List.of(keyboard, lamp, notebook, headphones, mouse);

        var customers = List.of(new Customer(104, "Kavya"), new Customer(102, "Meera"),
                new Customer(101, "Aarav"), new Customer(105, "Diya"), new Customer(103, "Rohan"),
                new Customer(106, "Neha"));
        var orders = List.of(new Order(1, 101, Status.DELIVERED, 12000),
                new Order(2, 101, Status.DELIVERED, 3000),
                new Order(3, 102, Status.DELIVERED, 15000),
                new Order(4, 103, Status.DELIVERED, 8000),
                new Order(5, 104, Status.DELIVERED, 5000),
                new Order(6, 104, Status.SHIPPED, 2000),
                new Order(7, 105, Status.CANCELLED, 50000));

        check("Available products", List.of(mouse, lamp, keyboard), availableProducts(products, 2500));
        check("No available products above threshold", List.of(), availableProducts(products, 7000));
        check("Order totals by status",
                Map.of(Status.DELIVERED, 43000L, Status.SHIPPED, 2000L, Status.CANCELLED, 50000L),
                orderTotalsByStatus(orders));
        check("No orders to group", Map.of(), orderTotalsByStatus(List.of()));
        check("Top three customers",
                List.of(new CustomerTotal(101, "Aarav", 15000), new CustomerTotal(102, "Meera", 15000),
                        new CustomerTotal(103, "Rohan", 8000)),
                topCustomers(customers, orders));
        check("Fewer than three customers with deliveries", List.of(new CustomerTotal(104, "Kavya", 5000)),
                topCustomers(customers, List.of(orders.get(4), orders.get(5), orders.get(6))));
    }

    static void check(String test, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(test + " | expected " + expected + " | got " + actual);
        }
        System.out.println("PASS " + test + " | " + actual);
    }
}
