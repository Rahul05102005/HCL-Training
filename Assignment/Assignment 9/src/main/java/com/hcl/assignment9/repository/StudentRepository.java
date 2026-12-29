package com.hcl.assignment9.repository;

import com.hcl.assignment9.model.Student;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    Student save(Student student);

    List<Student> findAll();

    Optional<Student> findById(long id);

    boolean deleteById(long id);
}
