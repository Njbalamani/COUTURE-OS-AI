package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "quality_inspection")
@Getter
@Setter
@NoArgsConstructor
public class QualityInspection extends TenantEntity {

    public enum Result {
        PASS, FAIL, CONDITIONAL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ProductionOrder order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stage_id")
    private ProductionStage stage;

    @Column(nullable = false, length = 80)
    private String inspectionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Result result;

    @Column(nullable = false)
    private Integer defectsFound = 0;

    @Column(length = 120)
    private String inspector;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(nullable = false)
    private LocalDateTime inspectedAt = LocalDateTime.now();
}
