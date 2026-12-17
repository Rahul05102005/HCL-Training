package com.sportx.backend.dto.tournament;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
@Schema(description = "Tournament details returned by the API")
public record TournamentResponseDto(
    @Schema(description = "Tournament ID", example = "1")
    Long id,
    @Schema(description = "Tournament name", example = "Tamil Nadu Inter-Engineering Super Cup 2026")
    String name,
    @Schema(description = "Sport ID", example = "1")
    Long sportId,
    @Schema(description = "Sport display name", example = "Football")
    String sportName,
    @Schema(description = "Organizer user ID", example = "2")
    Long organizerId,
    @Schema(description = "Organizer full name", example = "Prof. K. Rajasekaran")
    String organizerName,
    @Schema(description = "Tournament format", example = "ROUND_ROBIN")
    String format,
    @Schema(description = "Start date")
    LocalDate startDate,
    @Schema(description = "End date")
    LocalDate endDate,
    @Schema(description = "Tournament status", example = "ONGOING")
    String status,
    @Schema(description = "Minimum teams required", example = "4")
    Integer minTeams,
    @Schema(description = "Maximum teams allowed", example = "8")
    Integer maxTeams,
    @Schema(description = "Currently enrolled teams count", example = "4")
    Integer currentTeamsCount,
    @Schema(description = "Tournament summary")
    String description,
    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt
) {
}
