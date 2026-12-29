package com.hcl.assignment9;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Assignment9Application {
    private static final Logger LOGGER = LoggerFactory.getLogger(Assignment9Application.class);

    public static void main(String[] args) {
        SpringApplication.run(Assignment9Application.class, args);
        LOGGER.info("Student Management API started");
    }
}
