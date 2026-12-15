package com.hcl.studentapi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(nullable = false)
    private Integer age;

    protected Student() {
        // JPA requires a no-argument constructor.
    }

    public Student(String name, String email, String department, Integer age) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.age = age;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Integer getAge() { return age; }

    public void updateDetails(String name, String email, String department, Integer age) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.age = age;
    }
}
