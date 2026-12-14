package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "design_asset")
@Getter
@Setter
@NoArgsConstructor
public class DesignAsset extends TenantEntity {

    public enum AssetType {
        IMAGE, GLB, TEXTURE, REFERENCE, TECH_PACK, DOCUMENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "garment_id")
    private Garment garment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "collection_id")
    private Collection collection;

    @Column(nullable = false, length = 180)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AssetType assetType;

    @Column(length = 500)
    private String url;

    @Column(length = 500)
    private String storageKey;

    @Column(nullable = false)
    private boolean aiGenerated = false;

    @Column(length = 120)
    private String contentType;

    private Long sizeBytes;

    @Column(length = 80)
    private String checksum;

    @Column(length = 160)
    private String uploadedBy;
}
