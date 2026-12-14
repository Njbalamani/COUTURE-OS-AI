package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "design_revision")
@Getter
@Setter
@NoArgsConstructor
public class DesignRevision extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "garment_id", nullable = false)
    private Garment garment;

    @Column(nullable = false)
    private Integer revisionNumber;

    @Column(nullable = false, length = 240)
    private String summary;

    @Column(columnDefinition = "text")
    private String changesJson;

    @Column(nullable = false)
    private boolean aiGenerated = false;

    @Column(length = 160)
    private String createdBy;
}
