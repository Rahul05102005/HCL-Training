package com.hcl.domainservice.controller;

import com.hcl.domainservice.service.DomainService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HomeController {
    private final DomainService domainService;

    public HomeController(DomainService domainService) {
        this.domainService = domainService;
    }

    @GetMapping("/info")
    public DomainService.ApplicationInfo info() {
        return domainService.getApplicationInfo();
    }
}
