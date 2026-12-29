package com.hcl.assignment9.controller;

import com.hcl.assignment9.dto.StudentRequest;
import com.hcl.assignment9.dto.StudentResponse;
import com.hcl.assignment9.model.Student;
import com.hcl.assignment9.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StudentController.class);
    private final StudentService students;

    public StudentController(StudentService students) {
        this.students = students;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        LOGGER.debug("Create student request received");
        return StudentResponse.from(students.create(request));
    }

    @GetMapping
    public List<StudentResponse> findAll() {
        LOGGER.debug("List students request received");
        return students.findAll().stream().map(StudentResponse::from).toList();
    }

    @GetMapping("/{id}")
    public StudentResponse findById(@PathVariable long id) {
        LOGGER.debug("Get student request received id={}", id);
        return StudentResponse.from(students.findById(id));
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable long id, @Valid @RequestBody StudentRequest request) {
        LOGGER.debug("Update student request received id={}", id);
        return StudentResponse.from(students.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        LOGGER.debug("Delete student request received id={}", id);
        students.delete(id);
    }
}
