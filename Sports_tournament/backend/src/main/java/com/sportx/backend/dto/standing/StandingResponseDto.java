package com.sportx.backend.dto.standing;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Ranked team standing row for a tournament")
public class StandingResponseDto {
    @Schema(description = "Standing row ID", example = "1")
    private Long id;
    @Schema(description = "Tournament ID", example = "1")
    private Long tournamentId;
    @Schema(description = "Team ID", example = "1")
    private Long teamId;
    @Schema(description = "Team name", example = "BIT Thunderbolts")
    private String teamName;
    @Schema(description = "Short code", example = "BIT")
    private String shortName;
    @Schema(description = "College name", example = "Bannari Amman Institute of Technology")
    private String collegeName;
    @Schema(description = "Matches played", example = "1")
    private int played;
    @Schema(description = "Matches won", example = "1")
    private int won;
    @Schema(description = "Matches drawn", example = "0")
    private int drawn;
    @Schema(description = "Matches lost", example = "0")
    private int lost;
    @Schema(description = "Goals or points scored", example = "2")
    private int scoreFor;
    @Schema(description = "Goals or points conceded", example = "1")
    private int scoreAgainst;
    @Schema(description = "Goal or score difference", example = "1")
    private int goalDifference;
    @Schema(description = "Total ranking points", example = "3")
    private int points;
    @Schema(description = "Recent up-to-5 match form sequence", example = "W")
    private String formGuide;
    @Schema(description = "Calculated rank", example = "1")
    private int rank;
}
