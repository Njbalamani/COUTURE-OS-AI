package com.coutureos.repository;

import com.coutureos.domain.ProductionStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductionStageRepository extends JpaRepository<ProductionStage, Long> {
    List<ProductionStage> findAllByTenantIdAndOrderIdOrderBySequenceAsc(Long tenantId, Long orderId);

    Optional<ProductionStage> findByIdAndTenantId(Long id, Long tenantId);
}
