package com.coutureos.repository;

import com.coutureos.domain.ProductionOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {
    List<ProductionOrder> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<ProductionOrder> findAllByTenantIdAndGarmentId(Long tenantId, Long garmentId);

    Optional<ProductionOrder> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantIdAndStatus(Long tenantId, ProductionOrder.Status status);

    long countByTenantId(Long tenantId);
}
