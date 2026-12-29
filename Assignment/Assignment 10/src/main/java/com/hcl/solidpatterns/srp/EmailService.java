package com.hcl.solidpatterns.srp;
public class EmailService {
    public String sendWelcomeEmail(Student student) { return "Welcome email sent to " + student.email(); }
}
