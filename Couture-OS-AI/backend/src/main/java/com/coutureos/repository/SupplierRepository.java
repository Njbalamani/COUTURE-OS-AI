package com.coutureos.repository;

import com.coutureos.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findAllByTenantIdOrderByNameAsc(Long tenantId);

    Optional<Supplier> findByIdAndTenantId(Long id, Long tenantId);
}
