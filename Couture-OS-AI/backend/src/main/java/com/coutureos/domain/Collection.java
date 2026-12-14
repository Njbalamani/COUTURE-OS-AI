package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "collection")
@Getter
@Setter
@NoArgsConstructor
public class Collection extends TenantEntity {

    public enum LifecycleStatus {
        CONCEPT, DEVELOPMENT, SAMPLING, APPROVED, IN_PRODUCTION, RELEASED, ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private FashionBrand brand;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 40)
    private String season;

    @Column(name = "release_year", nullable = false)
    private Integer year;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 400)
    private String heroTagline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private LifecycleStatus lifecycleStatus = LifecycleStatus.CONCEPT;

    @Column(columnDefinition = "text")
    private String paletteJson;

    @Column(length = 500)
    private String coverImageUrl;
}
