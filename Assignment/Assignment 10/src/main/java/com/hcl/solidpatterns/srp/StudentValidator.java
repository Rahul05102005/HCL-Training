package com.hcl.solidpatterns.srp;
public class StudentValidator {
    public void validate(Student student) {
        if (student == null || student.id() == null || student.id().isBlank() || student.name() == null || student.name().isBlank() || student.email() == null || !student.email().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("Student details are invalid");
    }
}
