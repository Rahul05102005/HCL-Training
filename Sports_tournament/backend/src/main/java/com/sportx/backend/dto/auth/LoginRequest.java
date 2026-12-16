package com.sportx.backend.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Login request credentials")
public class LoginRequest {

    @Schema(description = "Username or email address", example = "admin")
    @NotBlank(message = "Username or email is required")
    private String username;

    @Schema(description = "Account password", example = "password123")
    @NotBlank(message = "Password is required")
    private String password;
}
