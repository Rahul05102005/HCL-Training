package com.sportx.backend.dto.team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamCreateRequest {

    @NotBlank(message = "Team name is required")
    @Size(max = 120, message = "Team name must not exceed 120 characters")
    private String name;

    @Size(max = 20, message = "Short name must not exceed 20 characters")
    private String shortName;

    @NotBlank(message = "College name is required")
    @Size(max = 150, message = "College name must not exceed 150 characters")
    private String collegeName;

    @NotNull(message = "Tournament ID is required")
    @Positive(message = "Tournament ID must be positive")
    private Long tournamentId;

    @Size(max = 500, message = "Logo URL must not exceed 500 characters")
    private String logoUrl;
}
