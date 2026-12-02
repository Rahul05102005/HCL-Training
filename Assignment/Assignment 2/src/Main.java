import java.util.List;
import java.util.Optional;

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

        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();
        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);
        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        System.out.println("=== Class Summary ===");
        System.out.println("Passed students: " + passedCount);
        System.out.println("Highest mark: " + highestMark);
        System.out.printf("Average mark: %.2f%n", averageMark);

        System.out.println("\n=== Optional Student Search ===");
        showSearchResult(students, 1006);
        showSearchResult(students, 9999);

        System.out.println("\n" + buildPerformanceReport(students));
    }

    private static Optional<Student> findStudentById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.id() == id)
                .findFirst();
    }

    private static void showSearchResult(List<Student> students, int id) {
        Optional<Student> result = findStudentById(students, id);
        result.ifPresentOrElse(
                student -> System.out.println("Found: " + formatStudent(student)),
                () -> System.out.println("No student found with ID " + id + "."));
    }

    private static String formatStudent(Student student) {
        return String.format("ID: %d | Name: %s | Marks: %d | Grade: %s",
                student.id(), student.name(), student.marks(), gradeFor(student.marks()));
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
        StringBuilder rows = new StringBuilder();
        for (Student student : students) {
            rows.append(String.format("| %-12d | %-20s | %5d | %5s |%n",
                    student.id(), student.name(), student.marks(), gradeFor(student.marks())));
        }

        return """
                Student Performance Report
                +--------------+----------------------+-------+-------+
                | Student ID   | Name                 | Marks | Grade |
                +--------------+----------------------+-------+-------+
                %s+--------------+----------------------+-------+-------+
                """.formatted(rows);
    }
}
