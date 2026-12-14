package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sustainability_record")
@Getter
@Setter
@NoArgsConstructor
public class SustainabilityRecord extends TenantEntity {

    public enum RecordType {
        REUSE, REPAIR, RECYCLE, MATERIAL_RECOVERY, DISPOSAL
    }

    public enum Status {
        LOGGED, VERIFIED, CLOSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "garment_id")
    private Garment garment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private RecordType recordType;

    @Column(precision = 12, scale = 3)
    private BigDecimal materialRecoveredKg;

    @Column(precision = 12, scale = 3)
    private BigDecimal co2SavedKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.LOGGED;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(length = 160)
    private String partnerName;

    private LocalDate recordedAt = LocalDate.now();
}
