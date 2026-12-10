import java.util.List;

public record Student(int id, String name, String department, List<Integer> marks) {
    public Student {
        marks = List.copyOf(marks);
        if (marks.isEmpty() || marks.stream().anyMatch(mark -> mark < 0 || mark > 100)) {
            throw new IllegalArgumentException("Provide at least one mark, each between 0 and 100.");
        }
    }

    public int totalMarks() {
        return marks.stream().mapToInt(Integer::intValue).sum();
    }

    public double percentage() {
        return (double) totalMarks() / marks.size();
    }

    @Override
    public String toString() {
        return "%d | %s | %s | %s | total %d | %.2f%%"
                .formatted(id, name, department, marks, totalMarks(), percentage());
    }
}
