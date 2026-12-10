import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class PerformanceAnalytics {
    private static final Predicate<Student> ABOVE_75 = student -> student.percentage() > 75;
    private static final Comparator<Student> BY_TOTAL = Comparator.comparingInt(Student::totalMarks);

    public List<Student> above75(List<Student> students) {
        return students.stream().filter(ABOVE_75).toList();
    }

    public OptionalDouble averageMarks(List<Student> students) {
        return students.stream().flatMap(student -> student.marks().stream())
                .mapToDouble(Integer::doubleValue).average();
    }

    public Optional<Student> highestScoring(List<Student> students) {
        return students.stream().max(Comparator.comparingDouble(Student::percentage));
    }

    public Map<String, List<Student>> groupByDepartment(List<Student> students) {
        return students.stream().collect(Collectors.collectingAndThen(
                Collectors.groupingBy(Student::department, Collectors.toUnmodifiableList()),
                Map::copyOf));
    }

    public List<Student> sortByTotal(List<Student> students) {
        return students.stream().sorted(BY_TOTAL.reversed().thenComparingInt(Student::id)).toList();
    }

    public CompletableFuture<List<String>> generateDepartmentReports(List<Student> students) {
        List<Student> snapshot = List.copyOf(students);
        return CompletableFuture.supplyAsync(() -> groupByDepartment(snapshot).entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<Student> members = entry.getValue();
                    Student top = highestScoring(members).orElseThrow();
                    return "%s | students %d | average %.2f/100 | above 75%% %d | top %s (%.2f%%)"
                            .formatted(entry.getKey(), members.size(), averageMarks(members).orElseThrow(),
                                    above75(members).size(), top.name(), top.percentage());
                })
                .toList());
    }
}
