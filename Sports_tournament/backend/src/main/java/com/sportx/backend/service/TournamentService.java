package com.sportx.backend.service;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.tournament.*;
import com.sportx.backend.entity.*;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.*;
import com.sportx.backend.util.PaginationSupport;
import com.sportx.backend.security.UserPrincipal;
import org.springframework.data.domain.Page;
import lombok.RequiredArgsConstructor;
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
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final SportRepository sportRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final FixtureRepository fixtureRepository;
    private final AnnouncementRepository announcementRepository;
    private final FixtureGenerationService fixtureGenerationService;
    private final TournamentPulseService tournamentPulseService;
    private final StandingRepository standingRepository;

    @Transactional
    public TournamentResponseDto createTournament(TournamentCreateRequest request, Authentication authentication) {
        SportEntity sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport not found: " + request.getSportId()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserEntity organizer = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Tournament end date cannot be before start date");
        }

        int minTeams = request.getMinTeams() != null ? request.getMinTeams() : 4;
        int maxTeams = request.getMaxTeams() != null ? request.getMaxTeams() : 16;
        if (minTeams > maxTeams) {
            throw new BadRequestException("Minimum team count cannot exceed maximum team count");
        }

        String format = request.getFormat().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("ROUND_ROBIN", "KNOCKOUT", "HYBRID").contains(format)) {
            throw new BadRequestException("Format must be ROUND_ROBIN, KNOCKOUT, or HYBRID");
        }

        TournamentEntity tournament = TournamentEntity.builder()
                .name(request.getName())
                .sport(sport)
                .organizer(organizer)
                .format(format)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .minTeams(minTeams)
                .maxTeams(maxTeams)
                .description(request.getDescription())
                .status("UPCOMING")
                .build();

        tournament = tournamentRepository.save(tournament);
        return mapToTournamentResponseDto(tournament);
    }

    @Transactional(readOnly = true)
    public List<TournamentResponseDto> getAllTournaments(String status, String search) {
        List<TournamentEntity> list;
        if (search != null && !search.trim().isEmpty()) {
            list = tournamentRepository.searchTournaments(search.trim());
        } else if (status != null && !status.trim().isEmpty()) {
            list = tournamentRepository.findByStatus(status.toUpperCase());
        } else {
            list = tournamentRepository.findAllBy();
        }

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
        Page<TournamentEntity> tournaments;
        if (search != null && !search.trim().isEmpty()) {
            tournaments = tournamentRepository.searchTournaments(search.trim(), pageRequest);
        } else if (status != null && !status.trim().isEmpty()) {
            tournaments = tournamentRepository.findByStatus(status.trim().toUpperCase(), pageRequest);
        } else {
            tournaments = tournamentRepository.findAllBy(pageRequest);
        }
        Map<Long, Long> teamCounts = loadTeamCounts(tournaments.getContent().stream()
                .map(TournamentEntity::getId).toList());
        return tournaments.map(tournament -> mapToTournamentResponseDto(tournament,
                teamCounts.getOrDefault(tournament.getId(), 0L)));
    }

    @Transactional
    public TournamentResponseDto replaceTournament(Long id, TournamentCreateRequest request) {
        TournamentEntity tournament = findTournament(id);
        SportEntity sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport not found: " + request.getSportId()));
        String format = normalizeFormat(request.getFormat());
        validateTournamentRules(request.getStartDate(), request.getEndDate(), request.getMinTeams(), request.getMaxTeams());

        tournament.setName(request.getName());
        tournament.setSport(sport);
        tournament.setFormat(format);
        tournament.setStartDate(request.getStartDate());
        tournament.setEndDate(request.getEndDate());
        tournament.setMinTeams(request.getMinTeams() != null ? request.getMinTeams() : 4);
        tournament.setMaxTeams(request.getMaxTeams() != null ? request.getMaxTeams() : 16);
        tournament.setDescription(request.getDescription());
        return mapToTournamentResponseDto(tournament);
    }

    @Transactional
    public TournamentResponseDto updateTournament(Long id, TournamentPatchRequest request) {
        TournamentEntity tournament = findTournament(id);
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
        return mapToTournamentResponseDto(tournament);
    }

    @Transactional
    public void deleteTournament(Long id) {
        TournamentEntity tournament = findTournament(id);
        if (teamRepository.existsByTournamentId(id)
                || fixtureRepository.existsByTournamentId(id)
                || announcementRepository.existsByTournamentId(id)
                || standingRepository.existsByTournamentId(id)) {
            throw new com.sportx.backend.exception.ConflictException(
                    "A tournament with teams, fixtures, standings, or announcements cannot be deleted");
        }
        tournamentRepository.delete(tournament);
    }

    private TournamentEntity findTournament(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + id));
    }

    private String normalizeFormat(String value) {
        String format = value.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("ROUND_ROBIN", "KNOCKOUT", "HYBRID").contains(format)) {
            throw new BadRequestException("Format must be ROUND_ROBIN, KNOCKOUT, or HYBRID");
        }
        return format;
    }

    private void validateTournamentRules(java.time.LocalDate startDate, java.time.LocalDate endDate,
                                         Integer minTeams, Integer maxTeams) {
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("Tournament end date cannot be before start date");
        }
        int minimum = minTeams == null ? 4 : minTeams;
        int maximum = maxTeams == null ? 16 : maxTeams;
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
        return mapToTournamentResponseDto(t, teamRepository.countByTournamentId(t.getId()));
    }

    private TournamentResponseDto mapToTournamentResponseDto(TournamentEntity t, long currentTeamsCount) {
        return TournamentResponseDto.builder()
                .id(t.getId())
                .name(t.getName())
                .sportId(t.getSport().getId())
                .sportName(t.getSport().getName())
                .organizerId(t.getOrganizer().getId())
                .organizerName(t.getOrganizer().getFullName())
                .format(t.getFormat())
                .startDate(t.getStartDate())
                .endDate(t.getEndDate())
                .status(t.getStatus())
                .minTeams(t.getMinTeams())
                .maxTeams(t.getMaxTeams())
                .currentTeamsCount(Math.toIntExact(currentTeamsCount))
                .description(t.getDescription())
                .createdAt(t.getCreatedAt())
                .build();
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
