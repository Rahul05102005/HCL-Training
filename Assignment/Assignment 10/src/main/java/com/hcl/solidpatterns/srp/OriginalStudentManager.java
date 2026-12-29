package com.hcl.solidpatterns.srp;
import java.util.ArrayList;
import java.util.List;
/** Deliberately combines validation, storage, and email to illustrate an SRP violation. */
public class OriginalStudentManager {
    private final List<Student> students = new ArrayList<>();
    public void register(Student student) {
        if (student == null || student.id() == null || student.id().isBlank() || student.name() == null || student.name().isBlank() || student.email() == null || !student.email().contains("@")) throw new IllegalArgumentException("Student details are invalid");
        students.add(student);
        System.out.println("Email sent to " + student.email());
    }
    public int count() { return students.size(); }
}
