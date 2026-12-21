package com.hcl.day33.repository;

import com.hcl.day33.entity.Course;
import org.springframework.data.jpa.repository.*;

public interface CourseRepository extends JpaRepository<Course, Long> {}
