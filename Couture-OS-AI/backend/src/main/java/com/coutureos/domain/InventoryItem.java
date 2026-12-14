package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "inventory_item")
@Getter
@Setter
@NoArgsConstructor
public class InventoryItem extends TenantEntity {

    public enum Kind {
        FABRIC, GARMENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Kind kind;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fabric_id")
    private Fabric fabric;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "garment_id")
    private Garment garment;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal quantity;

    @Column(length = 20)
    private String unit = "m";

    @Column(precision = 14, scale = 2)
    private BigDecimal reorderPoint;
}
