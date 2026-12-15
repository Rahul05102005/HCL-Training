package com.sportx.backend.repository;

import com.sportx.backend.entity.ScoreEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

@Repository
public interface ScoreEventRepository extends JpaRepository<ScoreEventEntity, Long> {
    List<ScoreEventEntity> findByMatchIdOrderByMinuteOccurredAsc(Long matchId);

    @EntityGraph(attributePaths = {"team", "player"})
    Page<ScoreEventEntity> findByMatchId(Long matchId, Pageable pageable);
}
