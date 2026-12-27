package com.sportx.backend.service;

import com.sportx.backend.dto.match.*;
import com.sportx.backend.entity.*;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Coordinates fixture scheduling, clash checks, live score events, and final match settlement.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MatchService {

    private static final int VENUE_CONFLICT_BUFFER_HOURS = 2;
    private static final int TEAM_REST_BUFFER_HOURS = 3;
    private static final int REFEREE_CONFLICT_BUFFER_HOURS = 2;
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_LIVE = "LIVE";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_ABANDONED = "ABANDONED";
    private static final String DEFAULT_ROUND_NAME = "Regular Round";
    private static final String ROLE_REFEREE = "ROLE_REFEREE";
    private static final Set<String> SUPPORTED_MATCH_STATUSES = Set.of(
            STATUS_SCHEDULED, STATUS_LIVE, "HALF_TIME", STATUS_COMPLETED, STATUS_ABANDONED);
    private static final Set<String> POINT_SCORING_EVENTS = Set.of("GOAL", "POINT");

    private final MatchRepository matchRepository;
    private final FixtureRepository fixtureRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final ScoreEventRepository scoreEventRepository;
    private final StandingService standingService;
    private final MatchResponseMapper responseMapper;

    @Transactional
    public FixtureResponseDto createFixture(FixtureCreateRequest request) {
        TournamentEntity tournament = tournamentRepository.findById(request.getTournamentId())
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + request.getTournamentId()));

        TeamEntity homeTeam = teamRepository.findById(request.getHomeTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Home team not found: " + request.getHomeTeamId()));

        TeamEntity awayTeam = teamRepository.findById(request.getAwayTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Away team not found: " + request.getAwayTeamId()));

        validateFixtureTeamsAndDates(tournament, homeTeam, awayTeam, request.getScheduledTime());

        VenueEntity venue = resolveAvailableVenue(request.getVenueId(), request.getScheduledTime());
        validateTeamRestWindow(homeTeam, request.getScheduledTime());
        validateTeamRestWindow(awayTeam, request.getScheduledTime());
        UserEntity referee = resolveAvailableReferee(request.getRefereeId(), request.getScheduledTime());

        FixtureEntity fixture = FixtureEntity.builder()
                .tournament(tournament)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .venue(venue)
                .referee(referee)
                .scheduledTime(request.getScheduledTime())
                .roundName(request.getRoundName() != null ? request.getRoundName() : DEFAULT_ROUND_NAME)
                .status(STATUS_SCHEDULED)
                .build();

        fixture = fixtureRepository.save(fixture);

        // Pre-create the 1:1 match record alongside the fixture.
        MatchEntity match = MatchEntity.builder()
                .fixture(fixture)
                .homeScore(0)
                .awayScore(0)
                .matchStatus(STATUS_SCHEDULED)
                .build();
        matchRepository.save(match);

        log.info("Scheduled fixture id={} for tournamentId={} ({} vs {}) at {}",
                fixture.getId(), tournament.getId(), homeTeam.getShortName(), awayTeam.getShortName(), fixture.getScheduledTime());
        return responseMapper.toFixtureResponse(fixture);
    }

    @Transactional(readOnly = true)
    public Page<MatchResponseDto> getMatchesByTournament(Long tournamentId, Pageable pageable) {
        return getMatchesByTournament(tournamentId, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<MatchResponseDto> getMatchesByTournament(Long tournamentId, String status, Pageable pageable) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status.trim())) {
            return matchRepository.findByTournamentId(tournamentId, pageable).map(responseMapper::toMatchResponse);
        }
        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
        if (!SUPPORTED_MATCH_STATUSES.contains(normalizedStatus)) {
            throw new BadRequestException("Unsupported match status filter: " + status);
        }
        return matchRepository.findByTournamentIdAndMatchStatus(tournamentId, normalizedStatus, pageable)
                .map(responseMapper::toMatchResponse);
    }

    @Transactional(readOnly = true)
    public MatchResponseDto getMatchById(Long matchId) {
        MatchEntity match = findMatchOrThrow(matchId);
        return responseMapper.toMatchResponse(match);
    }

    @Transactional(readOnly = true)
    public List<MatchResponseDto> getLiveMatches() {
        return matchRepository.findLiveMatches().stream()
                .map(responseMapper::toMatchResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<MatchResponseDto> getLiveMatches(Pageable pageable) {
        return matchRepository.findByMatchStatus(STATUS_LIVE, pageable).map(responseMapper::toMatchResponse);
    }

    @Transactional
    public ScoreEventResponseDto addScoreEvent(Long matchId, ScoreEventRequest request) {
        MatchEntity match = findMatchOrThrow(matchId);

        if (STATUS_COMPLETED.equals(match.getMatchStatus()) || STATUS_ABANDONED.equals(match.getMatchStatus())) {
            throw new BadRequestException(
                    "Cannot record score events for a " + match.getMatchStatus().toLowerCase(Locale.ROOT) + " match");
        }

        TeamEntity team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: " + request.getTeamId()));

        PlayerEntity player = null;
        if (request.getPlayerId() != null) {
            player = playerRepository.findById(request.getPlayerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + request.getPlayerId()));
        }

        FixtureEntity fixture = match.getFixture();
        boolean teamParticipates = Objects.equals(team.getId(), fixture.getHomeTeam().getId())
                || Objects.equals(team.getId(), fixture.getAwayTeam().getId());
        if (!teamParticipates) {
            throw new BadRequestException("The selected team is not playing in this match");
        }
        if (player != null && !Objects.equals(player.getTeam().getId(), team.getId())) {
            throw new BadRequestException("The selected player does not belong to the selected team");
        }

        String normalizedEventType = request.getEventType().trim().toUpperCase(Locale.ROOT);
        ScoreEventEntity scoreEvent = ScoreEventEntity.builder()
                .match(match)
                .team(team)
                .player(player)
                .eventType(normalizedEventType)
                .minuteOccurred(request.getMinuteOccurred() != null ? request.getMinuteOccurred() : 0)
                .extraInfo(request.getExtraInfo())
                .build();

        scoreEvent = scoreEventRepository.save(scoreEvent);

        if (POINT_SCORING_EVENTS.contains(normalizedEventType)) {
            if (Objects.equals(fixture.getHomeTeam().getId(), team.getId())) {
                match.setHomeScore(match.getHomeScore() + 1);
            } else {
                match.setAwayScore(match.getAwayScore() + 1);
            }
        }

        match.setMatchStatus(STATUS_LIVE);
        if (request.getMinuteOccurred() != null) {
            match.setCurrentMinute(request.getMinuteOccurred());
        }
        matchRepository.save(match);

        log.info("Recorded score event id={} type={} on matchId={} for teamId={}",
                scoreEvent.getId(), normalizedEventType, matchId, team.getId());
        return responseMapper.toScoreEventResponse(scoreEvent);
    }

    @Transactional(readOnly = true)
    public Page<ScoreEventResponseDto> getScoreEvents(Long matchId, Pageable pageable) {
        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found: " + matchId);
        }
        return scoreEventRepository.findByMatchId(matchId, pageable).map(responseMapper::toScoreEventResponse);
    }

    @Transactional
    public MatchResponseDto finalizeMatch(Long matchId, FinalizeMatchRequest request) {
        MatchEntity match = findMatchOrThrow(matchId);

        if (STATUS_COMPLETED.equals(match.getMatchStatus())) {
            throw new BadRequestException("Match is already finalized and completed");
        }
        if (STATUS_ABANDONED.equals(match.getMatchStatus())) {
            throw new BadRequestException("Cannot finalize an abandoned match");
        }

        match.setHomeScore(request.getHomeScore());
        match.setAwayScore(request.getAwayScore());
        match.setMatchStatus(STATUS_COMPLETED);
        match.setEndedAt(LocalDateTime.now());
        match.setNotes(request.getNotes());

        TeamEntity homeTeam = match.getFixture().getHomeTeam();
        TeamEntity awayTeam = match.getFixture().getAwayTeam();

        match.getFixture().setStatus(STATUS_COMPLETED);
        fixtureRepository.save(match.getFixture());
        match = matchRepository.save(match);

        standingService.recordMatchResult(
                match.getFixture().getTournament(),
                homeTeam,
                awayTeam,
                request.getHomeScore(),
                request.getAwayScore()
        );

        log.info("Finalized matchId={} with score {}-{}", matchId, request.getHomeScore(), request.getAwayScore());
        return responseMapper.toMatchResponse(match);
    }

    private MatchEntity findMatchOrThrow(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
    }

    private void validateFixtureTeamsAndDates(TournamentEntity tournament, TeamEntity homeTeam,
                                              TeamEntity awayTeam, LocalDateTime scheduledTime) {
        if (Objects.equals(homeTeam.getId(), awayTeam.getId())) {
            throw new BadRequestException("Home team and away team cannot be the same");
        }
        if (!Objects.equals(homeTeam.getTournament().getId(), tournament.getId())
                || !Objects.equals(awayTeam.getTournament().getId(), tournament.getId())) {
            throw new BadRequestException("Both teams must belong to the selected tournament");
        }
        LocalDateTime firstTournamentMoment = tournament.getStartDate().atStartOfDay();
        LocalDateTime afterTournament = tournament.getEndDate().plusDays(1).atStartOfDay();
        if (scheduledTime.isBefore(firstTournamentMoment) || !scheduledTime.isBefore(afterTournament)) {
            throw new BadRequestException("Fixture time must fall within the tournament dates");
        }
    }

    private VenueEntity resolveAvailableVenue(Long venueId, LocalDateTime scheduledTime) {
        if (venueId == null) {
            return null;
        }
        VenueEntity venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found: " + venueId));

        LocalDateTime startWindow = scheduledTime.minusHours(VENUE_CONFLICT_BUFFER_HOURS);
        LocalDateTime endWindow = scheduledTime.plusHours(VENUE_CONFLICT_BUFFER_HOURS);
        if (!fixtureRepository.findVenueConflicts(venue.getId(), startWindow, endWindow).isEmpty()) {
            throw new ConflictException("Venue conflict: " + venue.getName()
                    + " is already booked within " + VENUE_CONFLICT_BUFFER_HOURS + " hours of this slot.");
        }
        return venue;
    }

    private void validateTeamRestWindow(TeamEntity team, LocalDateTime scheduledTime) {
        LocalDateTime startWindow = scheduledTime.minusHours(TEAM_REST_BUFFER_HOURS);
        LocalDateTime endWindow = scheduledTime.plusHours(TEAM_REST_BUFFER_HOURS);
        if (!fixtureRepository.findTeamConflicts(team.getId(), startWindow, endWindow).isEmpty()) {
            throw new ConflictException("Team schedule conflict: " + team.getName()
                    + " has a match within " + TEAM_REST_BUFFER_HOURS + " hours of this slot.");
        }
    }

    private UserEntity resolveAvailableReferee(Long refereeId, LocalDateTime scheduledTime) {
        if (refereeId == null) {
            return null;
        }
        UserEntity referee = userRepository.findById(refereeId)
                .orElseThrow(() -> new ResourceNotFoundException("Referee user not found: " + refereeId));
        if (!ROLE_REFEREE.equals(referee.getRole().getName())) {
            throw new BadRequestException("The selected user does not have the referee role");
        }
        LocalDateTime startWindow = scheduledTime.minusHours(REFEREE_CONFLICT_BUFFER_HOURS);
        LocalDateTime endWindow = scheduledTime.plusHours(REFEREE_CONFLICT_BUFFER_HOURS);
        if (!fixtureRepository.findRefereeConflicts(referee.getId(), startWindow, endWindow).isEmpty()) {
            throw new ConflictException("Referee conflict: " + referee.getFullName()
                    + " is already assigned within " + REFEREE_CONFLICT_BUFFER_HOURS + " hours of this slot.");
        }
        return referee;
    }
}
