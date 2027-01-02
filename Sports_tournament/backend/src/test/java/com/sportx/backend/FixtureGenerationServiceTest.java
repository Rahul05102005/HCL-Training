package com.sportx.backend;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.entity.FixtureEntity;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.SportEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.entity.VenueEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.repository.FixtureRepository;
import com.sportx.backend.repository.MatchRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.VenueRepository;
import com.sportx.backend.service.FixtureGenerationService;
import com.sportx.backend.service.FixtureFormatStrategyRegistry;
import com.sportx.backend.service.MatchResponseMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FixtureGenerationServiceTest {

    @Mock
    private TournamentRepository tournamentRepository;
    @Mock
    private TeamRepository teamRepository;
    @Mock
    private FixtureRepository fixtureRepository;
    @Mock
    private MatchRepository matchRepository;
    @Mock
    private VenueRepository venueRepository;

    private FixtureGenerationService service;

    @BeforeEach
    void setUp() {
        service = new FixtureGenerationService(
                tournamentRepository,
                teamRepository,
                fixtureRepository,
                matchRepository,
                venueRepository,
                new MatchResponseMapper(),
                new FixtureFormatStrategyRegistry()
        );
    }

    @Test
    void roundRobinHandlesOddTeamsWithByes() {
        TournamentEntity tournament = buildTournament(1L, "ROUND_ROBIN", "UPCOMING", 3);
        List<TeamEntity> teams = buildTeams(tournament, 3);
        stubGenerationRepos(tournament, teams);

        List<MatchResponseDto> generated = service.generate(1L);

        assertEquals(3, generated.size());
        assertEquals("ONGOING", tournament.getStatus());
        assertTrue(generated.stream().allMatch(m -> !m.getHomeTeamId().equals(m.getAwayTeamId())));
    }

    @Test
    void knockoutHandlesEvenAndOddTeamsWithByes() {
        TournamentEntity fourTeamCup = buildTournament(2L, "KNOCKOUT", "UPCOMING", 2);
        stubGenerationRepos(fourTeamCup, buildTeams(fourTeamCup, 4));
        List<MatchResponseDto> semiFinals = service.generate(2L);
        assertEquals(2, semiFinals.size());
        assertTrue(semiFinals.stream().allMatch(m -> "Semi-Finals".equals(m.getRoundName())));

        TournamentEntity fiveTeamCup = buildTournament(3L, "KNOCKOUT", "UPCOMING", 2);
        stubGenerationRepos(fiveTeamCup, buildTeams(fiveTeamCup, 5));
        List<MatchResponseDto> quarterPlayIn = service.generate(3L);
        // 5 teams -> bracket of 8 -> 3 top-seed byes -> 1 opening match
        assertEquals(1, quarterPlayIn.size());
        assertEquals("Quarter-Finals", quarterPlayIn.get(0).getRoundName());
    }

    @Test
    void hybridSplitsTeamsIntoBalancedGroupsIncludingOddCounts() {
        TournamentEntity hybrid = buildTournament(4L, "HYBRID", "UPCOMING", 4);
        stubGenerationRepos(hybrid, buildTeams(hybrid, 5));

        List<MatchResponseDto> generated = service.generate(4L);

        // Group A has 3 teams (3 matches), Group B has 2 teams (1 match) -> 4 total group stage fixtures
        assertEquals(4, generated.size());
        assertTrue(generated.stream().anyMatch(m -> m.getRoundName().startsWith("Group A")));
        assertTrue(generated.stream().anyMatch(m -> m.getRoundName().startsWith("Group B")));
    }

    @Test
    void validatesEligibilityAndDuplicateFixtures() {
        TournamentEntity underEnrolled = buildTournament(5L, "ROUND_ROBIN", "UPCOMING", 4);
        when(tournamentRepository.lockById(5L)).thenReturn(Optional.of(underEnrolled));
        when(fixtureRepository.existsByTournamentId(5L)).thenReturn(false);
        when(teamRepository.findApprovedTeamsByTournamentId(5L)).thenReturn(buildTeams(underEnrolled, 2));
        assertThrows(BadRequestException.class, () -> service.generate(5L));

        TournamentEntity hybridTooSmall = buildTournament(6L, "HYBRID", "UPCOMING", 2);
        when(tournamentRepository.lockById(6L)).thenReturn(Optional.of(hybridTooSmall));
        when(fixtureRepository.existsByTournamentId(6L)).thenReturn(false);
        when(teamRepository.findApprovedTeamsByTournamentId(6L)).thenReturn(buildTeams(hybridTooSmall, 3));
        assertThrows(BadRequestException.class, () -> service.generate(6L));

        TournamentEntity duplicate = buildTournament(7L, "ROUND_ROBIN", "ONGOING", 2);
        when(tournamentRepository.lockById(7L)).thenReturn(Optional.of(duplicate));
        when(fixtureRepository.existsByTournamentId(7L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.generate(7L));
    }

    private void stubGenerationRepos(TournamentEntity tournament, List<TeamEntity> teams) {
        when(tournamentRepository.lockById(tournament.getId())).thenReturn(Optional.of(tournament));
        when(fixtureRepository.existsByTournamentId(tournament.getId())).thenReturn(false);
        when(teamRepository.findApprovedTeamsByTournamentId(tournament.getId())).thenReturn(teams);
        when(venueRepository.findByStatus("AVAILABLE")).thenReturn(List.of(
                VenueEntity.builder().id(1L).name("Main Arena").location("Campus").status("AVAILABLE").build()));

        AtomicLong seq = new AtomicLong(1L);
        when(fixtureRepository.save(any(FixtureEntity.class))).thenAnswer(inv -> {
            FixtureEntity f = inv.getArgument(0);
            f.setId(seq.getAndIncrement());
            return f;
        });
        when(matchRepository.save(any(MatchEntity.class))).thenAnswer(inv -> {
            MatchEntity m = inv.getArgument(0);
            m.setId(seq.getAndIncrement());
            return m;
        });
    }

    private TournamentEntity buildTournament(Long id, String format, String status, int minTeams) {
        return TournamentEntity.builder()
                .id(id)
                .name("Test Cup " + id)
                .format(format)
                .status(status)
                .minTeams(minTeams)
                .maxTeams(16)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10))
                .sport(SportEntity.builder().id(1L).name("Football").minSquadSize(11).maxSquadSize(18).build())
                .organizer(UserEntity.builder().id(2L).fullName("Organizer").build())
                .build();
    }

    private List<TeamEntity> buildTeams(TournamentEntity tournament, int count) {
        return java.util.stream.IntStream.rangeClosed(1, count)
                .mapToObj(i -> TeamEntity.builder()
                        .id((long) i)
                        .name("Team " + i)
                        .shortName("T" + i)
                        .collegeName("College " + i)
                        .tournament(tournament)
                        .registrationStatus("APPROVED")
                        .build())
                .toList();
    }
}
