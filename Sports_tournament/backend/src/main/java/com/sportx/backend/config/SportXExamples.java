package com.sportx.backend.config;

import io.swagger.v3.oas.models.Operation;
import java.util.List;
import java.util.Map;

/** Examples are documentation only. Substitute IDs and dates from the running database. */
final class SportXExamples {
    private static final Map<String, Object> CUP = Map.of("name", "Winter Cup", "sportId", 1,
            "format", "ROUND_ROBIN", "startDate", "2035-01-10", "endDate", "2035-01-15",
            "minTeams", 4, "maxTeams", 8);
    private static final Map<String, Object> USER = Map.of("id", 2, "username", "organizer1",
            "email", "organizer@example.org", "fullName", "Ravi Kumar", "role", "ROLE_ORGANIZER");
    private static final Map<String, Object> MATCH = Map.of("id", 3, "tournamentId", 1,
            "homeTeamName", "Titans", "awayTeamName", "Lions", "homeScore", 1, "awayScore", 0, "matchStatus", "LIVE");

    static void apply(Operation operation, String name) {
        if (operation.getRequestBody() != null && operation.getRequestBody().getContent() != null) {
            var json = operation.getRequestBody().getContent().get("application/json");
            if (json != null && request(name) != null) json.setExample(request(name));
        }
        Object data = response(name);
        if (data == null) return;
        operation.getResponses().forEach((code, result) -> {
            if (!code.startsWith("2") || result.getContent() == null) return;
            var json = result.getContent().get("application/json");
            if (json != null) json.setExample(Map.of("success", true, "message", "Success",
                    "data", data, "timestamp", "2035-01-10T10:00:00"));
        });
    }

    private static Object request(String name) {
        return switch (name) {
            case "login" -> Map.of("username", "organizer1", "password", "your-local-password");
            case "googleLogin" -> Map.of("credential", "paste-google-id-token");
            case "register" -> Map.of("username", "reader1", "email", "reader@example.org",
                    "fullName", "Review Reader", "password", "replace-this-example", "role", "ROLE_VIEWER");
            case "refresh", "logout" -> Map.of("refreshToken", "paste-current-refresh-token");
            case "changeRole" -> Map.of("role", "ROLE_TEAM_MANAGER");
            case "createTournament", "replaceTournament" -> CUP;
            case "updateTournament" -> Map.of("name", "Winter Cup Finals");
            case "createTeam" -> Map.of("name", "Titans", "collegeName", "City College", "tournamentId", 1);
            case "addPlayer" -> Map.of("fullName", "Sam Rao", "jerseyNumber", 10, "position", "Forward");
            case "createFixture" -> Map.of("tournamentId", 1, "homeTeamId", 1, "awayTeamId", 2,
                    "venueId", 1, "refereeId", 3, "scheduledTime", "2035-01-11T10:00:00", "roundName", "Round 1");
            case "addScoreEvent" -> Map.of("teamId", 1, "minuteOccurred", 12, "eventType", "GOAL");
            case "finalizeMatch" -> Map.of("homeScore", 2, "awayScore", 1, "notes", "Full time");
            default -> null;
        };
    }

    private static Object response(String name) {
        var cup = Map.of("id", 1, "name", "Winter Cup", "sportId", 1, "status", "UPCOMING");
        var team = Map.of("id", 1, "name", "Titans", "tournamentId", 1, "registrationStatus", "APPROVED");
        var player = Map.of("id", 4, "fullName", "Sam Rao", "teamId", 1, "jerseyNumber", 10);
        var event = Map.of("id", 8, "matchId", 3, "eventType", "GOAL", "minuteOccurred", 12);
        return switch (name) {
            case "login", "refresh", "googleLogin", "register" -> Map.of("accessToken", "<access-token>",
                    "refreshToken", "<refresh-token>", "tokenType", "Bearer", "expiresIn", 300, "user", USER);
            case "getCurrentUser" -> USER;
            case "getAllSports" -> List.of(Map.of("id", 1, "name", "Football", "category", "TEAM"));
            case "getAllVenues" -> List.of(Map.of("id", 1, "name", "Main Ground", "capacity", 500));
            case "createTournament", "replaceTournament", "getTournamentById" -> cup;
            case "updateTournament" -> Map.of("id", 1, "name", "Winter Cup Finals");
            case "getAllTournaments" -> List.of(cup);
            case "getTournamentPulse" -> Map.of("tournamentId", 1, "totalTeams", 4, "totalFixtures", 6, "completedMatches", 3);
            case "createTeam", "getTeamById" -> team;
            case "getTeamsByTournament" -> List.of(team);
            case "addPlayer" -> player;
            case "getPlayersByTeam" -> List.of(player);
            case "createFixture" -> Map.of("id", 7, "tournamentId", 1, "status", "SCHEDULED");
            case "generateFixtures" -> List.of(Map.of("id", 3, "fixtureId", 7, "matchStatus", "SCHEDULED"));
            case "getMatchesByTournament", "getLiveMatches" -> List.of(MATCH);
            case "getMatchById" -> MATCH;
            case "finalizeMatch" -> Map.of("id", 3, "matchStatus", "COMPLETED", "homeScore", 2, "awayScore", 1);
            case "addScoreEvent" -> event;
            case "getScoreEvents" -> List.of(event);
            case "getStandings" -> List.of(Map.of("rank", 1, "teamName", "Titans", "points", 9));
            default -> null;
        };
    }
}
