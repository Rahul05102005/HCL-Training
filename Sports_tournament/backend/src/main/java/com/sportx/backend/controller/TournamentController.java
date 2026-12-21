package com.sportx.backend.controller;

import com.sportx.backend.dto.common.ApiResponse;
import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.tournament.TournamentCreateRequest;
import com.sportx.backend.dto.tournament.TournamentPatchRequest;
import com.sportx.backend.dto.tournament.TournamentPulseDto;
import com.sportx.backend.dto.tournament.TournamentResponseDto;
import com.sportx.backend.service.TournamentService;
import com.sportx.backend.util.PaginationSupport;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

import java.net.URI;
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
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Created", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<TournamentResponseDto>> createTournament(
            @Valid @RequestBody TournamentCreateRequest request,
            Authentication authentication
    ) {
        TournamentResponseDto response = tournamentService.createTournament(request, authentication);
        return ResponseEntity.created(URI.create("/api/v1/tournaments/" + response.id()))
                .body(ApiResponse.ok("Tournament created successfully", response));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Replace Tournament", description = "Replace the editable tournament fields; the organizer remains unchanged.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Replaced", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<TournamentResponseDto>> replaceTournament(
            @Parameter(description = "Tournament ID") @PathVariable Long id, @Valid @RequestBody TournamentCreateRequest request) {
        TournamentResponseDto response = tournamentService.replaceTournament(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Tournament replaced", response));
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Update Tournament Fields", description = "Update only the tournament fields supplied in the request.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Updated", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<TournamentResponseDto>> updateTournament(
            @Parameter(description = "Tournament ID") @PathVariable Long id, @Valid @RequestBody TournamentPatchRequest request) {
        TournamentResponseDto response = tournamentService.updateTournament(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Tournament updated", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Delete Empty Tournament", description = "Delete a tournament only while it has no teams, fixtures, standings, or announcements.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204",
                    description = "Deleted")
    })
    public ResponseEntity<Void> deleteTournament(@Parameter(description = "Tournament ID") @PathVariable Long id) {
        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List Tournaments", description = "Retrieve paginated list of tournaments with optional status filter, search keyword, and sorting")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Tournament page", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<List<TournamentResponseDto>>> getAllTournaments(
            @Parameter(description = "Optional tournament status filter (UPCOMING, ONGOING, COMPLETED, CANCELLED)")
            @RequestParam(required = false) String status,
            @Parameter(description = "Optional keyword matching tournament name or sport")
            @RequestParam(required = false) String search,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Whitelisted sort field: startDate, endDate, name, or status")
            @RequestParam(defaultValue = "startDate") String sort,
            @Parameter(description = "Sort direction: asc or desc")
            @RequestParam(defaultValue = "asc") String direction
    ) {
        var result = tournamentService.getTournamentsPage(status, search, page, size, sort, direction);
        return new ResponseEntity<>(ApiResponse.ok("Tournaments retrieved", result.getContent()),
                PaginationSupport.headers(result), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Tournament Details", description = "Retrieve detailed information for a specific tournament")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Tournament details", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<TournamentResponseDto>> getTournamentById(@Parameter(description = "Tournament ID") @PathVariable Long id) {
        TournamentResponseDto response = tournamentService.getTournamentById(id);
        return ResponseEntity.ok(ApiResponse.ok("Tournament retrieved", response));
    }

    @PostMapping("/{id}/fixtures/generate")
    @PreAuthorize("@securityEvaluator.isTournamentOwner(authentication, #id)")
    @Operation(summary = "Generate Fixtures", description = "Generates fixtures according to the tournament format for all approved teams (Requires Tournament Owner/Admin)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Generated matches", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Fixtures already exist", content = @io.swagger.v3.oas.annotations.media.Content(
                            mediaType = "application/problem+json", schema = @io.swagger.v3.oas.annotations.media.Schema(
                                    implementation = org.springframework.http.ProblemDetail.class)))
    })
    public ResponseEntity<ApiResponse<List<MatchResponseDto>>> generateFixtures(@Parameter(description = "Tournament ID") @PathVariable Long id) {
        List<MatchResponseDto> fixtures = tournamentService.generateFixtures(id);
        return ResponseEntity.ok(ApiResponse.ok("Fixtures generated successfully", fixtures));
    }

    @GetMapping("/{id}/pulse")
    @Operation(summary = "Tournament Pulse", description = "Aggregates real-time pulse data: live matches, completion rate, leaderboards, and recent alerts")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Tournament pulse", useReturnTypeSchema = true)
    })
    public ResponseEntity<ApiResponse<TournamentPulseDto>> getTournamentPulse(@Parameter(description = "Tournament ID") @PathVariable Long id) {
        TournamentPulseDto pulse = tournamentService.getTournamentPulse(id);
        return ResponseEntity.ok(ApiResponse.ok("Tournament Pulse data retrieved", pulse));
    }
}
