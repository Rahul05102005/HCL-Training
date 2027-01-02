package com.sportx.backend.service;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.entity.FixtureEntity;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.VenueEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.FixtureRepository;
import com.sportx.backend.repository.MatchRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Generates tournament fixtures according to the configured format
 * ({@code ROUND_ROBIN}, {@code KNOCKOUT}, or {@code HYBRID}), including odd-team bye handling.
 */
@Service
@Slf4j
public class FixtureGenerationService {

    private static final int DEFAULT_MORNING_HOUR = 9;
    private static final int DEFAULT_MORNING_MINUTE = 30;
    private static final int SLOT_GAP_HOURS = 3;
    private static final int SLOT_GAP_MINUTES = 30;
    private static final int EVENING_CUTOFF_HOUR = 19;

    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final FixtureRepository fixtureRepository;
    private final MatchRepository matchRepository;
    private final VenueRepository venueRepository;
    private final MatchResponseMapper matchResponseMapper;
    private final FixtureFormatStrategyRegistry strategyRegistry;

    @Autowired
    public FixtureGenerationService(TournamentRepository tournamentRepository, TeamRepository teamRepository,
                                    FixtureRepository fixtureRepository, MatchRepository matchRepository,
                                    VenueRepository venueRepository, MatchResponseMapper matchResponseMapper,
                                    FixtureFormatStrategyRegistry strategyRegistry) {
        this.tournamentRepository = tournamentRepository;
        this.teamRepository = teamRepository;
        this.fixtureRepository = fixtureRepository;
        this.matchRepository = matchRepository;
        this.venueRepository = venueRepository;
        this.matchResponseMapper = matchResponseMapper;
        this.strategyRegistry = strategyRegistry;
        registerBuiltInStrategies();
    }

    /** Convenience constructor retained for focused service tests and standalone use. */
    public FixtureGenerationService(TournamentRepository tournamentRepository, TeamRepository teamRepository,
                                    FixtureRepository fixtureRepository, MatchRepository matchRepository,
                                    VenueRepository venueRepository, MatchResponseMapper matchResponseMapper) {
        this(tournamentRepository, teamRepository, fixtureRepository, matchRepository, venueRepository,
                matchResponseMapper, new FixtureFormatStrategyRegistry());
    }

    private void registerBuiltInStrategies() {
        strategyRegistry.register(new FixtureFormatStrategy() {
            @Override public String format() { return "ROUND_ROBIN"; }
            @Override public List<PlannedFixture> buildSchedule(List<TeamEntity> teams) {
                return buildRoundRobin(teams, "");
            }
        });
        strategyRegistry.register(new FixtureFormatStrategy() {
            @Override public String format() { return "KNOCKOUT"; }
            @Override public List<PlannedFixture> buildSchedule(List<TeamEntity> teams) {
                return buildKnockout(teams);
            }
        });
        strategyRegistry.register(new FixtureFormatStrategy() {
            @Override public String format() { return "HYBRID"; }
            @Override public List<PlannedFixture> buildSchedule(List<TeamEntity> teams) {
                return buildHybrid(teams);
            }
        });
    }

