package com.coutureos.repository;

import com.coutureos.domain.Fabric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FabricRepository extends JpaRepository<Fabric, Long> {
    List<Fabric> findAllByTenantIdOrderByNameAsc(Long tenantId);

    List<Fabric> findAllByTenantIdAndSupplierId(Long tenantId, Long supplierId);

    Optional<Fabric> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantId(Long tenantId);
}
