package com.sportx.backend.dto.tournament;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload for creating a new sports tournament")
public class TournamentCreateRequest {

    @Schema(description = "Tournament display title", example = "Coimbatore Inter-Collegiate Cup 2026")
    @NotBlank(message = "Tournament name is required")
    @Size(max = 120, message = "Tournament name must not exceed 120 characters")
    private String name;

    @Schema(description = "Sport ID from the catalog", example = "1")
    @NotNull(message = "Sport ID is required")
    @Positive(message = "Sport ID must be positive")
    private Long sportId;

    @Schema(description = "Competition format: ROUND_ROBIN, KNOCKOUT, or HYBRID", example = "ROUND_ROBIN")
    @NotBlank(message = "Format is required (ROUND_ROBIN, KNOCKOUT, HYBRID)")
    @Size(max = 30, message = "Format must not exceed 30 characters")
    private String format;

    @Schema(description = "Tournament start date (today or future)", example = "2026-12-20")
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Tournament start date cannot be in the past")
    private LocalDate startDate;

    @Schema(description = "Tournament end date (today or future)", example = "2026-12-30")
    @NotNull(message = "End date is required")
    @FutureOrPresent(message = "Tournament end date cannot be in the past")
    private LocalDate endDate;

    @Schema(description = "Minimum teams required", example = "4")
    @Min(value = 2, message = "At least two teams are required")
    @Max(value = 256, message = "Minimum team count must not exceed 256")
    private Integer minTeams;

    @Schema(description = "Maximum teams allowed", example = "8")
    @Min(value = 2, message = "At least two teams are required")
    @Max(value = 256, message = "Maximum team count must not exceed 256")
    private Integer maxTeams;

    @Schema(description = "Rules and overview text", example = "Inter-engineering football championship.")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
}
