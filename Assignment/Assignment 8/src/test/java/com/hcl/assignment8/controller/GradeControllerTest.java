package com.hcl.assignment8.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hcl.assignment8.domain.GradeResult;
import com.hcl.assignment8.entity.Student;
import com.hcl.assignment8.exception.ApiExceptionHandler;
import com.hcl.assignment8.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GradeController.class)
@Import(ApiExceptionHandler.class)
class GradeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Test
    @DisplayName("Valid grade request returns grade details")
    void returnsGradeForValidMarks() throws Exception {
        when(studentService.calculateGrade(90)).thenReturn(new GradeResult(90, "A", true));

        mockMvc.perform(get("/api/grades/90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(90))
                .andExpect(jsonPath("$.grade").value("A"))
                .andExpect(jsonPath("$.passed").value(true));
        verify(studentService).calculateGrade(90);
    }

    @Test
    @DisplayName("Invalid grade request returns a bad request response")
    void returnsBadRequestForInvalidMarks() throws Exception {
        when(studentService.calculateGrade(anyInt())).thenThrow(new IllegalArgumentException("Marks must be between 0 and 100"));

        mockMvc.perform(get("/api/grades/101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Marks must be between 0 and 100"));
    }

    @Test
    @DisplayName("Student request validation rejects marks above one hundred")
    void rejectsInvalidStudentRequest() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mina\",\"marks\":101}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @DisplayName("Valid student request creates and returns a student")
    void createsStudent() throws Exception {
        Student student = new Student("Mina", 78, "B", true);
        student.setId(4L);
        when(studentService.saveStudent(eq("Mina"), eq(78))).thenReturn(student);

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mina\",\"marks\":78}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Mina"))
                .andExpect(jsonPath("$.grade").value("B"));
        verify(studentService).saveStudent("Mina", 78);
    }
}
