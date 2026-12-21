package com.hcl.day38;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan("com.hcl.books")
@EnableJpaRepositories("com.hcl.books")
@SpringBootApplication(scanBasePackages = {"com.hcl.books", "com.hcl.day38"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
