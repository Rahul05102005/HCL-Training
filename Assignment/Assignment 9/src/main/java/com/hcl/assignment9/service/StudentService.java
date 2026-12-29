package com.hcl.assignment9.service;

import com.hcl.assignment9.dto.StudentRequest;
import com.hcl.assignment9.exception.StudentNotFoundException;
import com.hcl.assignment9.model.Student;
import com.hcl.assignment9.repository.StudentRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public Student create(StudentRequest request) {
        Student saved = students.save(new Student(null, request.name().trim(), request.course().trim()));
        LOGGER.info("Student created id={}", saved.id());
        return saved;
    }

    public List<Student> findAll() {
        List<Student> result = students.findAll();
        LOGGER.debug("Student list retrieved count={}", result.size());
        return result;
    }

    public Student findById(long id) {
        LOGGER.trace("Looking up student record");
        return students.findById(id).orElseThrow(() -> {
            LOGGER.warn("Student not found id={}", id);
            return new StudentNotFoundException(id);
        });
    }

    public Student update(long id, StudentRequest request) {
        findById(id);
        Student updated = students.save(new Student(id, request.name().trim(), request.course().trim()));
        LOGGER.info("Student updated id={}", id);
        return updated;
    }

    public void delete(long id) {
        if (!students.deleteById(id)) {
            LOGGER.warn("Student not found for deletion id={}", id);
            throw new StudentNotFoundException(id);
        }
        LOGGER.info("Student deleted id={}", id);
    }
}
