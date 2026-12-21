package com.sportx.backend.controller;

import com.sportx.backend.dto.common.ApiResponse;
import com.sportx.backend.dto.match.*;
import com.sportx.backend.service.MatchService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/v1", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_PROBLEM_JSON_VALUE})
@RequiredArgsConstructor
@Tag(name = "Matches & Scoring", description = "Endpoints for fixture scheduling, live score updates, timeline events, and match finalization")
public class MatchController {

    private final MatchService matchService;

    @PostMapping(path = "/fixtures", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER') and @securityEvaluator.isTournamentOwner(authentication, #request.tournamentId)")
    @Operation(summary = "Schedule Fixture", description = "Admins and tournament owners can schedule a fixture. The service checks rest periods and venue availability.")
    public ResponseEntity<ApiResponse<FixtureResponseDto>> createFixture(@Valid @RequestBody FixtureCreateRequest request) {
        FixtureResponseDto fixture = matchService.createFixture(request);
        return new ResponseEntity<>(ApiResponse.ok("Fixture scheduled successfully", fixture), HttpStatus.CREATED);
    }

    @GetMapping("/tournaments/{tournamentId}/matches")
    @Operation(summary = "List Tournament Matches", description = "Retrieve scheduled, live, and completed matches for a tournament with optional status filter")
    public ResponseEntity<ApiResponse<List<MatchResponseDto>>> getMatchesByTournament(
            @PathVariable Long tournamentId,
            @Parameter(description = "Optional status filter: SCHEDULED, LIVE, HALF_TIME, COMPLETED, or ABANDONED")
            @RequestParam(required = false) String status,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field: fixture.scheduledTime, matchStatus, or id")
            @RequestParam(defaultValue = "fixture.scheduledTime") String sort,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        var matches = matchService.getMatchesByTournament(tournamentId, status,
                PaginationSupport.request(page, size, sort, direction,
                        "fixture.scheduledTime", "matchStatus", "id"));
        return new ResponseEntity<>(ApiResponse.ok("Matches retrieved", matches.getContent()),
                PaginationSupport.headers(matches), HttpStatus.OK);
    }

    @GetMapping("/matches/live")
    @Operation(summary = "Get Live Matches", description = "Retrieve all matches that are currently in LIVE status")
    public ResponseEntity<ApiResponse<List<MatchResponseDto>>> getLiveMatches(
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field: id, currentMinute, or homeScore") @RequestParam(defaultValue = "id") String sort,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        var matches = matchService.getLiveMatches(PaginationSupport.request(page, size, sort, direction,
                "id", "currentMinute", "homeScore"));
        return new ResponseEntity<>(ApiResponse.ok("Live matches retrieved", matches.getContent()),
                PaginationSupport.headers(matches), HttpStatus.OK);
    }

    @GetMapping("/matches/{id}")
    @Operation(summary = "Get Match Details", description = "Retrieve details and current score of a specific match")
    public ResponseEntity<ApiResponse<MatchResponseDto>> getMatchById(@PathVariable Long id) {
        MatchResponseDto match = matchService.getMatchById(id);
        return ResponseEntity.ok(ApiResponse.ok("Match retrieved", match));
    }

    @PostMapping(path = "/matches/{id}/score-events", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.canScore(authentication, #id)")
    @Operation(summary = "Log Score Event", description = "Admins, tournament owners and assigned referees can record goals, points and cards on an active match.")
    public ResponseEntity<ApiResponse<ScoreEventResponseDto>> addScoreEvent(
            @PathVariable Long id,
            @Valid @RequestBody ScoreEventRequest request
    ) {
        ScoreEventResponseDto event = matchService.addScoreEvent(id, request);
        return new ResponseEntity<>(ApiResponse.ok("Score event recorded", event), HttpStatus.CREATED);
    }

    @GetMapping("/matches/{id}/score-events")
    @Operation(summary = "Get Score Events", description = "Retrieve chronological timeline events for a match")
    public ResponseEntity<ApiResponse<List<ScoreEventResponseDto>>> getScoreEvents(
            @PathVariable Long id,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1–100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field: minuteOccurred, createdAt, or id")
            @RequestParam(defaultValue = "minuteOccurred") String sort,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        var events = matchService.getScoreEvents(id,
                PaginationSupport.request(page, size, sort, direction, "minuteOccurred", "createdAt", "id"));
        return new ResponseEntity<>(ApiResponse.ok("Match events retrieved", events.getContent()),
                PaginationSupport.headers(events), HttpStatus.OK);
    }

    @PostMapping(path = "/matches/{id}/finalize", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("@securityEvaluator.canScore(authentication, #id)")
    @Operation(summary = "Finalize Match", description = "Finalizes the match, locks the scores, marks the winner, and updates standings tables atomically in an ACID transaction")
    public ResponseEntity<ApiResponse<MatchResponseDto>> finalizeMatch(
            @PathVariable Long id,
            @Valid @RequestBody FinalizeMatchRequest request
    ) {
        MatchResponseDto match = matchService.finalizeMatch(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Match finalized and standings updated", match));
    }
}
