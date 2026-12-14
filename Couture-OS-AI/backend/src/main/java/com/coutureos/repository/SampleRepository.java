package com.coutureos.repository;

import com.coutureos.domain.Sample;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SampleRepository extends JpaRepository<Sample, Long> {
    List<Sample> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Sample> findAllByTenantIdAndCollectionId(Long tenantId, Long collectionId);

    Optional<Sample> findByIdAndTenantId(Long id, Long tenantId);

    long countByTenantIdAndStatus(Long tenantId, Sample.Status status);
}
