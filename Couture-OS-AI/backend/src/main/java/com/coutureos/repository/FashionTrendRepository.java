package com.coutureos.repository;

import com.coutureos.domain.FashionTrend;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FashionTrendRepository extends JpaRepository<FashionTrend, Long> {
    List<FashionTrend> findAllByTenantIdOrderByObservedAtDesc(Long tenantId);

    List<FashionTrend> findAllByTenantIdAndSeasonOrderByConfidenceDesc(Long tenantId, String season);

    Optional<FashionTrend> findByIdAndTenantId(Long id, Long tenantId);
}
