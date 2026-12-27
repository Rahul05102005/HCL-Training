package com.sportx.backend;

import com.sportx.backend.dto.standing.StandingResponseDto;
import com.sportx.backend.entity.StandingEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.repository.StandingRepository;
import com.sportx.backend.service.StandingResponseMapper;
import com.sportx.backend.service.StandingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StandingServiceTest {

    @Mock
    private StandingRepository standingRepository;

    private StandingService standingService;

    private TournamentEntity tournament;
    private TeamEntity homeTeam;
    private TeamEntity awayTeam;

    @BeforeEach
    void setUp() {
        standingService = new StandingService(standingRepository, new StandingResponseMapper());
        tournament = TournamentEntity.builder().id(1L).name("Super Cup").build();
        homeTeam = TeamEntity.builder().id(10L).name("BIT Thunderbolts").shortName("BIT").collegeName("BIT").tournament(tournament).build();
        awayTeam = TeamEntity.builder().id(20L).name("CIT Spartans").shortName("CIT").collegeName("CIT").tournament(tournament).build();
    }

    @Test
    void recordMatchResultHandlesHomeWinAwayWinAndDrawCorrectly() {
        StandingEntity home = emptyStanding(homeTeam);
        StandingEntity away = emptyStanding(awayTeam);
        when(standingRepository.findByTournamentIdAndTeamId(1L, 10L)).thenReturn(Optional.of(home));
        when(standingRepository.findByTournamentIdAndTeamId(1L, 20L)).thenReturn(Optional.of(away));

        // 1) Home win: +3 points home, 0 away
        standingService.recordMatchResult(tournament, homeTeam, awayTeam, 2, 1);
        assertEquals(3, home.getPoints());
        assertEquals(1, home.getWon());
        assertEquals("W", home.getRecentFormGuide());
        assertEquals(0, away.getPoints());
        assertEquals(1, away.getLost());
        assertEquals("L", away.getRecentFormGuide());

        // 2) Away win: +3 points away
        standingService.recordMatchResult(tournament, homeTeam, awayTeam, 0, 2);
        assertEquals("WL", home.getRecentFormGuide());
        assertEquals("LW", away.getRecentFormGuide());
        assertEquals(3, away.getPoints());

        // 3) Draw: +1 point each
        standingService.recordMatchResult(tournament, homeTeam, awayTeam, 1, 1);
        assertEquals(4, home.getPoints());
        assertEquals(4, away.getPoints());
        assertEquals("WLD", home.getRecentFormGuide());
        assertEquals("LWD", away.getRecentFormGuide());
        assertEquals(-1, home.getGoalDifference());

        verify(standingRepository, org.mockito.Mockito.times(3)).save(home);
        verify(standingRepository, org.mockito.Mockito.times(3)).save(away);
    }

    @Test
    void getStandingsByTournamentAssignsSequentialRanks() {
        StandingEntity first = emptyStanding(homeTeam);
        first.setPlayed(2);
        first.setWon(2);
        first.setPoints(6);
        first.setScoreFor(5);
        first.setScoreAgainst(1);

        StandingEntity second = emptyStanding(awayTeam);
        second.setPlayed(2);
        second.setDrawn(1);
        second.setLost(1);
        second.setPoints(1);
        second.setScoreFor(1);
        second.setScoreAgainst(3);

        when(standingRepository.findRankedStandingsByTournamentId(1L)).thenReturn(List.of(first, second));

        List<StandingResponseDto> ranked = standingService.getStandingsByTournament(1L);

        assertEquals(2, ranked.size());
        assertEquals(1, ranked.get(0).getRank());
        assertEquals("BIT", ranked.get(0).getShortName());
        assertEquals(4, ranked.get(0).getGoalDifference());
        assertEquals(2, ranked.get(1).getRank());
    }

    private StandingEntity emptyStanding(TeamEntity team) {
        return StandingEntity.builder()
                .tournament(tournament)
                .team(team)
                .played(0).won(0).drawn(0).lost(0)
                .scoreFor(0).scoreAgainst(0).points(0)
                .build();
    }
}