    @Transactional
    public List<MatchResponseDto> generate(Long tournamentId) {
        TournamentEntity tournament = tournamentRepository.lockById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + tournamentId));

        validateTournamentEligibility(tournament);

        List<TeamEntity> teams = teamRepository.findApprovedTeamsByTournamentId(tournamentId);
        if (teams.size() < 2) {
            throw new BadRequestException("At least two approved teams are required to generate fixtures");
        }
        if (tournament.getMinTeams() != null && teams.size() < tournament.getMinTeams()) {
            throw new BadRequestException(
                    "At least " + tournament.getMinTeams() + " approved teams are required to generate fixtures");
        }

        String format = tournament.getFormat() == null
                ? "ROUND_ROBIN"
                : tournament.getFormat().trim().toUpperCase(Locale.ROOT);

        List<PlannedFixture> plannedFixtures = strategyRegistry.buildSchedule(format, teams);

        List<VenueEntity> venues = venueRepository.findByStatus("AVAILABLE");
        if (venues.isEmpty()) {
            venues = venueRepository.findAll();
        }

        List<MatchResponseDto> generatedMatches = new ArrayList<>();
        LocalDateTime scheduledTime = tournament.getStartDate().atTime(DEFAULT_MORNING_HOUR, DEFAULT_MORNING_MINUTE);
        int venueIndex = 0;

        for (PlannedFixture planned : plannedFixtures) {
            VenueEntity venue = venues.isEmpty() ? null : venues.get(venueIndex % venues.size());

            FixtureEntity fixture = fixtureRepository.save(FixtureEntity.builder()
                    .tournament(tournament)
                    .homeTeam(planned.homeTeam())
                    .awayTeam(planned.awayTeam())
                    .venue(venue)
                    .scheduledTime(scheduledTime)
                    .roundName(planned.roundName())
                    .status("SCHEDULED")
                    .build());

            MatchEntity match = matchRepository.save(MatchEntity.builder()
                    .fixture(fixture)
                    .homeScore(0)
                    .awayScore(0)
                    .matchStatus("SCHEDULED")
                    .build());

            generatedMatches.add(matchResponseMapper.toMatchResponse(match));

            venueIndex++;
            scheduledTime = advanceSlot(scheduledTime);
        }

        tournament.setStatus("ONGOING");
        log.info("Generated {} fixtures for tournamentId={} using format={}",
                generatedMatches.size(), tournamentId, format);
        return generatedMatches;
    }

    private void validateTournamentEligibility(TournamentEntity tournament) {
        String status = tournament.getStatus() == null
                ? ""
                : tournament.getStatus().trim().toUpperCase(Locale.ROOT);
        if ("COMPLETED".equals(status) || "CANCELLED".equals(status)) {
            throw new BadRequestException("Cannot generate fixtures for a " + status.toLowerCase(Locale.ROOT) + " tournament");
        }
        if (fixtureRepository.existsByTournamentId(tournament.getId())) {
            throw new ConflictException("Fixtures have already been generated for this tournament");
        }
    }

    /**
     * Polygon circle scheduling for Round Robin; inserts a bye slot when team count is odd
     * so every real team plays at most once per round.
     */
    private List<PlannedFixture> buildRoundRobin(List<TeamEntity> teams, String roundPrefix) {
        List<TeamEntity> rotation = new ArrayList<>(teams);
        if (rotation.size() % 2 != 0) {
            rotation.add(null); // Bye marker for odd team counts
        }

        int poolSize = rotation.size();
        int totalRounds = poolSize - 1;
        int matchesPerRound = poolSize / 2;
        List<PlannedFixture> planned = new ArrayList<>();

        for (int round = 0; round < totalRounds; round++) {
            String roundLabel = roundPrefix + "Round " + (round + 1);
            for (int i = 0; i < matchesPerRound; i++) {
                TeamEntity home = rotation.get(i);
                TeamEntity away = rotation.get(poolSize - 1 - i);
                if (home == null || away == null) {
                    continue; // Team receives a bye this round
                }
                if (round % 2 == 1 && i == 0) {
                    planned.add(new PlannedFixture(away, home, roundLabel));
                } else {
                    planned.add(new PlannedFixture(home, away, roundLabel));
                }
            }
            Collections.rotate(rotation.subList(1, poolSize), 1);
        }

        return planned;
    }

    /**
     * Single-elimination opening bracket with top-seed byes when team count is not a power of 2.
     */
    private List<PlannedFixture> buildKnockout(List<TeamEntity> teams) {
        int count = teams.size();
        int bracketSize = 1;
        while (bracketSize < count) {
            bracketSize <<= 1;
        }

        int byes = bracketSize - count;
        int openingMatchCount = (count - byes) / 2;
        String roundLabel = knockoutRoundLabel(bracketSize);

        List<PlannedFixture> planned = new ArrayList<>();
        for (int i = 0; i < openingMatchCount; i++) {
            TeamEntity higherSeed = teams.get(byes + i);
            TeamEntity lowerSeed = teams.get(count - 1 - i);
            planned.add(new PlannedFixture(higherSeed, lowerSeed, roundLabel));
        }
        return planned;
    }

    /**
     * Splits approved teams into two balanced groups for Round-Robin group stage play,
     * reserving later knockout rounds once group standings are decided.
     */
    private List<PlannedFixture> buildHybrid(List<TeamEntity> teams) {
        if (teams.size() < 4) {
            throw new BadRequestException("Hybrid format requires at least 4 approved teams for group stage play");
        }

        List<TeamEntity> groupA = new ArrayList<>();
        List<TeamEntity> groupB = new ArrayList<>();
        for (int i = 0; i < teams.size(); i++) {
            if (i % 2 == 0) {
                groupA.add(teams.get(i));
            } else {
                groupB.add(teams.get(i));
            }
        }

        List<PlannedFixture> groupAFixtures = buildRoundRobin(groupA, "Group A - ");
        List<PlannedFixture> groupBFixtures = buildRoundRobin(groupB, "Group B - ");

        List<PlannedFixture> combined = new ArrayList<>(groupAFixtures.size() + groupBFixtures.size());
        int maxCount = Math.max(groupAFixtures.size(), groupBFixtures.size());
        for (int i = 0; i < maxCount; i++) {
            if (i < groupAFixtures.size()) {
                combined.add(groupAFixtures.get(i));
            }
            if (i < groupBFixtures.size()) {
                combined.add(groupBFixtures.get(i));
            }
        }
        return combined;
    }

    private String knockoutRoundLabel(int bracketSize) {
        return switch (bracketSize) {
            case 2 -> "Final";
            case 4 -> "Semi-Finals";
            case 8 -> "Quarter-Finals";
            default -> "Round of " + bracketSize;
        };
    }

    private LocalDateTime advanceSlot(LocalDateTime current) {
        LocalDateTime next = current.plusHours(SLOT_GAP_HOURS).plusMinutes(SLOT_GAP_MINUTES);
        if (next.getHour() >= EVENING_CUTOFF_HOUR) {
            return next.plusDays(1).withHour(DEFAULT_MORNING_HOUR).withMinute(DEFAULT_MORNING_MINUTE);
        }
        return next;
    }
}
