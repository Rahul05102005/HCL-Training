package com.hcl.domainservice.service;

import com.hcl.domainservice.config.AppProperties;
import org.springframework.stereotype.Service;

@Service
public class DomainService {
    private final AppProperties properties;

    public DomainService(AppProperties properties) {
        this.properties = properties;
    }

    public ApplicationInfo getApplicationInfo() {
        return new ApplicationInfo(properties.name(), properties.version(), properties.welcomeMessage());
    }

    public record ApplicationInfo(String name, String version, String welcomeMessage) {
    }
}
