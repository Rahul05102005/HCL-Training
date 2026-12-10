import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentManagement {
    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        if (findById(student.id()).isPresent()) {
            throw new IllegalArgumentException("Duplicate student ID " + student.id());
        }
        students.add(student);
    }

    public List<Student> getStudents() {
        return List.copyOf(students);
    }

    public void displayStudents() {
        students.forEach(System.out::println);
    }

    public Optional<Student> findById(int id) {
        return students.stream().filter(student -> student.id() == id).findFirst();
    }
}
