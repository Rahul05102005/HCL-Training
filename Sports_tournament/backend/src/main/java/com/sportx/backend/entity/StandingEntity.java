package com.sportx.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Entity
@Table(name = "standings", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tournament_id", "team_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StandingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private TournamentEntity tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private TeamEntity team;

    @Column(nullable = false)
    @Builder.Default
    private Integer played = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer won = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer drawn = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer lost = 0;

    @Column(name = "score_for", nullable = false)
    @Builder.Default
    private Integer scoreFor = 0;

    @Column(name = "score_against", nullable = false)
    @Builder.Default
    private Integer scoreAgainst = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer points = 0;

    @OneToMany(mappedBy = "standing", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceNo ASC")
    @Builder.Default
    private List<StandingFormResultEntity> formResults = new ArrayList<>();

    @Transient
    public String getRecentFormGuide() {
        int firstResult = Math.max(0, formResults.size() - 5);
        StringBuilder form = new StringBuilder();
        for (int index = firstResult; index < formResults.size(); index++) {
            form.append(formResults.get(index).getResultCode());
        }
        return form.toString();
    }

    public void recordFormResult(String resultCode) {
        int sequence = formResults.isEmpty()
                ? 1
                : formResults.get(formResults.size() - 1).getSequenceNo() + 1;
        formResults.add(StandingFormResultEntity.builder()
                .standing(this)
                .sequenceNo(sequence)
                .resultCode(resultCode)
                .build());
    }

    @Transient
    public int getGoalDifference() {
        return (scoreFor != null ? scoreFor : 0) - (scoreAgainst != null ? scoreAgainst : 0);
    }

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }
}
