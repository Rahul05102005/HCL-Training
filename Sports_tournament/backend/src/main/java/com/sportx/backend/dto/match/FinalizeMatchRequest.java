package com.sportx.backend.dto.match;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload to lock final scores and update tournament standings")
public class FinalizeMatchRequest {

    @Schema(description = "Final home team score", example = "2")
    @NotNull(message = "Home score is required")
    @PositiveOrZero(message = "Home score cannot be negative")
    private Integer homeScore;

    @Schema(description = "Final away team score", example = "1")
    @NotNull(message = "Away score is required")
    @PositiveOrZero(message = "Away score cannot be negative")
    private Integer awayScore;

    @Schema(description = "Official referee notes", example = "Match completed cleanly with no disciplinary incidents.")
    @Size(max = 255, message = "Notes must not exceed 255 characters")
    private String notes;
}
