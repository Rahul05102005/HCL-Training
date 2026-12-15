package com.sportx.backend.dto.match;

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
public class ScoreEventRequest {

    @NotNull(message = "Team ID is required")
    @Positive(message = "Team ID must be positive")
    private Long teamId;

    @Positive(message = "Player ID must be positive")
    private Long playerId;

    @NotBlank(message = "Event type is required (e.g. GOAL, POINT, YELLOW_CARD, RED_CARD)")
    private String eventType;

    @PositiveOrZero(message = "Minute cannot be negative")
    private Integer minuteOccurred;

    @Size(max = 500, message = "Event details must not exceed 500 characters")
    private String extraInfo;
}
