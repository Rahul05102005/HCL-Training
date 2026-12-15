package com.hcl.studentapi.service;

import com.hcl.studentapi.dto.StudentPatchRequest;
import com.hcl.studentapi.dto.StudentRequest;
import com.hcl.studentapi.dto.StudentResponse;
import com.hcl.studentapi.entity.Student;
import com.hcl.studentapi.exception.DuplicateEmailException;
import com.hcl.studentapi.exception.StudentNotFoundException;
import com.hcl.studentapi.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(StudentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return StudentResponse.from(getStudent(id));
    }

    public StudentResponse create(StudentRequest request) {
        ensureEmailIsAvailable(request.email(), null);
        Student student = new Student(request.name().trim(), request.email().trim(),
                request.department().trim(), request.age());
        return StudentResponse.from(studentRepository.save(student));
    }

    public StudentResponse replace(Long id, StudentRequest request) {
        Student student = getStudent(id);
        ensureEmailIsAvailable(request.email(), id);
        student.updateDetails(request.name().trim(), request.email().trim(),
                request.department().trim(), request.age());
        return StudentResponse.from(studentRepository.save(student));
    }

    public StudentResponse updateSelected(Long id, StudentPatchRequest request) {
        if (request.hasNoChanges()) {
            throw new IllegalArgumentException("Provide at least one field to update");
        }

        Student student = getStudent(id);
        String email = request.email() == null ? student.getEmail() : request.email().trim();
        if (request.email() != null) {
            ensureEmailIsAvailable(email, id);
        }
        student.updateDetails(
                request.name() == null ? student.getName() : request.name().trim(),
                email,
                request.department() == null ? student.getDepartment() : request.department().trim(),
                request.age() == null ? student.getAge() : request.age());
        return StudentResponse.from(studentRepository.save(student));
    }

    public void delete(Long id) {
        studentRepository.delete(getStudent(id));
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailIsAvailable(String email, Long currentStudentId) {
        boolean alreadyUsed = currentStudentId == null
                ? studentRepository.existsByEmailIgnoreCase(email.trim())
                : studentRepository.existsByEmailIgnoreCaseAndIdNot(email.trim(), currentStudentId);
        if (alreadyUsed) {
            throw new DuplicateEmailException(email);
        }
    }
}
