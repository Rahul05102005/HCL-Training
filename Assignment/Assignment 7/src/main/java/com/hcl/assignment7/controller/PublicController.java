package com.hcl.assignment7.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/public")
public class PublicController {
    @GetMapping("/hello") public Map<String, String> hello() { return Map.of("message", "Hello! This endpoint is public."); }
}
