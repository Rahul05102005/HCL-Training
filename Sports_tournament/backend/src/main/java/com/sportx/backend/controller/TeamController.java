package com.sportx.backend.controller;

import com.sportx.backend.dto.common.ApiResponse;
import com.sportx.backend.dto.team.*;
import com.sportx.backend.service.TeamService;
import com.sportx.backend.util.PaginationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;

@RestController
@RequestMapping(path = "/api/v1", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_PROBLEM_JSON_VALUE})
@RequiredArgsConstructor
@Tag(name = "Teams & Players", description = "Endpoints for team registration, squad validation, and roster management")
public class TeamController {

    private final TeamService teamService;
    private final com.sportx.backend.security.SecurityEvaluator securityEvaluator;

    @PostMapping(path = "/teams", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','TEAM_MANAGER','PLAYER')")
    @Operation(summary = "Register Team", description = "Register a college sports team for a tournament")
    public ResponseEntity<ApiResponse<TeamResponseDto>> createTeam(
            @Valid @RequestBody TeamCreateRequest request,
            Authentication authentication
    ) {
        TeamResponseDto response = teamService.createTeam(request, authentication);
        return new ResponseEntity<>(ApiResponse.ok("Team registered successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/tournaments/{tournamentId}/teams")
    @Operation(summary = "List Tournament Teams", description = "Retrieve registered teams for a tournament with optional search filter and pagination")
    public ResponseEntity<ApiResponse<java.util.List<TeamResponseDto>>> getTeamsByTournament(
            @PathVariable Long tournamentId,
            @Parameter(description = "Optional keyword matching team name, short code, or college name")
            @RequestParam(required = false) String search,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field: name, createdAt, or id") @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        Page<TeamResponseDto> teams = teamService.getTeamsByTournament(tournamentId, search,
                PaginationSupport.request(page, size, sort, direction, "name", "createdAt", "id"));
        return new ResponseEntity<>(ApiResponse.ok("Teams retrieved", teams.getContent()),
                PaginationSupport.headers(teams), org.springframework.http.HttpStatus.OK);
    }

    @GetMapping("/teams/{id}")
    @Operation(summary = "Get Team Details", description = "Retrieve details and squad status of a specific team")
    public ResponseEntity<ApiResponse<TeamResponseDto>> getTeamById(@PathVariable Long id) {
        TeamResponseDto team = teamService.getTeamById(id);
        return ResponseEntity.ok(ApiResponse.ok("Team retrieved", team));
    }

    @PostMapping(path = "/teams/{id}/players", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.isTeamManager(authentication, #id)")
    @Operation(summary = "Add Player to Team", description = "Add a new player to the team roster with squad size checks")
    public ResponseEntity<ApiResponse<PlayerResponseDto>> addPlayer(
            @PathVariable Long id,
            @Valid @RequestBody PlayerCreateRequest request
    ) {
        PlayerResponseDto response = teamService.addPlayerToTeam(id, request);
        return new ResponseEntity<>(ApiResponse.ok("Player added to roster successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/teams/{id}/players")
    @Operation(summary = "Get Team Players", description = "Retrieve players in the team squad with optional search, eligibility filter, and pagination")
    public ResponseEntity<ApiResponse<java.util.List<PlayerResponseDto>>> getPlayersByTeam(
            @PathVariable Long id,
            @Parameter(description = "Optional keyword matching player name or position")
            @RequestParam(required = false) String search,
            @Parameter(description = "Optional eligibility filter (true or false)")
            @RequestParam(required = false) Boolean eligible,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field: fullName, jerseyNumber, or id") @RequestParam(defaultValue = "jerseyNumber") String sort,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction,
            org.springframework.security.core.Authentication authentication) {
        Page<PlayerResponseDto> players = teamService.getPlayersByTeam(id, search, eligible,
                PaginationSupport.request(page, size, sort, direction, "fullName", "jerseyNumber", "id"));
        if (!securityEvaluator.isTeamManager(authentication, id)) {
            players.forEach(player -> {
                player.setStudentRollNo(null);
                player.setContactEmail(null);
            });
        }
        return new ResponseEntity<>(ApiResponse.ok("Players retrieved", players.getContent()),
                PaginationSupport.headers(players), org.springframework.http.HttpStatus.OK);
    }
}
