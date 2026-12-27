package com.hcl.assignment8.controller;

import com.hcl.assignment8.domain.GradeResult;
import com.hcl.assignment8.dto.StudentRequest;
import com.hcl.assignment8.dto.StudentResponse;
import com.hcl.assignment8.entity.Student;
import com.hcl.assignment8.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GradeController {
    private final StudentService studentService;

    public GradeController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/grades/{marks}")
    public GradeResult calculateGrade(@PathVariable int marks) {
        return studentService.calculateGrade(marks);
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse createStudent(@Valid @RequestBody StudentRequest request) {
        Student student = studentService.saveStudent(request.name(), request.marks());
        return StudentResponse.from(student);
    }
}
