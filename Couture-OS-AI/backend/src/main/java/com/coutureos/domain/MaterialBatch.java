package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "material_batch")
@Getter
@Setter
@NoArgsConstructor
public class MaterialBatch extends TenantEntity {

    public enum Status {
        RECEIVED, IN_TESTING, RELEASED, QUARANTINED, CONSUMED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fabric_id", nullable = false)
    private Fabric fabric;

    @Column(nullable = false, length = 80)
    private String batchCode;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantityMeters;

    @Column(length = 80)
    private String originCountry;

    private LocalDate receivedAt;

    @Column(length = 120)
    private String traceabilityCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.RECEIVED;

    @Column(columnDefinition = "text")
    private String notes;
}
