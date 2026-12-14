package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_stage")
@Getter
@Setter
@NoArgsConstructor
public class ProductionStage extends TenantEntity {

    public enum Status {
        PENDING, IN_PROGRESS, COMPLETE, BLOCKED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ProductionOrder order;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private Integer sequence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.PENDING;

    @Column(precision = 8, scale = 2)
    private BigDecimal plannedHours;

    @Column(precision = 8, scale = 2)
    private BigDecimal actualHours;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;
}
