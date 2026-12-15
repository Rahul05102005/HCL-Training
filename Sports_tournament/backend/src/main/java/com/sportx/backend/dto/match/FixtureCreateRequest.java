package com.sportx.backend.dto.match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FixtureCreateRequest {

    @NotNull(message = "Tournament ID is required")
    @Positive(message = "Tournament ID must be positive")
    private Long tournamentId;

    @NotNull(message = "Home team ID is required")
    @Positive(message = "Home team ID must be positive")
    private Long homeTeamId;

    @NotNull(message = "Away team ID is required")
    @Positive(message = "Away team ID must be positive")
    private Long awayTeamId;

    @Positive(message = "Venue ID must be positive")
    private Long venueId;

    @Positive(message = "Referee ID must be positive")
    private Long refereeId;

    @NotNull(message = "Scheduled time is required")
    @FutureOrPresent(message = "Fixture time must be in the future")
    private LocalDateTime scheduledTime;

    @Size(max = 50, message = "Round name must not exceed 50 characters")

    private String roundName;
}
