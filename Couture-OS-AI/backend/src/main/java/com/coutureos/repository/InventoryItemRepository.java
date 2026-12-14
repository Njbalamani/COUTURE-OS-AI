package com.coutureos.repository;

import com.coutureos.domain.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findAllByTenantIdOrderByLocationAsc(Long tenantId);

    Optional<InventoryItem> findByIdAndTenantId(Long id, Long tenantId);
}
