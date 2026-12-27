package com.hcl.assignment8.repository;

import com.hcl.assignment8.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
