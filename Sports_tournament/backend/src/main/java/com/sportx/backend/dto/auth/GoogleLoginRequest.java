package com.sportx.backend.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleLoginRequest {

    @Email(message = "Valid email is required")
    private String email;

    private String name;

    private String googleId;

    private String avatarUrl;

    @NotBlank(message = "Google ID token is required")
    private String credential;

    private String idToken;
}
