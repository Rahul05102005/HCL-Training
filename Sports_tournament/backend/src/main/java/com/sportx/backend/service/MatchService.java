package com.sportx.backend.service;

import com.sportx.backend.dto.match.*;
import com.sportx.backend.entity.*;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchService {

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

        if (Objects.equals(homeTeam.getId(), awayTeam.getId())) {
            throw new BadRequestException("Home team and away team cannot be the same");
        }
        if (!Objects.equals(homeTeam.getTournament().getId(), tournament.getId())
                || !Objects.equals(awayTeam.getTournament().getId(), tournament.getId())) {
            throw new BadRequestException("Both teams must belong to the selected tournament");
        }
        LocalDateTime firstTournamentMoment = tournament.getStartDate().atStartOfDay();
        LocalDateTime afterTournament = tournament.getEndDate().plusDays(1).atStartOfDay();
        if (request.getScheduledTime().isBefore(firstTournamentMoment)
                || !request.getScheduledTime().isBefore(afterTournament)) {
            throw new BadRequestException("Fixture time must fall within the tournament dates");
        }

        VenueEntity venue = null;
        if (request.getVenueId() != null) {
            venue = venueRepository.findById(request.getVenueId())
                    .orElseThrow(() -> new ResourceNotFoundException("Venue not found: " + request.getVenueId()));

            // Check venue clash (within 2 hours)
            LocalDateTime startWindow = request.getScheduledTime().minusHours(2);
            LocalDateTime endWindow = request.getScheduledTime().plusHours(2);
            List<FixtureEntity> venueConflicts = fixtureRepository.findVenueConflicts(venue.getId(), startWindow, endWindow);
            if (!venueConflicts.isEmpty()) {
                throw new ConflictException("Venue conflict: " + venue.getName() + " is already booked within 2 hours of this slot.");
            }
        }

        // Check team rest clash (within 3 hours)
        LocalDateTime teamStartWindow = request.getScheduledTime().minusHours(3);
        LocalDateTime teamEndWindow = request.getScheduledTime().plusHours(3);
        if (!fixtureRepository.findTeamConflicts(homeTeam.getId(), teamStartWindow, teamEndWindow).isEmpty()) {
            throw new ConflictException("Team schedule conflict: " + homeTeam.getName() + " has a match within 3 hours of this slot.");
        }
        if (!fixtureRepository.findTeamConflicts(awayTeam.getId(), teamStartWindow, teamEndWindow).isEmpty()) {
            throw new ConflictException("Team schedule conflict: " + awayTeam.getName() + " has a match within 3 hours of this slot.");
        }

        UserEntity referee = null;
        if (request.getRefereeId() != null) {
            referee = userRepository.findById(request.getRefereeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Referee user not found: " + request.getRefereeId()));
            if (!"ROLE_REFEREE".equals(referee.getRole().getName())) {
                throw new BadRequestException("The selected user does not have the referee role");
            }
            LocalDateTime refStart = request.getScheduledTime().minusHours(2);
            LocalDateTime refEnd = request.getScheduledTime().plusHours(2);
            if (!fixtureRepository.findRefereeConflicts(referee.getId(), refStart, refEnd).isEmpty()) {
                throw new ConflictException("Referee conflict: " + referee.getFullName() + " is already assigned within 2 hours of this slot.");
            }
        }

        FixtureEntity fixture = FixtureEntity.builder()
                .tournament(tournament)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .venue(venue)
                .referee(referee)
                .scheduledTime(request.getScheduledTime())
                .roundName(request.getRoundName() != null ? request.getRoundName() : "Regular Round")
                .status("SCHEDULED")
                .build();

        fixture = fixtureRepository.save(fixture);

        // Pre-create match record
        MatchEntity match = MatchEntity.builder()
                .fixture(fixture)
                .homeScore(0)
                .awayScore(0)
                .matchStatus("SCHEDULED")
                .build();
        matchRepository.save(match);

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
        if (!Set.of("SCHEDULED", "LIVE", "HALF_TIME", "COMPLETED", "ABANDONED").contains(normalizedStatus)) {
            throw new BadRequestException("Unsupported match status filter: " + status);
        }
        return matchRepository.findByTournamentIdAndMatchStatus(tournamentId, normalizedStatus, pageable)
                .map(responseMapper::toMatchResponse);
    }

    @Transactional(readOnly = true)
    public MatchResponseDto getMatchById(Long matchId) {
        MatchEntity match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        if ("COMPLETED".equals(match.getMatchStatus()) || "ABANDONED".equals(match.getMatchStatus())) {
            throw new BadRequestException("Cannot record score events for a " + match.getMatchStatus().toLowerCase(Locale.ROOT) + " match");
        }
        return responseMapper.toMatchResponse(match);
    }

    @Transactional(readOnly = true)
    public List<MatchResponseDto> getLiveMatches() {
        return matchRepository.findLiveMatches().stream()
                .map(responseMapper::toMatchResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<MatchResponseDto> getLiveMatches(Pageable pageable) {
        return matchRepository.findByMatchStatus("LIVE", pageable).map(responseMapper::toMatchResponse);
    }

    @Transactional
    public ScoreEventResponseDto addScoreEvent(Long matchId, ScoreEventRequest request) {
        MatchEntity match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        if ("COMPLETED".equals(match.getMatchStatus()) || "ABANDONED".equals(match.getMatchStatus())) {
            throw new BadRequestException("Cannot record score events for a " + match.getMatchStatus().toLowerCase(Locale.ROOT) + " match");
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
        if (player != null && (!Objects.equals(player.getTeam().getId(), team.getId()))) {
            throw new BadRequestException("The selected player does not belong to the selected team");
        }

        ScoreEventEntity scoreEvent = ScoreEventEntity.builder()
                .match(match)
                .team(team)
                .player(player)
                .eventType(request.getEventType().toUpperCase())
                .minuteOccurred(request.getMinuteOccurred() != null ? request.getMinuteOccurred() : 0)
                .extraInfo(request.getExtraInfo())
                .build();

        scoreEvent = scoreEventRepository.save(scoreEvent);

        // Update match running score and status
        if ("GOAL".equalsIgnoreCase(request.getEventType()) || "POINT".equalsIgnoreCase(request.getEventType())) {
            if (Objects.equals(fixture.getHomeTeam().getId(), team.getId())) {
                match.setHomeScore(match.getHomeScore() + 1);
            } else {
                match.setAwayScore(match.getAwayScore() + 1);
            }
        }

        match.setMatchStatus("LIVE");
        if (request.getMinuteOccurred() != null) {
            match.setCurrentMinute(request.getMinuteOccurred());
        }
        matchRepository.save(match);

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
        MatchEntity match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        if ("COMPLETED".equals(match.getMatchStatus()) || "ABANDONED".equals(match.getMatchStatus())) {
            throw new BadRequestException("Cannot record score events for a " + match.getMatchStatus().toLowerCase(Locale.ROOT) + " match");
        }

        if ("COMPLETED".equals(match.getMatchStatus())) {
            throw new BadRequestException("Match is already finalized and completed");
        }

        match.setHomeScore(request.getHomeScore());
        match.setAwayScore(request.getAwayScore());
        match.setMatchStatus("COMPLETED");
        match.setEndedAt(LocalDateTime.now());
        match.setNotes(request.getNotes());

        TeamEntity homeTeam = match.getFixture().getHomeTeam();
        TeamEntity awayTeam = match.getFixture().getAwayTeam();

        // Update fixture status
        match.getFixture().setStatus("COMPLETED");
        fixtureRepository.save(match.getFixture());

        match = matchRepository.save(match);

        // Update tournament standings
        standingService.recordMatchResult(
                match.getFixture().getTournament(),
                homeTeam,
                awayTeam,
                request.getHomeScore(),
                request.getAwayScore()
        );

        return responseMapper.toMatchResponse(match);
    }
}
