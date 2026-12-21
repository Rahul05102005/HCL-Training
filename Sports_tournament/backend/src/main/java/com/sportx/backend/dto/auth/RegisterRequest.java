package com.sportx.backend.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "New account registration payload")
public class RegisterRequest {

    @Schema(description = "Unique login username", example = "coach_arun")
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @Schema(description = "Unique email address", example = "coach.arun@college.edu")
    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Schema(description = "Password (minimum 6 characters)", example = "securePass123")
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Schema(description = "Display full name", example = "Coach Arunkumar")
    @NotBlank(message = "Full name is required")
    @Size(max = 120, message = "Full name must not exceed 120 characters")
    private String fullName;

    @Schema(description = "Contact phone number", example = "+91 94444 11223")
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    @Schema(description = "Requested account role (ROLE_ORGANIZER, ROLE_REFEREE, ROLE_TEAM_MANAGER, ROLE_VIEWER or ROLE_PLAYER)", example = "ROLE_ORGANIZER")
    private String role;
}
