package com.sportx.backend.service;

import com.sportx.backend.dto.tournament.TournamentResponseDto;
import com.sportx.backend.entity.TournamentEntity;
import org.springframework.stereotype.Component;

/** Maps tournament JPA entities into public tournament API response DTOs. */
@Component
public class TournamentResponseMapper {

    public TournamentResponseDto toResponse(TournamentEntity tournament, long currentTeamsCount) {
        return TournamentResponseDto.builder()
                .id(tournament.getId())
                .name(tournament.getName())
                .sportId(tournament.getSport().getId())
                .sportName(tournament.getSport().getName())
                .organizerId(tournament.getOrganizer().getId())
                .organizerName(tournament.getOrganizer().getFullName())
                .format(tournament.getFormat())
                .startDate(tournament.getStartDate())
                .endDate(tournament.getEndDate())
                .status(tournament.getStatus())
                .minTeams(tournament.getMinTeams())
                .maxTeams(tournament.getMaxTeams())
                .currentTeamsCount(Math.toIntExact(currentTeamsCount))
                .description(tournament.getDescription())
                .createdAt(tournament.getCreatedAt())
                .build();
    }
}
