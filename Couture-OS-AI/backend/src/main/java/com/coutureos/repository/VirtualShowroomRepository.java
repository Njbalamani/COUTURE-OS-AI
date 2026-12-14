package com.coutureos.repository;

import com.coutureos.domain.VirtualShowroom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VirtualShowroomRepository extends JpaRepository<VirtualShowroom, Long> {
    List<VirtualShowroom> findAllByTenantIdOrderByCreatedAtDesc(Long tenantId);

    Optional<VirtualShowroom> findByIdAndTenantId(Long id, Long tenantId);

    Optional<VirtualShowroom> findByTenantIdAndSlug(Long tenantId, String slug);

    Optional<VirtualShowroom> findBySlugAndPublishedTrue(String slug);

    boolean existsBySlug(String slug);
}
