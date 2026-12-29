package com.hcl.assignment9.dto;

import com.hcl.assignment9.model.Student;

public record StudentResponse(Long id, String name, String course) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.id(), student.name(), student.course());
    }
}
