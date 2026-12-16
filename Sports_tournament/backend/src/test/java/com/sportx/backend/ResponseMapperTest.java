package com.sportx.backend;

import com.sportx.backend.entity.PlayerEntity;
import com.sportx.backend.entity.SportEntity;
import com.sportx.backend.entity.StandingEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.entity.VenueEntity;
import com.sportx.backend.service.CatalogResponseMapper;
import com.sportx.backend.service.StandingResponseMapper;
import com.sportx.backend.service.TeamResponseMapper;
import com.sportx.backend.service.TournamentResponseMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResponseMapperTest {

    @Test
    void dedicatedMappersConvertEntitiesToDtosCleanly() {
        SportEntity sport = SportEntity.builder()
                .id(1L).name("Football").category("TEAM").minSquadSize(11).maxSquadSize(18).matchDurationMinutes(90)
                .build();
        VenueEntity venue = VenueEntity.builder()
                .id(2L).name("BIT Arena").location("Sathyamangalam").capacity(5000).status("AVAILABLE").facilities("Turf")
                .build();
        UserEntity organizer = UserEntity.builder().id(3L).fullName("Prof. Raja").build();
        TournamentEntity tournament = TournamentEntity.builder()
                .id(10L).name("Super Cup").sport(sport).organizer(organizer).format("ROUND_ROBIN")
                .startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(5)).status("UPCOMING")
                .minTeams(4).maxTeams(8)
                .build();
        TeamEntity team = TeamEntity.builder()
                .id(20L).name("BIT Thunderbolts").shortName("BIT").collegeName("BIT").tournament(tournament)
                .manager(organizer).registrationStatus("APPROVED")
                .build();
        PlayerEntity player = PlayerEntity.builder()
                .id(30L).team(team).fullName("Karthik").jerseyNumber(10).position("Forward")
                .studentRollNo("22CS101").contactEmail("k@bit.ac.in").isEligible(true).isCaptain(true)
                .build();
        StandingEntity standing = StandingEntity.builder()
                .id(40L).tournament(tournament).team(team).played(1).won(1).drawn(0).lost(0)
                .scoreFor(3).scoreAgainst(1).points(3)
                .build();
        standing.recordFormResult("W");

        var tourneyDto = new TournamentResponseMapper().toResponse(tournament, 4);
        assertEquals(4, tourneyDto.getCurrentTeamsCount());
        assertEquals("Football", tourneyDto.getSportName());

        var teamMapper = new TeamResponseMapper();
        assertFalse(teamMapper.toTeamResponse(team, 5).isSquadValid());
        assertTrue(teamMapper.toTeamResponse(team, 11).isSquadValid());
        assertEquals(10, teamMapper.toPlayerResponse(player).getJerseyNumber());

        var standingDto = new StandingResponseMapper().toResponse(standing, 1);
        assertEquals(2, standingDto.getGoalDifference());
        assertEquals("W", standingDto.getFormGuide());

        var catalogMapper = new CatalogResponseMapper();
        assertEquals("Football", catalogMapper.toSportResponse(sport).getName());
        assertEquals("BIT Arena", catalogMapper.toVenueResponse(venue).getName());
    }
}
