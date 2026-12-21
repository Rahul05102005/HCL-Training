package com.hcl.day33.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.util.*;

@Entity
@Table(name="students")
@Getter
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(length=100,nullable=false)
    private String name;
    @ManyToMany
    @JoinTable(name="student_courses", joinColumns=@JoinColumn(name="student_id"),
            inverseJoinColumns=@JoinColumn(name="course_id"))
    private Set<Course> courses = new HashSet<>();

    public void enroll(Course course) {
        courses.add(course);
        course.getStudents().add(this);
    }
}
