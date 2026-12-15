package com.sportx.backend.service;

import com.sportx.backend.dto.match.FixtureResponseDto;
import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.match.ScoreEventResponseDto;
import com.sportx.backend.entity.FixtureEntity;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.ScoreEventEntity;
import org.springframework.stereotype.Component;

@Component
public class MatchResponseMapper {

    public MatchResponseDto toMatchResponse(MatchEntity match) {
        FixtureEntity fixture = match.getFixture();
        boolean isDraw = match.getHomeScore().equals(match.getAwayScore());
        var winner = isDraw ? null : match.getHomeScore() > match.getAwayScore()
                ? fixture.getHomeTeam() : fixture.getAwayTeam();
        return MatchResponseDto.builder()
                .id(match.getId())
                .fixtureId(fixture.getId())
                .tournamentId(fixture.getTournament().getId())
                .tournamentName(fixture.getTournament().getName())
                .homeTeamId(fixture.getHomeTeam().getId())
                .homeTeamName(fixture.getHomeTeam().getName())
                .homeCollegeName(fixture.getHomeTeam().getCollegeName())
                .awayTeamId(fixture.getAwayTeam().getId())
                .awayTeamName(fixture.getAwayTeam().getName())
                .awayCollegeName(fixture.getAwayTeam().getCollegeName())
                .homeScore(match.getHomeScore())
                .awayScore(match.getAwayScore())
                .matchStatus(match.getMatchStatus())
                .currentMinute(match.getCurrentMinute())
                .scheduledTime(fixture.getScheduledTime())
                .venueName(fixture.getVenue() != null ? fixture.getVenue().getName() : "TBD")
                .venueLocation(fixture.getVenue() != null ? fixture.getVenue().getLocation() : "TBD")
                .refereeName(fixture.getReferee() != null ? fixture.getReferee().getFullName() : "Unassigned")
                .roundName(fixture.getRoundName())
                .winnerTeamId(winner != null ? winner.getId() : null)
                .winnerTeamName(winner != null ? winner.getName() : null)
                .isDraw(isDraw)
                .notes(match.getNotes())
                .build();
    }

    public FixtureResponseDto toFixtureResponse(FixtureEntity fixture) {
        return FixtureResponseDto.builder()
                .id(fixture.getId())
                .tournamentId(fixture.getTournament().getId())
                .tournamentName(fixture.getTournament().getName())
                .homeTeamId(fixture.getHomeTeam().getId())
                .homeTeamName(fixture.getHomeTeam().getName())
                .awayTeamId(fixture.getAwayTeam().getId())
                .awayTeamName(fixture.getAwayTeam().getName())
                .venueId(fixture.getVenue() != null ? fixture.getVenue().getId() : null)
                .venueName(fixture.getVenue() != null ? fixture.getVenue().getName() : "TBD")
                .refereeId(fixture.getReferee() != null ? fixture.getReferee().getId() : null)
                .refereeName(fixture.getReferee() != null ? fixture.getReferee().getFullName() : "Unassigned")
                .scheduledTime(fixture.getScheduledTime())
                .roundName(fixture.getRoundName())
                .status(fixture.getStatus())
                .build();
    }

    public ScoreEventResponseDto toScoreEventResponse(ScoreEventEntity event) {
        return ScoreEventResponseDto.builder()
                .id(event.getId())
                .matchId(event.getMatch().getId())
                .teamId(event.getTeam().getId())
                .teamName(event.getTeam().getName())
                .playerId(event.getPlayer() != null ? event.getPlayer().getId() : null)
                .playerName(event.getPlayer() != null ? event.getPlayer().getFullName() : null)
                .jerseyNumber(event.getPlayer() != null ? event.getPlayer().getJerseyNumber() : null)
                .eventType(event.getEventType())
                .minuteOccurred(event.getMinuteOccurred())
                .extraInfo(event.getExtraInfo())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
