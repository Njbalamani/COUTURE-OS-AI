package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "garment", uniqueConstraints = @UniqueConstraint(name = "uk_garment_tenant_sku", columnNames = {"tenant_id", "sku"}))
@Getter
@Setter
@NoArgsConstructor
public class Garment extends TenantEntity {

    public enum Status {
        AI_CONCEPT, DRAFT, IN_REVIEW, SAMPLE, APPROVED, IN_PRODUCTION, ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "collection_id", nullable = false)
    private Collection collection;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "designer_id")
    private Designer designer;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 80)
    private String sku;

    @Column(length = 80)
    private String category;

    @Column(length = 80)
    private String silhouette;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.DRAFT;

    @Column(nullable = false)
    private boolean aiGenerated = false;

    @Column(length = 500)
    private String glbUrl;

    @Column(length = 80)
    private String colorway;

    @Column(columnDefinition = "text")
    private String paletteJson;

    @Column(precision = 12, scale = 2)
    private BigDecimal sellPrice;
}
