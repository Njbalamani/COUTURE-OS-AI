package com.coutureos.repository;

import com.coutureos.domain.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollectionRepository extends JpaRepository<Collection, Long> {
    List<Collection> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Collection> findAllByTenantIdAndBrandIdOrderByYearDesc(Long tenantId, Long brandId);

    Optional<Collection> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantId(Long tenantId);
}
