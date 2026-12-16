package com.sportx.backend.dto.match;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload for scheduling a conflict-checked match fixture")
public class FixtureCreateRequest {

    @Schema(description = "Tournament ID", example = "1")
    @NotNull(message = "Tournament ID is required")
    @Positive(message = "Tournament ID must be positive")
    private Long tournamentId;

    @Schema(description = "Home team ID", example = "1")
    @NotNull(message = "Home team ID is required")
    @Positive(message = "Home team ID must be positive")
    private Long homeTeamId;

    @Schema(description = "Away team ID", example = "2")
    @NotNull(message = "Away team ID is required")
    @Positive(message = "Away team ID must be positive")
    private Long awayTeamId;

    @Schema(description = "Optional venue ID (checked for 2-hour booking buffer)", example = "1")
    @Positive(message = "Venue ID must be positive")
    private Long venueId;

    @Schema(description = "Optional referee user ID (checked for ROLE_REFEREE and 2-hour buffer)", example = "3")
    @Positive(message = "Referee ID must be positive")
    private Long refereeId;

    @Schema(description = "Kickoff date and time within tournament dates", example = "2026-12-22T16:00:00")
    @NotNull(message = "Scheduled time is required")
    @FutureOrPresent(message = "Fixture time must be in the future")
    private LocalDateTime scheduledTime;

    @Schema(description = "Round or stage label", example = "Round 2")
    @Size(max = 50, message = "Round name must not exceed 50 characters")
    private String roundName;
}
