package com.coutureos.repository;

import com.coutureos.domain.MaterialBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaterialBatchRepository extends JpaRepository<MaterialBatch, Long> {
    List<MaterialBatch> findAllByTenantIdOrderByReceivedAtDesc(Long tenantId);

    List<MaterialBatch> findAllByTenantIdAndFabricId(Long tenantId, Long fabricId);

    Optional<MaterialBatch> findByIdAndTenantId(Long id, Long tenantId);
}
