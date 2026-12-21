package com.hcl.books;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AccountController {
    private final RegistrationService registration;
    private final UserRepository users;

    public record Registration(@Pattern(regexp="[a-zA-Z0-9_]{3,50}") @NotBlank String username,
                               @NotBlank @Size(min=10,max=64) String password) {}

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,String> register(@Valid @RequestBody Registration body) {
        registration.register(body.username(), body.password());
        return Map.of("username",body.username(),"role","USER");
    }

    @GetMapping("/auth/me")
    public Map<String,String> profile(java.security.Principal user) {
        return Map.of("username",user.getName());
    }

    @GetMapping("/admin/accounts/count")
    @PreAuthorize("hasRole('ADMIN')")
    public long count() { return users.count(); }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    ProblemDetail duplicate() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Username taken");
    }
}
