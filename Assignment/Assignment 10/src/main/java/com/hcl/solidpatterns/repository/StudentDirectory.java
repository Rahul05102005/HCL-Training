package com.hcl.solidpatterns.repository;
import com.hcl.solidpatterns.srp.Student;
import com.hcl.solidpatterns.srp.StudentRepository;
/** Business-facing example that depends on the storage abstraction. */
public class StudentDirectory {
    private final StudentRepository repository;
    public StudentDirectory(StudentRepository repository) { this.repository = repository; }
    public Student register(Student student) { repository.save(student); return student; }
}
