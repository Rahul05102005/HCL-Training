package com.sportx.backend.service;

import com.sportx.backend.dto.match.FinalizeMatchRequest;
import com.sportx.backend.dto.match.FixtureCreateRequest;
import com.sportx.backend.dto.match.FixtureResponseDto;
import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.match.ScoreEventRequest;
import com.sportx.backend.dto.match.ScoreEventResponseDto;
import com.sportx.backend.entity.FixtureEntity;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.PlayerEntity;
import com.sportx.backend.entity.ScoreEventEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.FixtureRepository;
import com.sportx.backend.repository.MatchRepository;
import com.sportx.backend.repository.PlayerRepository;
import com.sportx.backend.repository.ScoreEventRepository;
import com.sportx.backend.repository.TeamRepository;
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

    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_LIVE = "LIVE";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_ABANDONED = "ABANDONED";
    private static final Set<String> SUPPORTED_MATCH_STATUSES = Set.of(
            STATUS_SCHEDULED, STATUS_LIVE, "HALF_TIME", STATUS_COMPLETED, STATUS_ABANDONED);
    private static final Set<String> POINT_SCORING_EVENTS = Set.of("GOAL", "POINT");

    private final MatchRepository matchRepository;
    private final FixtureRepository fixtureRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final ScoreEventRepository scoreEventRepository;
    private final StandingService standingService;
    private final MatchResponseMapper responseMapper;
    private final FixtureScheduling fixtureSchedulingService;

    public FixtureResponseDto createFixture(FixtureCreateRequest request) {
        return fixtureSchedulingService.createFixture(request);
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

}
