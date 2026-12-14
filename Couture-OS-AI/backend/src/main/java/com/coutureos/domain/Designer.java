package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "designer")
@Getter
@Setter
@NoArgsConstructor
public class Designer extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private FashionBrand brand;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(length = 180)
    private String email;

    @Column(columnDefinition = "text")
    private String bio;

    @Column(length = 120)
    private String specialty;
}
