package com.sportx.backend.service;

import com.sportx.backend.dto.team.PlayerResponseDto;
import com.sportx.backend.dto.team.TeamResponseDto;
import com.sportx.backend.entity.PlayerEntity;
import com.sportx.backend.entity.TeamEntity;
import org.springframework.stereotype.Component;

/** Maps team and player entities into API response DTOs. */
@Component
public class TeamResponseMapper {

    public TeamResponseDto toTeamResponse(TeamEntity team, long playerCount) {
        int minSquad = team.getTournament().getSport().getMinSquadSize();
        boolean squadValid = playerCount >= minSquad;

        return TeamResponseDto.builder()
                .id(team.getId())
                .name(team.getName())
                .shortName(team.getShortName())
                .collegeName(team.getCollegeName())
                .tournamentId(team.getTournament().getId())
                .tournamentName(team.getTournament().getName())
                .managerId(team.getManager() != null ? team.getManager().getId() : null)
                .managerName(team.getManager() != null ? team.getManager().getFullName() : null)
                .logoUrl(team.getLogoUrl())
                .registrationStatus(team.getRegistrationStatus())
                .playerCount(Math.toIntExact(playerCount))
                .squadValid(squadValid)
                .build();
    }

    public PlayerResponseDto toPlayerResponse(PlayerEntity player) {
        return PlayerResponseDto.builder()
                .id(player.getId())
                .teamId(player.getTeam().getId())
                .teamName(player.getTeam().getName())
                .fullName(player.getFullName())
                .jerseyNumber(player.getJerseyNumber())
                .position(player.getPosition())
                .studentRollNo(player.getStudentRollNo())
                .contactEmail(player.getContactEmail())
                .isEligible(player.getIsEligible())
                .isCaptain(player.getIsCaptain())
                .build();
    }
}
