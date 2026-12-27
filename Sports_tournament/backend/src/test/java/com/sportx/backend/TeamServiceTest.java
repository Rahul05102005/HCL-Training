package com.sportx.backend;

import com.sportx.backend.dto.team.PlayerCreateRequest;
import com.sportx.backend.dto.team.TeamCreateRequest;
import com.sportx.backend.dto.team.TeamResponseDto;
import com.sportx.backend.entity.SportEntity;
import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.entity.TournamentEntity;
import com.sportx.backend.entity.UserEntity;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.exception.ResourceNotFoundException;
import com.sportx.backend.repository.PlayerRepository;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.UserRepository;
import com.sportx.backend.security.UserPrincipal;
import com.sportx.backend.service.TeamResponseMapper;
import com.sportx.backend.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private TournamentRepository tournamentRepository;
    @Mock
    private UserRepository userRepository;

    private TeamService teamService;
    private TournamentEntity tournament;
    private UserEntity manager;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        teamService = new TeamService(
                teamRepository,
                playerRepository,
                tournamentRepository,
                userRepository,
                new TeamResponseMapper()
        );
        SportEntity football = SportEntity.builder().id(1L).name("Football").minSquadSize(11).maxSquadSize(18).build();
        tournament = TournamentEntity.builder().id(1L).name("Super Cup").sport(football).maxTeams(4).build();
        manager = UserEntity.builder().id(5L).username("mgr1").fullName("Coach").build();
        UserPrincipal principal = new UserPrincipal(
                5L, "mgr1", "mgr1@sportx.test", "secret",
                List.of(new SimpleGrantedAuthority("ROLE_TEAM_MANAGER")), true
        );
        auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    void createTeamGeneratesDefaultShortCodeAndEnforcesCapacityLimit() {
        when(tournamentRepository.lockById(1L)).thenReturn(Optional.of(tournament));
        when(userRepository.findById(5L)).thenReturn(Optional.of(manager));
        when(teamRepository.countByTournamentId(1L)).thenReturn(2L);
        when(teamRepository.save(any(TeamEntity.class))).thenAnswer(inv -> {
            TeamEntity t = inv.getArgument(0);
            t.setId(100L);
            return t;
        });

        TeamCreateRequest req = TeamCreateRequest.builder()
                .name("GCT Titans")
                .collegeName("Government College of Technology")
                .tournamentId(1L)
                .build();

        TeamResponseDto created = teamService.createTeam(req, auth);
        assertEquals("GCT", created.getShortName());
        assertEquals("APPROVED", created.getRegistrationStatus());

        when(teamRepository.countByTournamentId(1L)).thenReturn(4L);
        assertThrows(BadRequestException.class, () -> teamService.createTeam(req, auth));
    }

    @Test
    void addPlayerRejectsWhenSquadIsFullAndMissingTeamThrows404() {
        TeamEntity team = TeamEntity.builder()
                .id(10L)
                .name("BIT")
                .shortName("BIT")
                .collegeName("BIT")
                .tournament(tournament)
                .build();
        when(teamRepository.lockById(10L)).thenReturn(Optional.of(team));
        when(playerRepository.countByTeamId(10L)).thenReturn(18L);

        PlayerCreateRequest player = PlayerCreateRequest.builder()
                .fullName("Extra Player")
                .jerseyNumber(99)
                .build();

        assertThrows(BadRequestException.class, () -> teamService.addPlayerToTeam(10L, player));

        when(teamRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> teamService.getTeamById(999L));
    }
}
