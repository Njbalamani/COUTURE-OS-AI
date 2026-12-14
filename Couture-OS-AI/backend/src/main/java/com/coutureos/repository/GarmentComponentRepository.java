package com.coutureos.repository;

import com.coutureos.domain.GarmentComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GarmentComponentRepository extends JpaRepository<GarmentComponent, Long> {
    List<GarmentComponent> findAllByTenantIdAndGarmentIdOrderByIdAsc(Long tenantId, Long garmentId);

    Optional<GarmentComponent> findByIdAndTenantId(Long id, Long tenantId);
}
