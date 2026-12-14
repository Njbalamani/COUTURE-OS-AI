package com.coutureos.repository;

import com.coutureos.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
    Optional<Tenant> findBySlug(String slug);

    Optional<Tenant> findByIdAndStatus(Long id, String status);
}
