package com.sportx.backend.security;

import com.sportx.backend.entity.TeamEntity;
import com.sportx.backend.repository.TournamentRepository;
import com.sportx.backend.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("securityEvaluator")
@RequiredArgsConstructor
public class SecurityEvaluator {

    private final TournamentRepository tournamentRepository;
    private final TeamRepository teamRepository;
    private final com.sportx.backend.repository.MatchRepository matches;

    public boolean isTournamentOwner(Authentication authentication, Long tournamentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (!(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }
        return tournamentRepository.existsByIdAndOrganizerId(tournamentId, principal.getId());
    }

    public boolean isTeamManager(Authentication authentication, Long teamId) {
        if (authentication == null || !authentication.isAuthenticated()) return false;
        if (hasRole(authentication, "ROLE_ADMIN")) return true;

        if (!(authentication.getPrincipal() instanceof UserPrincipal principal)) return false;
        if (!hasRole(authentication, "ROLE_PLAYER") && !hasRole(authentication, "ROLE_TEAM_MANAGER")
                && !hasRole(authentication, "ROLE_ORGANIZER")) return false;
        return teamRepository.findById(teamId)
                .map(TeamEntity::getManager)
                .filter(mgr -> mgr != null && Objects.equals(mgr.getId(), principal.getId()))
                .isPresent();
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public boolean canScore(Authentication authentication, Long matchId) {
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        if (!(authentication.getPrincipal() instanceof UserPrincipal caller)) return false;
        return matches.findById(matchId).map(match -> {
            var fixture = match.getFixture();
            if (hasRole(authentication, "ROLE_ORGANIZER")) {
                return fixture.getTournament().getOrganizer().getId().equals(caller.getId());
            }
            return hasRole(authentication, "ROLE_REFEREE") && fixture.getReferee() != null
                    && fixture.getReferee().getId().equals(caller.getId());
        }).orElse(false);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(role));
    }
}
