package com.hcl.domainservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DomainServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DomainServiceApplication.class, args);
    }
}
