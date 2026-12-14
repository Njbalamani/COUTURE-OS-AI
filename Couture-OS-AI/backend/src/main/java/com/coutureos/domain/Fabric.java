package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "fabric")
@Getter
@Setter
@NoArgsConstructor
public class Fabric extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 80)
    private String sku;

    @Column(length = 240)
    private String composition;

    private Integer weightGsm;

    @Column(precision = 10, scale = 2)
    private BigDecimal pricePerMeter;

    @Column(length = 16)
    private String colorHex;

    @Column(columnDefinition = "text")
    private String propertiesJson;

    private Integer sustainabilityScore;

    @Column(columnDefinition = "text")
    private String careInstructions;

    private Integer stretchPercent;
}
