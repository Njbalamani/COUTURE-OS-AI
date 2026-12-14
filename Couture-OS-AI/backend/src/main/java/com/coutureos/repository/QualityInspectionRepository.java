package com.coutureos.repository;

import com.coutureos.domain.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {
    List<QualityInspection> findAllByTenantIdAndOrderIdOrderByInspectedAtDesc(Long tenantId, Long orderId);

    Optional<QualityInspection> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantIdAndResult(Long tenantId, QualityInspection.Result result);
}
