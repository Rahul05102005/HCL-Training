package com.hcl.assignment8.service;

import com.hcl.assignment8.domain.GradeResult;
import com.hcl.assignment8.entity.Student;
import com.hcl.assignment8.exception.StudentNotFoundException;
import com.hcl.assignment8.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository students;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository students, GradeCalculator gradeCalculator) {
        this.students = students;
        this.gradeCalculator = gradeCalculator;
    }

    public GradeResult calculateGrade(int marks) {
        return gradeCalculator.calculate(marks);
    }

    public Student saveStudent(String name, int marks) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        GradeResult result = gradeCalculator.calculate(marks);
        return students.save(new Student(name.trim(), result.marks(), result.grade(), result.passed()));
    }

    public Student findStudent(long id) {
        return students.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }
}
