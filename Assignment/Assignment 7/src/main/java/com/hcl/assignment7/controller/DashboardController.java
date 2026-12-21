package com.hcl.assignment7.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class DashboardController {
    @GetMapping("/student/dashboard") public Map<String, String> student(Authentication user) {
        return Map.of("message", "Welcome to the student dashboard", "username", user.getName(), "role", "STUDENT");
    }
    @GetMapping("/admin/dashboard") public Map<String, String> admin(Authentication user) {
        return Map.of("message", "Welcome to the admin dashboard", "username", user.getName(), "role", "ADMIN");
    }
}
