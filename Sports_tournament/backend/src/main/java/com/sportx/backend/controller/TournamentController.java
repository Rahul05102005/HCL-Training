package com.sportx.backend.controller;

import com.sportx.backend.dto.common.ApiResponse;
import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.tournament.TournamentCreateRequest;
import com.sportx.backend.dto.tournament.TournamentPatchRequest;
import com.sportx.backend.dto.tournament.TournamentPulseDto;
import com.sportx.backend.dto.tournament.TournamentResponseDto;
import com.sportx.backend.service.TournamentService;
import com.sportx.backend.util.PaginationSupport;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/tournaments", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_PROBLEM_JSON_VALUE})
@RequiredArgsConstructor
@Tag(name = "Tournaments", description = "Endpoints for creating, managing, and monitoring sports tournaments")
public class TournamentController {

    private final TournamentService tournamentService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    @Operation(summary = "Create Tournament", description = "Create a new tournament (Requires ADMIN or ORGANIZER role)")
    public ResponseEntity<ApiResponse<TournamentResponseDto>> createTournament(
            @Valid @RequestBody TournamentCreateRequest request,
            Authentication authentication
    ) {
        TournamentResponseDto response = tournamentService.createTournament(request, authentication);
        return new ResponseEntity<>(ApiResponse.ok("Tournament created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Replace Tournament", description = "Replace the editable tournament fields; the organizer remains unchanged.")
    public ResponseEntity<ApiResponse<TournamentResponseDto>> replaceTournament(
            @PathVariable Long id, @Valid @RequestBody TournamentCreateRequest request) {
        TournamentResponseDto response = tournamentService.replaceTournament(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Tournament replaced", response));
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Update Tournament Fields", description = "Update only the tournament fields supplied in the request.")
    public ResponseEntity<ApiResponse<TournamentResponseDto>> updateTournament(
            @PathVariable Long id, @Valid @RequestBody TournamentPatchRequest request) {
        TournamentResponseDto response = tournamentService.updateTournament(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Tournament updated", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Delete Empty Tournament", description = "Delete a tournament only while it has no teams, fixtures, standings, or announcements.")
    public ResponseEntity<Void> deleteTournament(@PathVariable Long id) {
        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List Tournaments", description = "Retrieve list of all tournaments with optional status filter or search keyword")
    public ResponseEntity<ApiResponse<List<TournamentResponseDto>>> getAllTournaments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @Parameter(description = "Zero-based page index") @RequestParam(required = false) Integer page,
            @Parameter(description = "Page size (1–100)") @RequestParam(required = false) Integer size,
            @Parameter(description = "Whitelisted sort field: startDate, endDate, name, or status")
            @RequestParam(required = false) String sort,
            @Parameter(description = "Sort direction: asc or desc")
            @RequestParam(required = false) String direction
    ) {
        if (page != null || size != null || sort != null || direction != null) {
            int pageNumber = page == null ? 0 : page;
            int pageSize = size == null ? 20 : size;
            var result = tournamentService.getTournamentsPage(status, search, pageNumber, pageSize,
                    sort == null ? "startDate" : sort, direction == null ? "asc" : direction);
            return new ResponseEntity<>(ApiResponse.ok("Tournaments retrieved", result.getContent()),
                    PaginationSupport.headers(result), HttpStatus.OK);
        }
        List<TournamentResponseDto> response = tournamentService.getAllTournaments(status, search);
        return ResponseEntity.ok(ApiResponse.ok("Tournaments retrieved", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Tournament Details", description = "Retrieve detailed information for a specific tournament")
    public ResponseEntity<ApiResponse<TournamentResponseDto>> getTournamentById(@PathVariable Long id) {
        TournamentResponseDto response = tournamentService.getTournamentById(id);
        return ResponseEntity.ok(ApiResponse.ok("Tournament retrieved", response));
    }

    @PostMapping("/{id}/fixtures/generate")
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Generate Fixtures", description = "Automatically generates Round-Robin fixtures for all approved teams (Requires Tournament Owner/Admin)")
    public ResponseEntity<ApiResponse<List<MatchResponseDto>>> generateFixtures(@PathVariable Long id) {
        List<MatchResponseDto> fixtures = tournamentService.generateFixtures(id);
        return ResponseEntity.ok(ApiResponse.ok("Fixtures generated successfully", fixtures));
    }

    @GetMapping("/{id}/pulse")
    @Operation(summary = "Tournament Pulse", description = "Aggregates real-time pulse data: live matches, completion rate, leaderboards, and recent alerts")
    public ResponseEntity<ApiResponse<TournamentPulseDto>> getTournamentPulse(@PathVariable Long id) {
        TournamentPulseDto pulse = tournamentService.getTournamentPulse(id);
        return ResponseEntity.ok(ApiResponse.ok("Tournament Pulse data retrieved", pulse));
    }
}
