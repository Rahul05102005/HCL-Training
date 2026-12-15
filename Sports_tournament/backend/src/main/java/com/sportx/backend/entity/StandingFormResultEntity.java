package com.sportx.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "standing_form_results", uniqueConstraints =
        @UniqueConstraint(name = "uq_standing_form_sequence", columnNames = {"standing_id", "sequence_no"}))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StandingFormResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standing_id", nullable = false)
    private StandingEntity standing;

    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(name = "result_code", nullable = false, length = 1)
    private String resultCode;
}
