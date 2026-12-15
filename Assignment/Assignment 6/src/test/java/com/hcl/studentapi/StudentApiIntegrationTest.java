package com.hcl.studentapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.studentapi.entity.Student;
import com.hcl.studentapi.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long studentId;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        Student student = studentRepository.save(
                new Student("Asha Menon", "asha.test@example.com", "Computer Science", 20));
        studentId = student.getId();
    }

    @Test
    void getsAllStudents() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Asha Menon"));
    }

    @Test
    void getsAnExistingStudent() throws Exception {
        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha.test@example.com"));
    }

    @Test
    void createsAStudent() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"Rohan Iyer\",\"email\":\"rohan.test@example.com\",\"department\":\"IT\",\"age\":21}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Rohan Iyer"));
    }

    @Test
    void replacesAllEditableFieldsWithPut() throws Exception {
        mockMvc.perform(put("/api/students/{id}", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"Asha M. Menon\",\"email\":\"asha.updated@example.com\",\"department\":\"IT\",\"age\":22}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha M. Menon"))
                .andExpect(jsonPath("$.age").value(22));
    }

    @Test
    void patchesOnlySuppliedFields() throws Exception {
        mockMvc.perform(patch("/api/students/{id}", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"department\":\"Information Technology\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Information Technology"))
                .andExpect(jsonPath("$.name").value("Asha Menon"))
                .andExpect(jsonPath("$.email").value("asha.test@example.com"))
                .andExpect(jsonPath("$.age").value(20));
    }

    @Test
    void deletesAStudent() throws Exception {
        mockMvc.perform(delete("/api/students/{id}", studentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsFieldMessagesForInvalidStudentData() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\" \",\"email\":\"wrong\",\"department\":\"\",\"age\":12}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.age").exists());
    }

    @Test
    void returnsNotFoundForUnknownStudentId() throws Exception {
        mockMvc.perform(get("/api/students/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with ID 99999 was not found"));
    }

    @Test
    void exposesOpenApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.0.1"))
                .andExpect(jsonPath("$.paths['/api/students'].get.responses.200").exists())
                .andExpect(jsonPath("$.paths['/api/students'].post.responses.201").exists())
                .andExpect(jsonPath("$.paths['/api/students'].post.responses.400").exists())
                .andExpect(jsonPath("$.paths['/api/students'].post.responses.409").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].get.responses.404").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].patch.responses.400").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].delete.responses.204").exists());
    }

    private String json(String value) throws Exception {
        return objectMapper.readTree(value).toString();
    }
}
