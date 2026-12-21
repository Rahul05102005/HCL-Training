package com.sportx.backend.repository;

import com.sportx.backend.entity.TournamentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentRepository extends JpaRepository<TournamentEntity, Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from TournamentEntity e where e.id = :id")
    java.util.Optional<TournamentEntity> lockById(@Param("id") Long id);

    @Query("""
            SELECT t FROM TournamentEntity t
            WHERE t.status = :status AND
              (LOWER(t.name) LIKE LOWER(CONCAT('%', :term, '%'))
               OR LOWER(t.sport.name) LIKE LOWER(CONCAT('%', :term, '%')))
            """)
    @EntityGraph(attributePaths = {"sport", "organizer"})
    Page<TournamentEntity> searchByStatus(@Param("status") String status, @Param("term") String term,
                                          Pageable pageable);

    boolean existsByIdAndOrganizerId(Long id, Long organizerId);

    List<TournamentEntity> findByOrganizerId(Long organizerId);

    @EntityGraph(attributePaths = {"sport", "organizer"})
    List<TournamentEntity> findByStatus(String status);

    @EntityGraph(attributePaths = {"sport", "organizer"})
    Page<TournamentEntity> findByStatus(String status, Pageable pageable);

    List<TournamentEntity> findBySportId(Long sportId);

    @Query("SELECT t FROM TournamentEntity t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.sport.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    @EntityGraph(attributePaths = {"sport", "organizer"})
    List<TournamentEntity> searchTournaments(@Param("query") String query);

    @EntityGraph(attributePaths = {"sport", "organizer"})
    List<TournamentEntity> findAllBy();

    @Query("SELECT t FROM TournamentEntity t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.sport.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    @EntityGraph(attributePaths = {"sport", "organizer"})
    Page<TournamentEntity> searchTournaments(@Param("query") String query, Pageable pageable);

    @EntityGraph(attributePaths = {"sport", "organizer"})
    Page<TournamentEntity> findAllBy(Pageable pageable);

    @Query("SELECT COUNT(t) FROM TournamentEntity t WHERE t.status = 'ONGOING'")
    long countOngoingTournaments();

    @Query("SELECT t FROM TournamentEntity t WHERE t.status IN ('UPCOMING', 'ONGOING') ORDER BY t.startDate ASC")
    List<TournamentEntity> findActiveAndUpcomingTournaments();
}
