package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "supplier")
@Getter
@Setter
@NoArgsConstructor
public class Supplier extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 80)
    private String country;

    @Column(length = 180)
    private String contactEmail;

    @Column(length = 60)
    private String phone;

    @Column(columnDefinition = "text")
    private String certifications;

    private Double rating;

    private Integer sustainabilityScore;
}
