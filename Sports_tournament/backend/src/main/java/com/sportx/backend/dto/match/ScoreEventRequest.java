package com.sportx.backend.dto.match;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Live match event such as a goal, point, or disciplinary card")
public class ScoreEventRequest {

    @Schema(description = "Scoring or penalized team ID", example = "1")
    @NotNull(message = "Team ID is required")
    @Positive(message = "Team ID must be positive")
    private Long teamId;

    @Schema(description = "Optional player ID associated with the event", example = "1")
    @Positive(message = "Player ID must be positive")
    private Long playerId;

    @Schema(description = "Event type (e.g. GOAL, POINT, YELLOW_CARD, RED_CARD)", example = "GOAL")
    @NotBlank(message = "Event type is required (e.g. GOAL, POINT, YELLOW_CARD, RED_CARD)")
    @Size(max = 50, message = "Event type must not exceed 50 characters")
    private String eventType;

    @Schema(description = "Match minute when the event occurred", example = "67")
    @PositiveOrZero(message = "Minute cannot be negative")
    private Integer minuteOccurred;

    @Schema(description = "Optional commentary note", example = "Top-corner strike from outside the box")
    @Size(max = 255, message = "Event details must not exceed 255 characters")
    private String extraInfo;
}
