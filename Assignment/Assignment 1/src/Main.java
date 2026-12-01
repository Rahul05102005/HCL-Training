import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;


public class Main {

    record Student(int studentId, String name, int marks) { }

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
                "ID: %d | Name: %-14s | Marks: %d | Grade: %s",
                student.studentId(), student.name(), student.marks(), gradeFor(student.marks()));
        Consumer<String> printer = System.out::println;

        System.out.println("=== Complete Student Details ===");
        students.stream().map(studentFormatter).forEach(printer);

        List<Student> passedStudents = students.stream()
                .filter(passedPredicate)
                .toList();
        System.out.println("\n=== Passed Students (50 or above) ===");
        passedStudents.stream().map(studentFormatter).forEach(printer);

        long passedCount = students.stream().filter(passedPredicate).count();
        Optional<Student> highestStudent = students.stream()
                .max((first, second) -> Integer.compare(first.marks(), second.marks()));
        double averageMarks = students.stream().mapToInt(Student::marks).average().orElse(0.0);

        System.out.println("\n=== Class Summary ===");
        System.out.println("Total number of passed students: " + passedCount);
        highestStudent.ifPresent(student -> System.out.printf(
                "Highest mark: %d (%s, ID %d)%n", student.marks(), student.name(), student.studentId()));
        System.out.printf("Average mark: %.2f%n", averageMarks);

        System.out.println("\n=== Student Search ===");
        findStudentById(students, 1006).ifPresentOrElse(
                student -> System.out.println("Found: " + studentFormatter.apply(student)),
                () -> System.out.println("Student with ID 1006 was not found."));
        findStudentById(students, 9999).ifPresentOrElse(
                student -> System.out.println("Found: " + studentFormatter.apply(student)),
                () -> System.out.println("Student with ID 9999 was not found."));

        System.out.println("\n=== Student Performance Report ===");
        System.out.println(buildPerformanceReport(students));
    }

    private static Optional<Student> findStudentById(List<Student> students, int studentId) {
        return students.stream()
                .filter(student -> student.studentId() == studentId)
                .findFirst();
    }

    private static String gradeFor(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    private static String buildPerformanceReport(List<Student> students) {
        StringBuilder report = new StringBuilder("""
                +----------------+----------------------+-------+-------+
                | Student ID     | Name                 | Marks | Grade |
                +----------------+----------------------+-------+-------+
                """);
        students.forEach(student -> report.append(String.format(
                "| %-14d | %-20s | %-5d | %-5s |%n",
                student.studentId(), student.name(), student.marks(), gradeFor(student.marks()))));
        report.append("+----------------+----------------------+-------+-------+");
        return report.toString();
    }
}
