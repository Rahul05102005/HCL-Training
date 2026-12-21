package com.sportx.backend.controller;

import com.sportx.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final AuthService authService;

    public record RoleRequest(@NotBlank String role) {}

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign user role", description = "Admin only. Supply a role name such as ROLE_TEAM_MANAGER.")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        authService.changeRole(id, request.role());
    }
}
