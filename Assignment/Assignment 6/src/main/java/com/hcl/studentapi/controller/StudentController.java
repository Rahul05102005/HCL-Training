package com.hcl.studentapi.controller;

import com.hcl.studentapi.dto.StudentPatchRequest;
import com.hcl.studentapi.dto.StudentRequest;
import com.hcl.studentapi.dto.StudentResponse;
import com.hcl.studentapi.service.StudentService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Create, view, update, and delete student records")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "Get all students", description = "Returns every student record.")
    @ApiResponse(responseCode = "200", description = "Student list returned")
    public List<StudentResponse> getAllStudents() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student", description = "Returns one student by ID, or 404 if it does not exist.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student returned"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found")
    })
    public StudentResponse getStudent(
            @Parameter(description = "Student ID", example = "1") @PathVariable Long id) {
        return studentService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a student", description = "Validates and saves a new student. Email addresses must be unique.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Email address is already in use")
    })
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.create(request);
        return ResponseEntity.created(URI.create("/api/students/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a student", description = "Updates all editable fields for the student.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found"),
            @ApiResponse(responseCode = "409", description = "Email address is already in use")
    })
    public StudentResponse replaceStudent(@PathVariable Long id,
                                          @Valid @RequestBody StudentRequest request) {
        return studentService.replace(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update selected student fields", description = "Changes only the non-null fields supplied in the request. Other values remain unchanged.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Selected student fields updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed or no fields were supplied"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found"),
            @ApiResponse(responseCode = "409", description = "Email address is already in use")
    })
    public StudentResponse patchStudent(@PathVariable Long id,
                                        @Valid @RequestBody StudentPatchRequest request) {
        return studentService.updateSelected(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student", description = "Deletes a student and returns 204 when successful.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student ID was not found")
    })
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
