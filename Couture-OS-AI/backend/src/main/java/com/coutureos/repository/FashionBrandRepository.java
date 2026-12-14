package com.coutureos.repository;

import com.coutureos.domain.FashionBrand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FashionBrandRepository extends JpaRepository<FashionBrand, Long> {
    List<FashionBrand> findAllByTenantIdOrderByNameAsc(Long tenantId);

    Optional<FashionBrand> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantId(Long tenantId);
}
