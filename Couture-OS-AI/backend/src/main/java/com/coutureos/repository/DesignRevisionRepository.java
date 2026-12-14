package com.coutureos.repository;

import com.coutureos.domain.DesignRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DesignRevisionRepository extends JpaRepository<DesignRevision, Long> {
    List<DesignRevision> findAllByTenantIdAndGarmentIdOrderByRevisionNumberDesc(Long tenantId, Long garmentId);

    Optional<DesignRevision> findTopByTenantIdAndGarmentIdOrderByRevisionNumberDesc(Long tenantId, Long garmentId);

    Optional<DesignRevision> findByIdAndTenantId(Long id, Long tenantId);
}
