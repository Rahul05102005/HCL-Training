package com.hcl.solidpatterns.srp;
public class StudentService {
    private final StudentValidator validator;
    private final StudentRepository repository;
    private final EmailService emailService;
    public StudentService(StudentValidator validator, StudentRepository repository, EmailService emailService) {
        this.validator = validator; this.repository = repository; this.emailService = emailService;
    }
    public String register(Student student) {
        validator.validate(student); repository.save(student); return emailService.sendWelcomeEmail(student);
    }
}
