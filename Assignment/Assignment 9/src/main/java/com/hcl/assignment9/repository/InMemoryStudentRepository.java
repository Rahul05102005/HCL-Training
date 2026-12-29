package com.hcl.assignment9.repository;

import com.hcl.assignment9.model.Student;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryStudentRepository implements StudentRepository {
    private final ConcurrentMap<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Student save(Student student) {
        long id = student.id() == null ? nextId.getAndIncrement() : student.id();
        Student saved = new Student(id, student.name(), student.course());
        students.put(id, saved);
        return saved;
    }

    @Override
    public List<Student> findAll() {
        return students.values().stream().sorted(Comparator.comparing(Student::id)).toList();
    }

    @Override
    public Optional<Student> findById(long id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public boolean deleteById(long id) {
        return students.remove(id) != null;
    }
}
