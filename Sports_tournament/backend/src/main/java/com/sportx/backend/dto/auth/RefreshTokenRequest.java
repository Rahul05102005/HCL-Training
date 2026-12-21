package com.sportx.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token is required")
    @io.swagger.v3.oas.annotations.media.Schema(description = "Single-use value returned by login or refresh", example = "paste-current-refresh-value")
    private String refreshToken;
}
