package com.sportx.backend.repository;

import com.sportx.backend.entity.PlayerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<PlayerEntity, Long> {

    List<PlayerEntity> findByTeamId(Long teamId);

    @EntityGraph(attributePaths = "team")
    Page<PlayerEntity> findByTeamId(Long teamId, Pageable pageable);

    @Query("""
            SELECT p FROM PlayerEntity p
            WHERE p.team.id = :teamId
              AND (:eligible IS NULL OR p.isEligible = :eligible)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(p.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.position, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.studentRollNo, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    @EntityGraph(attributePaths = "team")
    Page<PlayerEntity> searchByTeamId(
            @Param("teamId") Long teamId,
            @Param("search") String search,
            @Param("eligible") Boolean eligible,
            Pageable pageable
    );

    long countByTeamIdAndIsEligibleTrue(Long teamId);

    long countByTeamId(Long teamId);

    @Query("SELECT p.team.id AS teamId, COUNT(p) AS playerCount FROM PlayerEntity p WHERE p.team.id IN :teamIds GROUP BY p.team.id")
    List<TeamPlayerCountProjection> countPlayersByTeamIds(@Param("teamIds") List<Long> teamIds);
}
