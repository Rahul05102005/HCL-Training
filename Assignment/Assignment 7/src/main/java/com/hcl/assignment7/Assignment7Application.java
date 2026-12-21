package com.hcl.assignment7;

import com.hcl.assignment7.entity.AppUser;
import com.hcl.assignment7.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Assignment7Application {
    public static void main(String[] args) { SpringApplication.run(Assignment7Application.class, args); }

    @Bean
    CommandLineRunner seedDemoUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByUsername("admin.demo")) users.save(new AppUser("admin.demo", encoder.encode("Admin@123"), "ADMIN"));
            if (!users.existsByUsername("student.demo")) users.save(new AppUser("student.demo", encoder.encode("Student@123"), "STUDENT"));
        };
    }
}
