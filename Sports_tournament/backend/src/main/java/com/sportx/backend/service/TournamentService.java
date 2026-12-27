package com.sportx.backend.service;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.tournament.*;
import com.sportx.backend.entity.*;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.*;
import com.sportx.backend.validation.TournamentDateValidator;
import com.sportx.backend.util.PaginationSupport;
import com.sportx.backend.security.UserPrincipal;
import org.springframework.data.domain.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TournamentService {

    private static final int DEFAULT_MIN_TEAMS = 4;
    private static final int DEFAULT_MAX_TEAMS = 16;
    private static final String DEFAULT_TOURNAMENT_STATUS = "UPCOMING";
    private static final Set<String> VALID_FORMATS = Set.of("ROUND_ROBIN", "KNOCKOUT", "HYBRID");
    private static final Set<String> VALID_STATUSES = Set.of("UPCOMING", "ONGOING", "COMPLETED", "CANCELLED");

    private final TournamentRepository tournamentRepository;
    private final SportRepository sportRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final FixtureRepository fixtureRepository;
    private final AnnouncementRepository announcementRepository;
    private final FixtureGenerationService fixtureGenerationService;
    private final TournamentPulseService tournamentPulseService;
    private final StandingRepository standingRepository;
    private final TournamentResponseMapper tournamentResponseMapper;

    @Transactional
    public TournamentResponseDto createTournament(TournamentCreateRequest request, Authentication authentication) {
        SportEntity sport = sportRepository.findById(request.sportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport not found: " + request.sportId()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserEntity organizer = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));

        validateTournamentRules(request.startDate(), request.endDate(), request.minTeams(), request.maxTeams());
        int minTeams = request.minTeams() != null ? request.minTeams() : DEFAULT_MIN_TEAMS;
        int maxTeams = request.maxTeams() != null ? request.maxTeams() : DEFAULT_MAX_TEAMS;
        String format = normalizeFormat(request.format());

        TournamentEntity tournament = TournamentEntity.builder()
                .name(request.name().strip())
                .sport(sport)
                .organizer(organizer)
                .format(format)
                .startDate(request.startDate())
                .endDate(request.endDate())
                .minTeams(minTeams)
                .maxTeams(maxTeams)
                .description(request.description())
                .status(DEFAULT_TOURNAMENT_STATUS)
                .build();

        tournament = tournamentRepository.save(tournament);
        log.info("Created tournament id={} format={} organizerId={}", tournament.getId(), format, organizer.getId());
        return mapToTournamentResponseDto(tournament);
    }

    @Transactional(readOnly = true)
    public List<TournamentResponseDto> getAllTournaments(String status, String search) {
        List<TournamentEntity> list = filtered(status, search, org.springframework.data.domain.Pageable.unpaged())
                .getContent();

        Map<Long, Long> teamCounts = loadTeamCounts(list.stream().map(TournamentEntity::getId).toList());
        return list.stream()
                .map(tournament -> mapToTournamentResponseDto(tournament,
                        teamCounts.getOrDefault(tournament.getId(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<TournamentResponseDto> getTournamentsPage(
            String status, String search, int page, int size, String sort, String direction) {
        var pageRequest = PaginationSupport.request(page, size, sort, direction,
                "startDate", "endDate", "name", "status");
        Page<TournamentEntity> tournaments = filtered(status, search,
                pageRequest.withSort(pageRequest.getSort().and(org.springframework.data.domain.Sort.by("id"))));
        Map<Long, Long> teamCounts = loadTeamCounts(tournaments.getContent().stream()
                .map(TournamentEntity::getId).toList());
        return tournaments.map(tournament -> mapToTournamentResponseDto(tournament,
                teamCounts.getOrDefault(tournament.getId(), 0L)));
    }

    private Page<TournamentEntity> filtered(String status, String search, org.springframework.data.domain.Pageable page) {
        String state = status == null ? "" : status.strip().toUpperCase(Locale.ROOT);
        String term = search == null ? "" : search.strip();
        if (!state.isEmpty()) {
            if (!VALID_STATUSES.contains(state)) {
                throw new BadRequestException("Unknown tournament status: " + state);
            }
            return term.isEmpty() ? tournamentRepository.findByStatus(state, page)
                    : tournamentRepository.searchByStatus(state, term, page);
        }
        return term.isEmpty() ? tournamentRepository.findAllBy(page)
                : tournamentRepository.searchTournaments(term, page);
    }

    @Transactional
    public TournamentResponseDto replaceTournament(Long id, TournamentCreateRequest request) {
        TournamentEntity tournament = lockTournament(id);
        SportEntity sport = sportRepository.findById(request.sportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport not found: " + request.sportId()));
        String format = normalizeFormat(request.format());
        validateTournamentRules(request.startDate(), request.endDate(), request.minTeams(), request.maxTeams());

        tournament.setName(request.name().strip());
        tournament.setSport(sport);
        tournament.setFormat(format);
        tournament.setStartDate(request.startDate());
        tournament.setEndDate(request.endDate());
        tournament.setMinTeams(request.minTeams() != null ? request.minTeams() : DEFAULT_MIN_TEAMS);
        tournament.setMaxTeams(request.maxTeams() != null ? request.maxTeams() : DEFAULT_MAX_TEAMS);
        tournament.setDescription(request.description());
        return checkedUpdate(tournament);
    }

    @Transactional
    public TournamentResponseDto updateTournament(Long id, TournamentPatchRequest request) {
        TournamentEntity tournament = lockTournament(id);
        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new BadRequestException("Tournament name cannot be blank");
            }
            tournament.setName(request.getName().trim());
        }
        if (request.getSportId() != null) {
            tournament.setSport(sportRepository.findById(request.getSportId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sport not found: " + request.getSportId())));
        }
        if (request.getFormat() != null) {
            tournament.setFormat(normalizeFormat(request.getFormat()));
        }
        if (request.getStartDate() != null) tournament.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) tournament.setEndDate(request.getEndDate());
        if (request.getMinTeams() != null) tournament.setMinTeams(request.getMinTeams());
        if (request.getMaxTeams() != null) tournament.setMaxTeams(request.getMaxTeams());
        if (request.getDescription() != null) tournament.setDescription(request.getDescription());

        validateTournamentRules(tournament.getStartDate(), tournament.getEndDate(),
                tournament.getMinTeams(), tournament.getMaxTeams());
        return checkedUpdate(tournament);
    }

    @Transactional
    public void deleteTournament(Long id) {
        TournamentEntity tournament = lockTournament(id);
        if (teamRepository.existsByTournamentId(id)
                || fixtureRepository.existsByTournamentId(id)
                || announcementRepository.existsByTournamentId(id)
                || standingRepository.existsByTournamentId(id)) {
            throw new com.sportx.backend.exception.ConflictException(
                    "A tournament with teams, fixtures, standings, or announcements cannot be deleted");
        }
        tournamentRepository.delete(tournament);
        log.info("Deleted empty tournament id={}", id);
    }

    private TournamentResponseDto checkedUpdate(TournamentEntity tournament) {
        long enrolled = teamRepository.countByTournamentId(tournament.getId());
        if (enrolled > tournament.getMaxTeams()) {
            throw new com.sportx.backend.exception.ConflictException(
                    "Maximum capacity cannot be less than the " + enrolled + " registered teams");
        }
        return mapToTournamentResponseDto(tournament, enrolled);
    }

    private TournamentEntity lockTournament(Long id) {
        return tournamentRepository.lockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + id));
    }

    private String normalizeFormat(String value) {
        String format = value.trim().toUpperCase(Locale.ROOT);
        if (!VALID_FORMATS.contains(format)) {
            throw new BadRequestException("Format must be ROUND_ROBIN, KNOCKOUT, or HYBRID");
        }
        return format;
    }

    private void validateTournamentRules(java.time.LocalDate startDate, java.time.LocalDate endDate,
                                         Integer minTeams, Integer maxTeams) {
        if (!TournamentDateValidator.isValidRange(startDate, endDate)) {
            throw new BadRequestException("Tournament end date cannot be before start date");
        }
        int minimum = minTeams == null ? DEFAULT_MIN_TEAMS : minTeams;
        int maximum = maxTeams == null ? DEFAULT_MAX_TEAMS : maxTeams;
        if (minimum > maximum) {
            throw new BadRequestException("Minimum team count cannot exceed maximum team count");
        }
    }

    @Transactional(readOnly = true)
    public TournamentResponseDto getTournamentById(Long id) {
        TournamentEntity tournament = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + id));
        return mapToTournamentResponseDto(tournament);
    }

    @Transactional
    public List<MatchResponseDto> generateFixtures(Long tournamentId) {
        return fixtureGenerationService.generate(tournamentId);
    }

    @Transactional(readOnly = true)
    public TournamentPulseDto getTournamentPulse(Long tournamentId) {
        return tournamentPulseService.getPulse(tournamentId);
    }

    private TournamentResponseDto mapToTournamentResponseDto(TournamentEntity t) {
        return tournamentResponseMapper.toResponse(t, teamRepository.countByTournamentId(t.getId()));
    }

    private TournamentResponseDto mapToTournamentResponseDto(TournamentEntity t, long currentTeamsCount) {
        return tournamentResponseMapper.toResponse(t, currentTeamsCount);
    }

    private Map<Long, Long> loadTeamCounts(List<Long> tournamentIds) {
        if (tournamentIds.isEmpty()) {
            return Map.of();
        }
        return teamRepository.countTeamsByTournamentIds(tournamentIds).stream()
                .collect(Collectors.toMap(TournamentTeamCountProjection::getTournamentId,
                        TournamentTeamCountProjection::getTeamCount));
    }
}
