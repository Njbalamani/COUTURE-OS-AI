package com.coutureos.repository;

import com.coutureos.domain.Garment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GarmentRepository extends JpaRepository<Garment, Long> {
    List<Garment> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Garment> findAllByTenantIdAndCollectionIdOrderByCreatedAtDesc(Long tenantId, Long collectionId);

    Optional<Garment> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByTenantIdAndSkuIgnoreCase(Long tenantId, String sku);

    long countByTenantId(Long tenantId);

    long countByTenantIdAndStatus(Long tenantId, Garment.Status status);

    long countByTenantIdAndAiGeneratedTrue(Long tenantId);
}
