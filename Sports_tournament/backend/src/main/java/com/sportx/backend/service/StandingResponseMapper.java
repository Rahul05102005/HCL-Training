package com.sportx.backend.service;

import com.sportx.backend.dto.standing.StandingResponseDto;
import com.sportx.backend.entity.StandingEntity;
import org.springframework.stereotype.Component;

/** Maps ranked standing entities into leaderboard response DTOs. */
@Component
public class StandingResponseMapper {

    public StandingResponseDto toResponse(StandingEntity standing, int rank) {
        return StandingResponseDto.builder()
                .id(standing.getId())
                .tournamentId(standing.getTournament().getId())
                .teamId(standing.getTeam().getId())
                .teamName(standing.getTeam().getName())
                .shortName(standing.getTeam().getShortName())
                .collegeName(standing.getTeam().getCollegeName())
                .played(standing.getPlayed())
                .won(standing.getWon())
                .drawn(standing.getDrawn())
                .lost(standing.getLost())
                .scoreFor(standing.getScoreFor())
                .scoreAgainst(standing.getScoreAgainst())
                .goalDifference(standing.getGoalDifference())
                .points(standing.getPoints())
                .formGuide(standing.getRecentFormGuide())
                .rank(rank)
                .build();
    }
}
