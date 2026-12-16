package com.sportx.backend.service;

import com.sportx.backend.dto.match.MatchResponseDto;
import com.sportx.backend.entity.FixtureEntity;
import com.sportx.backend.entity.MatchEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.VenueEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ConflictException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.FixtureRepository;
import com.sportx.backend.repository.MatchRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FixtureGenerationService {

    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final FixtureRepository fixtureRepository;
    private final MatchRepository matchRepository;
    private final VenueRepository venueRepository;
    private final MatchResponseMapper matchResponseMapper;

    @Transactional
    public List<MatchResponseDto> generate(Long tournamentId) {
        TournamentEntity tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + tournamentId));
        if (fixtureRepository.existsByTournamentId(tournamentId)) {
            throw new ConflictException("Fixtures have already been generated for this tournament");
        }
        List<TeamEntity> teams = teamRepository.findApprovedTeamsByTournamentId(tournamentId);
        if (teams.size() < 2) {
            throw new BadRequestException("At least two approved teams are required to generate fixtures");
        }

        List<VenueEntity> venues = venueRepository.findByStatus("AVAILABLE");
        if (venues.isEmpty()) {
            venues = venueRepository.findAll();
        }

        List<MatchResponseDto> generatedMatches = new ArrayList<>();
        LocalDateTime scheduledTime = tournament.getStartDate().atTime(9, 30);
        int venueIndex = 0;
        int roundNumber = 1;

        for (int homeIndex = 0; homeIndex < teams.size(); homeIndex++) {
            for (int awayIndex = homeIndex + 1; awayIndex < teams.size(); awayIndex++) {
                TeamEntity homeTeam = teams.get(homeIndex);
                TeamEntity awayTeam = teams.get(awayIndex);
                VenueEntity venue = venues.isEmpty() ? null : venues.get(venueIndex % venues.size());

                FixtureEntity fixture = fixtureRepository.save(FixtureEntity.builder()
                        .tournament(tournament)
                        .homeTeam(homeTeam)
                        .awayTeam(awayTeam)
                        .venue(venue)
                        .scheduledTime(scheduledTime)
                        .roundName("Round " + roundNumber)
                        .status("SCHEDULED")
                        .build());
                MatchEntity match = matchRepository.save(MatchEntity.builder()
                        .fixture(fixture)
                        .homeScore(0)
                        .awayScore(0)
                        .matchStatus("SCHEDULED")
                        .build());
                generatedMatches.add(matchResponseMapper.toMatchResponse(match));

                venueIndex++;
                scheduledTime = scheduledTime.plusHours(3).plusMinutes(30);
                if (scheduledTime.getHour() >= 19) {
                    scheduledTime = scheduledTime.plusDays(1).withHour(9).withMinute(30);
                    roundNumber++;
                }
            }
        }

        tournament.setStatus("ONGOING");
        return generatedMatches;
    }
}
