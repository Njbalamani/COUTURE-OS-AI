package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "sample")
@Getter
@Setter
@NoArgsConstructor
public class Sample extends TenantEntity {

    public enum Status {
        REQUESTED, IN_PRODUCTION, RECEIVED, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "collection_id", nullable = false)
    private Collection collection;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "garment_id")
    private Garment garment;

    @Column(nullable = false, length = 80)
    private String sampleCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.REQUESTED;

    private LocalDate dueDate;

    @Column(columnDefinition = "text")
    private String notes;
}
