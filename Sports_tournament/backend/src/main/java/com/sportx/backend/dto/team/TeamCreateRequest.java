package com.sportx.backend.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload to register a team into a tournament")
public class TeamCreateRequest {

    @Schema(description = "Official team name", example = "GCT Titans")
    @NotBlank(message = "Team name is required")
    @Size(max = 100, message = "Team name must not exceed 100 characters")
    private String name;

    @Schema(description = "Short team abbreviation", example = "GCT")
    @Size(max = 10, message = "Short name must not exceed 10 characters")
    private String shortName;

    @Schema(description = "Represented college or institution", example = "Government College of Technology")
    @NotBlank(message = "College name is required")
    @Size(max = 150, message = "College name must not exceed 150 characters")
    private String collegeName;

    @Schema(description = "Target tournament ID", example = "1")
    @NotNull(message = "Tournament ID is required")
    @Positive(message = "Tournament ID must be positive")
    private Long tournamentId;

    @Schema(description = "Optional team crest image URL")
    @Size(max = 255, message = "Logo URL must not exceed 255 characters")
    @Size(max = 255)
    @jakarta.validation.constraints.Pattern(regexp = "^https?://[^ ]+$|^$", message = "Use an HTTP or HTTPS logo URL")
    private String logoUrl;
}
