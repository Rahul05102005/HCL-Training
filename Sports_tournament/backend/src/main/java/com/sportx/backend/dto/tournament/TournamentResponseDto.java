package com.sportx.backend.dto.tournament;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Tournament details returned by the API")
public class TournamentResponseDto {
    @Schema(description = "Tournament ID", example = "1")
    private Long id;
    @Schema(description = "Tournament name", example = "Tamil Nadu Inter-Engineering Super Cup 2026")
    private String name;
    @Schema(description = "Sport ID", example = "1")
    private Long sportId;
    @Schema(description = "Sport display name", example = "Football")
    private String sportName;
    @Schema(description = "Organizer user ID", example = "2")
    private Long organizerId;
    @Schema(description = "Organizer full name", example = "Prof. K. Rajasekaran")
    private String organizerName;
    @Schema(description = "Tournament format", example = "ROUND_ROBIN")
    private String format;
    @Schema(description = "Start date")
    private LocalDate startDate;
    @Schema(description = "End date")
    private LocalDate endDate;
    @Schema(description = "Tournament status", example = "ONGOING")
    private String status;
    @Schema(description = "Minimum teams required", example = "4")
    private Integer minTeams;
    @Schema(description = "Maximum teams allowed", example = "8")
    private Integer maxTeams;
    @Schema(description = "Currently enrolled teams count", example = "4")
    private Integer currentTeamsCount;
    @Schema(description = "Tournament summary")
    private String description;
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
}
