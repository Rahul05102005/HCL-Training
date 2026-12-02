import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Main {

    record Student(int id, String name, int marks) { }

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(1001, "Aarav Sharma", 86),
                new Student(1002, "Diya Patel", 92),
                new Student(1003, "Kabir Singh", 74),
                new Student(1004, "Ananya Gupta", 48),
                new Student(1005, "Ishaan Verma", 67),
                new Student(1006, "Meera Nair", 81),
                new Student(1007, "Rohan Das", 55),
                new Student(1008, "Sara Khan", 39),
                new Student(1009, "Vihaan Reddy", 96),
                new Student(1010, "Tara Iyer", 73)
        );

        Predicate<Student> passedPredicate = student -> student.marks() >= 50;
        Function<Student, String> studentFormatter = student -> String.format(
                "ID: %d | Name: %-14s | Marks: %d",
                student.id(), student.name(), student.marks());
        Consumer<String> printer = System.out::println;

        System.out.println("=== Students Scoring 50 or Above ===");
        for (Student student : students) {
            if (passedPredicate.test(student)) {
                printer.accept(studentFormatter.apply(student));
            }
        }
    }
}
