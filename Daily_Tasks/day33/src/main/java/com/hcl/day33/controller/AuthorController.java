package com.hcl.day33.controller;

import com.hcl.day33.dto.*;
import com.hcl.day33.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorService service;

    @GetMapping
    public List<AuthorResponse> list(@RequestParam(defaultValue="false") boolean lazyDemo) {
        return service.list(lazyDemo);
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest body) { return service.create(body); }
}
