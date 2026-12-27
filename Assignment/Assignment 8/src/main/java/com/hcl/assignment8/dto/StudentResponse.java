package com.hcl.assignment8.dto;

import com.hcl.assignment8.entity.Student;

public record StudentResponse(Long id, String name, int marks, String grade, boolean passed) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getMarks(),
                student.getGrade(), student.isPassed());
    }
}
