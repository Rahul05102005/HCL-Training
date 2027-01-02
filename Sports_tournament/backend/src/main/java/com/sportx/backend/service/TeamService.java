package com.sportx.backend.service;

import com.sportx.backend.dto.team.*;
import com.sportx.backend.entity.PlayerEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.PlayerRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.UserRepository;
import com.sportx.backend.repository.TeamPlayerCountProjection;
import com.sportx.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamService {

    private static final int DEFAULT_SHORT_NAME_LENGTH = 3;
    private static final String DEFAULT_REGISTRATION_STATUS = "APPROVED";

    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;
    private final TeamResponseMapper teamResponseMapper;

    @Transactional
    public TeamResponseDto createTeam(TeamCreateRequest request, Authentication authentication) {
        TournamentEntity tournament = tournamentRepository.lockById(request.getTournamentId())
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + request.getTournamentId()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserEntity manager = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));

        long teamCount = teamRepository.countByTournamentId(tournament.getId());
        if (tournament.getMaxTeams() != null && teamCount >= tournament.getMaxTeams()) {
            throw new BadRequestException("Tournament has reached maximum capacity of " + tournament.getMaxTeams() + " teams.");
        }

        String name = request.getName().strip();
        String code = request.getShortName();
        if (code == null || code.isBlank()) {
            int end = name.offsetByCodePoints(0, Math.min(DEFAULT_SHORT_NAME_LENGTH, name.codePointCount(0, name.length())));
            code = name.substring(0, end).toUpperCase(java.util.Locale.ROOT);
        }
        TeamEntity team = TeamEntity.builder()
                .name(name)
                .shortName(code.strip())
                .collegeName(request.getCollegeName().strip())
                .tournament(tournament)
                .manager(manager)
                .logoUrl(request.getLogoUrl())
                .registrationStatus(DEFAULT_REGISTRATION_STATUS)
                .build();

        team = teamRepository.save(team);
        log.info("Registered team id={} shortName={} for tournamentId={}", team.getId(), team.getShortName(), tournament.getId());
        return mapToTeamResponseDto(team);
    }

    @Transactional(readOnly = true)
    public Page<TeamResponseDto> getTeamsByTournament(Long tournamentId, Pageable pageable) {
        return getTeamsByTournament(tournamentId, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<TeamResponseDto> getTeamsByTournament(Long tournamentId, String search, Pageable pageable) {
        if (!tournamentRepository.existsById(tournamentId)) {
            throw new ResourceNotFoundException("Tournament not found: " + tournamentId);
        }
        Page<TeamEntity> teams = (search != null && !search.isBlank())
                ? teamRepository.searchByTournamentId(tournamentId, search.trim(), pageable)
                : teamRepository.findByTournamentId(tournamentId, pageable);
        List<Long> teamIds = teams.getContent().stream().map(TeamEntity::getId).toList();
        List<TeamPlayerCountProjection> counts = teamIds.isEmpty()
                ? List.of()
                : playerRepository.countPlayersByTeamIds(teamIds);
        java.util.Map<Long, Long> playerCounts = counts.stream()
                .collect(Collectors.toMap(TeamPlayerCountProjection::getTeamId, TeamPlayerCountProjection::getPlayerCount));
        return teams.map(team -> mapToTeamResponseDto(team, playerCounts.getOrDefault(team.getId(), 0L)));
    }

    @Transactional(readOnly = true)
    public TeamResponseDto getTeamById(Long teamId) {
        TeamEntity team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: " + teamId));
        return mapToTeamResponseDto(team);
    }

    @Transactional
    public PlayerResponseDto addPlayerToTeam(Long teamId, PlayerCreateRequest request) {
        TeamEntity team = teamRepository.lockById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: " + teamId));

        int maxSquad = team.getTournament().getSport().getMaxSquadSize();
        long currentSquadCount = playerRepository.countByTeamId(teamId);

        if (currentSquadCount >= maxSquad) {
            throw new BadRequestException("Cannot add player. Maximum squad limit of " + maxSquad + " reached for " + team.getTournament().getSport().getName());
        }
        if (request.getJerseyNumber() != null
                && playerRepository.existsByTeamIdAndJerseyNumber(teamId, request.getJerseyNumber())) {
            log.warn("Player registration rejected for duplicate jersey teamId={} jerseyNumber={}",
                    teamId, request.getJerseyNumber());
            throw new ConflictException("Jersey number " + request.getJerseyNumber() + " is already assigned in this team");
        }

        PlayerEntity player = PlayerEntity.builder()
                .team(team)
                .fullName(request.getFullName().strip())
                .jerseyNumber(request.getJerseyNumber())
                .position(request.getPosition())
                .studentRollNo(request.getStudentRollNo())
                .contactEmail(request.getContactEmail())
                .isEligible(true)
                .isCaptain(Boolean.TRUE.equals(request.getIsCaptain()))
                .build();

        player = playerRepository.save(player);
        log.info("Added player id={} jersey={} to teamId={}", player.getId(), player.getJerseyNumber(), teamId);
        return mapToPlayerResponseDto(player);
    }

    @Transactional(readOnly = true)
    public Page<PlayerResponseDto> getPlayersByTeam(Long teamId, Pageable pageable) {
        return getPlayersByTeam(teamId, null, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<PlayerResponseDto> getPlayersByTeam(Long teamId, String search, Boolean eligible, Pageable pageable) {
        if (!teamRepository.existsById(teamId)) {
            throw new ResourceNotFoundException("Team not found: " + teamId);
        }
        String normalizedSearch = search == null ? null : search.trim();
        Page<PlayerEntity> players = (normalizedSearch != null && !normalizedSearch.isEmpty()) || eligible != null
                ? playerRepository.searchByTeamId(teamId, normalizedSearch, eligible, pageable)
                : playerRepository.findByTeamId(teamId, pageable);
        return players.map(teamResponseMapper::toPlayerResponse);
    }

    private TeamResponseDto mapToTeamResponseDto(TeamEntity team) {
        long count = playerRepository.countByTeamId(team.getId());
        return teamResponseMapper.toTeamResponse(team, count);
    }

    private TeamResponseDto mapToTeamResponseDto(TeamEntity team, long count) {
        return teamResponseMapper.toTeamResponse(team, count);
    }

    private PlayerResponseDto mapToPlayerResponseDto(PlayerEntity player) {
        return teamResponseMapper.toPlayerResponse(player);
    }
}
