package com.coutureos.repository;

import com.coutureos.domain.DesignAsset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DesignAssetRepository extends JpaRepository<DesignAsset, Long> {
    List<DesignAsset> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<DesignAsset> findAllByTenantIdAndGarmentId(Long tenantId, Long garmentId);

    List<DesignAsset> findAllByTenantIdAndCollectionId(Long tenantId, Long collectionId);

    Optional<DesignAsset> findByIdAndTenantId(Long id, Long tenantId);
}
