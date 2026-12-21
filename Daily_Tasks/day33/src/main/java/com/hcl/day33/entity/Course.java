package com.hcl.day33.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.util.*;

@Entity
@Table(name="courses")
@Getter
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(length=100,nullable=false)
    private String name;
    @ManyToMany(mappedBy="courses")
    private Set<Student> students = new HashSet<>();

}
