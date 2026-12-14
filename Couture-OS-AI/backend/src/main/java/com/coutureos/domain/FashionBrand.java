package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fashion_brand")
@Getter
@Setter
@NoArgsConstructor
public class FashionBrand extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 200)
    private String tagline;

    @Column(columnDefinition = "text")
    private String story;

    @Column(length = 500)
    private String logoUrl;

    private Integer foundedYear;
}
