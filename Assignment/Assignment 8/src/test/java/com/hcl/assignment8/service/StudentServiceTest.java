package com.hcl.assignment8.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hcl.assignment8.domain.GradeResult;
import com.hcl.assignment8.entity.Student;
import com.hcl.assignment8.exception.StudentNotFoundException;
import com.hcl.assignment8.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradeCalculator gradeCalculator;

    @InjectMocks
    private StudentService studentService;

    @Test
    @DisplayName("Existing student is returned from the repository")
    void returnsExistingStudent() {
        Student student = new Student("Asha", 82, "B", true);
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student));

        assertEquals(student, studentService.findStudent(7L));
        verify(studentRepository).findById(7L);
    }

    @Test
    @DisplayName("Missing student produces a not found exception")
    void throwsWhenStudentDoesNotExist() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.findStudent(99L));
        verify(studentRepository).findById(99L);
    }

    @Test
    @DisplayName("New student is graded and saved through the repository")
    void gradesAndSavesNewStudent() {
        when(gradeCalculator.calculate(88)).thenReturn(new GradeResult(88, "B", true));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student saved = invocation.getArgument(0);
            saved.setId(12L);
            return saved;
        });

        Student saved = studentService.saveStudent("  Rahul  ", 88);

        assertEquals(12L, saved.getId());
        assertEquals("Rahul", saved.getName());
        assertEquals("B", saved.getGrade());
        assertEquals(true, saved.isPassed());
        verify(gradeCalculator).calculate(88);
        verify(studentRepository).save(any(Student.class));
    }
}
