package com.coutureos.repository;

import com.coutureos.domain.SustainabilityRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SustainabilityRecordRepository extends JpaRepository<SustainabilityRecord, Long> {
    List<SustainabilityRecord> findAllByTenantIdOrderByRecordedAtDesc(Long tenantId);

    List<SustainabilityRecord> findAllByTenantIdAndGarmentId(Long tenantId, Long garmentId);

    Optional<SustainabilityRecord> findByIdAndTenantId(Long id, Long tenantId);
}
