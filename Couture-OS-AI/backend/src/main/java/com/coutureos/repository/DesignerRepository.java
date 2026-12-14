package com.coutureos.repository;

import com.coutureos.domain.Designer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DesignerRepository extends JpaRepository<Designer, Long> {
    List<Designer> findAllByTenantIdOrderByFullNameAsc(Long tenantId);

    List<Designer> findAllByTenantIdAndBrandId(Long tenantId, Long brandId);

    Optional<Designer> findByIdAndTenantId(Long id, Long tenantId);
}
