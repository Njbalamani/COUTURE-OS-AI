package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "garment_component")
@Getter
@Setter
@NoArgsConstructor
public class GarmentComponent extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "garment_id", nullable = false)
    private Garment garment;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 80)
    private String componentType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fabric_id")
    private Fabric fabric;

    private Integer quantity = 1;

    @Column(columnDefinition = "text")
    private String notes;
}
