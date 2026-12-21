package com.hcl.day33.repository;

import com.hcl.day33.entity.Student;
import org.springframework.data.jpa.repository.*;

public interface StudentRepository extends JpaRepository<Student, Long> {}
