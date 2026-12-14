package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "virtual_showroom", uniqueConstraints = @UniqueConstraint(name = "uk_showroom_tenant_slug", columnNames = {"tenant_id", "slug"}))
@Getter
@Setter
@NoArgsConstructor
public class VirtualShowroom extends TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "collection_id", nullable = false)
    private Collection collection;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 80)
    private String slug;

    @Column(columnDefinition = "text")
    private String themeJson;

    @Column(nullable = false)
    private boolean published = false;

    @Column(length = 500)
    private String heroImageUrl;

    @Column(length = 500)
    private String soundtrackUrl;

    @Column(columnDefinition = "text")
    private String description;
}
