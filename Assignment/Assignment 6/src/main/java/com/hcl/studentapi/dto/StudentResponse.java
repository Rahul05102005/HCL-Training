package com.hcl.studentapi.dto;

import com.hcl.studentapi.entity.Student;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student details returned by the API")
public record StudentResponse(Long id, String name, String email, String department, Integer age) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(),
                student.getDepartment(), student.getAge());
    }
}
