package modernjava;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Small executable examples of Java 9 through 21 language and library features. */
public class ModernJavaLab {
    sealed interface Shape permits Circle, Rectangle, Triangle { }
    record Circle(double radius) implements Shape {
        Circle { if (radius <= 0) throw new IllegalArgumentException("Radius must be positive"); }
    }
    record Rectangle(double length, double width) implements Shape {
        Rectangle {
            if (length <= 0 || width <= 0) throw new IllegalArgumentException("Dimensions must be positive");
        }
    }
    record Triangle(double base, double height) implements Shape {
        Triangle {
            if (base <= 0 || height <= 0) throw new IllegalArgumentException("Dimensions must be positive");
        }
    }
    record Customer(String name, String email) { }
    record Invoice(String number, double amount) { }

    public static void main(String[] args) {
        recordsAndShapes();
        invoiceTextBlock();
        immutableCollections();
        modernStrings();
        localVarAndInstanceof();
    }

    private static void recordsAndShapes() {
        System.out.println("=== Records and sealed shapes ===");
        var customer = new Customer("Asha", "asha@example.com");
        var sameCustomer = new Customer("Asha", "asha@example.com");
        System.out.println("Record: " + customer + ", accessor: " + customer.name());
        System.out.println("equals=" + customer.equals(sameCustomer)
                + ", hashCodes match=" + (customer.hashCode() == sameCustomer.hashCode()));

        List<Shape> shapes = List.of(new Circle(2), new Rectangle(4, 3), new Triangle(5, 2));
        for (Shape shape : shapes) {
            double area = switch (shape) {
                case Circle circle -> Math.PI * circle.radius() * circle.radius();
                case Rectangle rectangle -> rectangle.length() * rectangle.width();
                case Triangle triangle -> triangle.base() * triangle.height() / 2;
            };
            System.out.printf("%s area = %.2f%n", shape, area);
        }
        try { new Circle(0); }
        catch (IllegalArgumentException exception) { System.out.println("Invalid circle rejected: " + exception.getMessage()); }
        int dayNumber = 17;
        String dayType = switch (dayNumber) {
            case 16, 17 -> "Java learning lab";
            default -> "Other training day";
        };
        System.out.println("Switch expression: " + dayType);
    }

    private static void invoiceTextBlock() {
        System.out.println("\n=== Invoice text block ===");
        var invoice = new Invoice("INV-2026-017", 1250.00);
        String email = """
                Hello %s,

                Invoice: %s
                Amount due: $%.2f
                Payment: Please pay by bank transfer within 30 days.
                """.formatted("Asha", invoice.number(), invoice.amount());
        System.out.print(email);
    }

    private static void immutableCollections() {
        System.out.println("\n=== Immutable factory collections ===");
        List<String> sports = List.of("Football", "Cricket");
        Set<String> codes = Set.of("FB", "CR");
        Map<String, Integer> players = Map.of("Football", 11, "Cricket", 11);
        System.out.println(sports + " | " + codes + " | " + players);
        try { sports.add("Hockey"); }
        catch (UnsupportedOperationException exception) { System.out.println("List.of rejects structural modification"); }
    }

    private static void modernStrings() {
        System.out.println("\n=== String methods ===");
        String cleaned = "  Asha Rao  ".strip();
        System.out.println("strip: [" + cleaned + "]");
        System.out.println("isBlank: " + "   ".isBlank());
        System.out.println("lines: " + "Football\nCricket".lines().map(String::strip).toList());
        System.out.println("repeat: " + "Go! ".repeat(2));
    }

    private static void localVarAndInstanceof() {
        System.out.println("\n=== var and instanceof pattern matching ===");
        var label = "local inference keeps the declared value's type";
        Object candidate = new Circle(3);
        if (candidate instanceof Circle circle) {
            System.out.println(label + "; matched radius=" + circle.radius());
        }
    }
}
