package com.sportx.backend.repository;

import com.sportx.backend.entity.TeamEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<TeamEntity, Long> {

    List<TeamEntity> findByTournamentId(Long tournamentId);

    @EntityGraph(attributePaths = {"tournament", "tournament.sport", "manager"})
    Page<TeamEntity> findByTournamentId(Long tournamentId, Pageable pageable);

    @Query("""
            SELECT t FROM TeamEntity t
            WHERE t.tournament.id = :tournamentId
              AND (LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(t.collegeName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(t.shortName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    @EntityGraph(attributePaths = {"tournament", "tournament.sport", "manager"})
    Page<TeamEntity> searchByTournamentId(
            @Param("tournamentId") Long tournamentId,
            @Param("search") String search,
            Pageable pageable
    );

    List<TeamEntity> findByManagerId(Long managerId);

    long countByTournamentId(Long tournamentId);

    @Query("SELECT t.tournament.id AS tournamentId, COUNT(t) AS teamCount FROM TeamEntity t WHERE t.tournament.id IN :tournamentIds GROUP BY t.tournament.id")
    List<TournamentTeamCountProjection> countTeamsByTournamentIds(@Param("tournamentIds") List<Long> tournamentIds);

    boolean existsByTournamentId(Long tournamentId);

    @Query("SELECT t FROM TeamEntity t WHERE t.tournament.id = :tournamentId AND t.registrationStatus = 'APPROVED'")
    List<TeamEntity> findApprovedTeamsByTournamentId(@Param("tournamentId") Long tournamentId);
}
