package com.sportx.backend.service;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.dto.standing.StandingResponseDto;
import com.sportx.backend.dto.tournament.TournamentPulseDto;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.AnnouncementRepository;
import com.sportx.backend.repository.MatchRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TournamentPulseService {

    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final AnnouncementRepository announcementRepository;
    private final StandingService standingService;
    private final MatchResponseMapper matchResponseMapper;

    @Transactional(readOnly = true)
    public TournamentPulseDto getPulse(Long tournamentId) {
        TournamentEntity tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + tournamentId));

        long totalMatches = matchRepository.countByFixtureTournamentId(tournamentId);
        long completed = matchRepository.countByFixtureTournamentIdAndMatchStatus(tournamentId, "COMPLETED");
        long liveCount = matchRepository.countByFixtureTournamentIdAndMatchStatus(tournamentId, "LIVE");
        List<MatchResponseDto> liveMatches = mapMatches(
                matchRepository.findTop5ByFixtureTournamentIdAndMatchStatusOrderByFixtureScheduledTimeAsc(
                        tournamentId, "LIVE"));
        List<MatchResponseDto> upcomingMatches = mapMatches(
                matchRepository.findTop5ByFixtureTournamentIdAndMatchStatusOrderByFixtureScheduledTimeAsc(
                        tournamentId, "SCHEDULED"));
        List<MatchResponseDto> recentResults = mapMatches(
                matchRepository.findTop5ByFixtureTournamentIdAndMatchStatusOrderByIdDesc(tournamentId, "COMPLETED"));

        List<StandingResponseDto> standings = standingService.getStandingsByTournament(tournamentId);
        double completion = totalMatches == 0 ? 0 : (double) completed / totalMatches * 100.0;
        List<String> announcements = announcementRepository
                .findTop4ByTournamentIdOrderByCreatedAtDesc(tournamentId).stream()
                .map(item -> "[" + item.getPriority() + "] " + item.getTitle() + " - " + item.getContent())
                .collect(Collectors.toList());

        return TournamentPulseDto.builder()
                .tournamentId(tournament.getId())
                .tournamentName(tournament.getName())
                .sportName(tournament.getSport().getName())
                .status(tournament.getStatus())
                .totalTeams(Math.toIntExact(teamRepository.countByTournamentId(tournamentId)))
                .totalFixtures(Math.toIntExact(totalMatches))
                .completedMatches(Math.toIntExact(completed))
                .liveMatchesCount(Math.toIntExact(liveCount))
                .completionPercentage(Math.round(completion * 10.0) / 10.0)
                .leaderTeam(standings.isEmpty() ? null : standings.get(0))
                .liveMatches(liveMatches)
                .upcomingMatches(upcomingMatches)
                .recentResults(recentResults)
                .recentAnnouncements(announcements)
                .build();
    }

    private List<MatchResponseDto> mapMatches(List<MatchEntity> matches) {
        return matches.stream().map(matchResponseMapper::toMatchResponse).collect(Collectors.toList());
    }
}
