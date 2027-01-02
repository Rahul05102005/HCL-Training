package com.sportx.backend.service;

import com.sportx.backend.dto.match.FixtureCreateRequest;
import com.sportx.backend.dto.match.FixtureResponseDto;
import com.sportx.backend.entity.*;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/** Owns fixture creation and checks for tournament, venue, team, and referee scheduling. */
@Service
@RequiredArgsConstructor
@Slf4j
public class MatchFixtureSchedulingService implements FixtureScheduling {
    private static final int VENUE_CONFLICT_BUFFER_HOURS = 2;
    private static final int TEAM_REST_BUFFER_HOURS = 3;
    private static final int REFEREE_CONFLICT_BUFFER_HOURS = 2;
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String ROLE_REFEREE = "ROLE_REFEREE";
    private static final String DEFAULT_ROUND_NAME = "Regular Round";

    private final MatchRepository matchRepository;
    private final FixtureRepository fixtureRepository;
    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final MatchResponseMapper responseMapper;

    @Transactional
    @Override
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

        FixtureEntity fixture = fixtureRepository.save(FixtureEntity.builder()
                .tournament(tournament).homeTeam(homeTeam).awayTeam(awayTeam).venue(venue).referee(referee)
                .scheduledTime(request.getScheduledTime())
                .roundName(request.getRoundName() != null ? request.getRoundName() : DEFAULT_ROUND_NAME)
                .status(STATUS_SCHEDULED).build());
        matchRepository.save(MatchEntity.builder().fixture(fixture).homeScore(0).awayScore(0)
                .matchStatus(STATUS_SCHEDULED).build());
        log.info("Scheduled fixture id={} for tournamentId={} ({} vs {}) at {}", fixture.getId(), tournament.getId(),
                homeTeam.getShortName(), awayTeam.getShortName(), fixture.getScheduledTime());
        return responseMapper.toFixtureResponse(fixture);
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
        if (venueId == null) return null;
        VenueEntity venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found: " + venueId));
        LocalDateTime start = scheduledTime.minusHours(VENUE_CONFLICT_BUFFER_HOURS);
        LocalDateTime end = scheduledTime.plusHours(VENUE_CONFLICT_BUFFER_HOURS);
        if (!fixtureRepository.findVenueConflicts(venue.getId(), start, end).isEmpty()) {
            throw new ConflictException("Venue conflict: " + venue.getName() + " is already booked within "
                    + VENUE_CONFLICT_BUFFER_HOURS + " hours of this slot.");
        }
        return venue;
    }

    private void validateTeamRestWindow(TeamEntity team, LocalDateTime scheduledTime) {
        if (!fixtureRepository.findTeamConflicts(team.getId(), scheduledTime.minusHours(TEAM_REST_BUFFER_HOURS),
                scheduledTime.plusHours(TEAM_REST_BUFFER_HOURS)).isEmpty()) {
            throw new ConflictException("Team schedule conflict: " + team.getName() + " has a match within "
                    + TEAM_REST_BUFFER_HOURS + " hours of this slot.");
        }
    }

    private UserEntity resolveAvailableReferee(Long refereeId, LocalDateTime scheduledTime) {
        if (refereeId == null) return null;
        UserEntity referee = userRepository.findById(refereeId)
                .orElseThrow(() -> new ResourceNotFoundException("Referee user not found: " + refereeId));
        if (!ROLE_REFEREE.equals(referee.getRole().getName())) {
            throw new BadRequestException("The selected user does not have the referee role");
        }
        if (!fixtureRepository.findRefereeConflicts(referee.getId(),
                scheduledTime.minusHours(REFEREE_CONFLICT_BUFFER_HOURS),
                scheduledTime.plusHours(REFEREE_CONFLICT_BUFFER_HOURS)).isEmpty()) {
            throw new ConflictException("Referee conflict: " + referee.getFullName() + " is already assigned within "
                    + REFEREE_CONFLICT_BUFFER_HOURS + " hours of this slot.");
        }
        return referee;
    }
}
