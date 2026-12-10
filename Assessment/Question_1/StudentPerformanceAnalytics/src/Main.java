import java.util.List;

public class Main {
    public static void main(String[] args) {
        int searchId;
        try {
            searchId = args.length == 0 ? 4 : Integer.parseInt(args[0]);
        } catch (NumberFormatException exception) {
            System.err.println("Student ID must be an integer.");
            System.exit(1);
            return;
        }

        List<Student> sampleStudents = List.of(
                new Student(1, "Asha", "Computer Science", List.of(92, 95, 91)),
                new Student(2, "Bala", "Electronics", List.of(70, 78, 81)),
                new Student(3, "Charu", "Mechanical", List.of(68, 73, 66)),
                new Student(4, "Dev", "Computer Science", List.of(85, 88, 90)),
                new Student(5, "Esha", "Electronics", List.of(75, 75, 75)),
                new Student(6, "Farhan", "Mechanical", List.of(74, 79, 81)),
                new Student(7, "Gita", "Computer Science", List.of(78, 72, 80)),
                new Student(8, "Hari", "Electronics", List.of(90, 86, 89)),
                new Student(9, "Isha", "Mechanical", List.of(60, 62, 66)),
                new Student(10, "Jai", "Computer Science", List.of(69, 74, 71))
        );

        StudentManagement management = new StudentManagement();
        sampleStudents.forEach(management::addStudent);
        List<Student> students = management.getStudents();
        PerformanceAnalytics analytics = new PerformanceAnalytics();
        var report = analytics.generateDepartmentReports(students);

        System.out.println("All student records");
        management.displayStudents();

        System.out.println("\nSearch by ID " + searchId);
        management.findById(searchId).ifPresentOrElse(System.out::println,
                () -> System.out.println("No student found."));

        System.out.println("\nStudents scoring above 75%");
        analytics.above75(students).forEach(System.out::println);
        analytics.averageMarks(students).ifPresent(
                average -> System.out.printf("%nAverage mark %.2f/100%n", average));
        analytics.highestScoring(students).ifPresent(
                student -> System.out.println("Highest-scoring student: " + student));

        System.out.println("\nStudents sorted by total marks (descending)");
        analytics.sortByTotal(students).forEach(System.out::println);

        System.out.println("\nDepartment performance reports");
        report.join().forEach(System.out::println);
    }
}
