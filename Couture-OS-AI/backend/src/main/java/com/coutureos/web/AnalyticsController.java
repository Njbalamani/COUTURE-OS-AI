package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Garment;
import com.coutureos.domain.ProductionOrder;
import com.coutureos.repository.*;
import com.coutureos.security.TenantContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final FashionBrandRepository brandRepository;
    private final CollectionRepository collectionRepository;
    private final GarmentRepository garmentRepository;
    private final FabricRepository fabricRepository;
    private final SupplierRepository supplierRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final QualityInspectionRepository qualityRepository;
    private final SampleRepository sampleRepository;
    private final SustainabilityRecordRepository sustainabilityRepository;
    private final FashionTrendRepository trendRepository;
    private final VirtualShowroomRepository showroomRepository;
    private final InventoryItemRepository inventoryRepository;

    public AnalyticsController(FashionBrandRepository brandRepository, CollectionRepository collectionRepository,
                               GarmentRepository garmentRepository, FabricRepository fabricRepository,
                               SupplierRepository supplierRepository, ProductionOrderRepository productionOrderRepository,
                               QualityInspectionRepository qualityRepository, SampleRepository sampleRepository,
                               SustainabilityRecordRepository sustainabilityRepository,
                               FashionTrendRepository trendRepository, VirtualShowroomRepository showroomRepository,
                               InventoryItemRepository inventoryRepository) {
        this.brandRepository = brandRepository;
        this.collectionRepository = collectionRepository;
        this.garmentRepository = garmentRepository;
        this.fabricRepository = fabricRepository;
        this.supplierRepository = supplierRepository;
        this.productionOrderRepository = productionOrderRepository;
        this.qualityRepository = qualityRepository;
        this.sampleRepository = sampleRepository;
        this.sustainabilityRepository = sustainabilityRepository;
        this.trendRepository = trendRepository;
        this.showroomRepository = showroomRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Long tenantId = TenantContext.require();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("brands", brandRepository.countByTenantId(tenantId));
        summary.put("collections", collectionRepository.countByTenantId(tenantId));
        summary.put("garments", garmentRepository.countByTenantId(tenantId));
        summary.put("aiConcepts", garmentRepository.countByTenantIdAndAiGeneratedTrue(tenantId));
        summary.put("approvedGarments", garmentRepository.countByTenantIdAndStatus(tenantId, Garment.Status.APPROVED));
        summary.put("fabricLibrary", fabricRepository.countByTenantId(tenantId));
        summary.put("suppliers", supplierRepository.findAllByTenantIdOrderByNameAsc(tenantId).size());
        summary.put("productionOrders", productionOrderRepository.countByTenantId(tenantId));
        summary.put("samplesPending", sampleRepository.countByTenantIdAndStatus(tenantId, com.coutureos.domain.Sample.Status.REQUESTED)
                + sampleRepository.countByTenantIdAndStatus(tenantId, com.coutureos.domain.Sample.Status.IN_PRODUCTION));
        summary.put("qualityFailures", qualityRepository.countByTenantIdAndResult(tenantId, com.coutureos.domain.QualityInspection.Result.FAIL));
        summary.put("trendSignals", trendRepository.findAllByTenantIdOrderByObservedAtDesc(tenantId).size());
        summary.put("showrooms", showroomRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId).size());
        summary.put("inventoryRecords", inventoryRepository.findAllByTenantIdOrderByLocationAsc(tenantId).size());

        Map<String, Long> garmentsByStatus = new LinkedHashMap<>();
        for (Garment.Status status : Garment.Status.values()) {
            garmentsByStatus.put(status.name(), garmentRepository.countByTenantIdAndStatus(tenantId, status));
        }
        Map<String, Long> productionByStatus = new LinkedHashMap<>();
        for (ProductionOrder.Status status : ProductionOrder.Status.values()) {
            productionByStatus.put(status.name(), productionOrderRepository.countByTenantIdAndStatus(tenantId, status));
        }
        List<com.coutureos.domain.SustainabilityRecord> records =
                sustainabilityRepository.findAllByTenantIdOrderByRecordedAtDesc(tenantId);
        BigDecimal recovered = records.stream().map(com.coutureos.domain.SustainabilityRecord::getMaterialRecoveredKg)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal co2 = records.stream().map(com.coutureos.domain.SustainabilityRecord::getCo2SavedKg)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> sustainability = new LinkedHashMap<>();
        sustainability.put("records", records.size());
        sustainability.put("materialRecoveredKg", recovered);
        sustainability.put("co2SavedKg", co2);

        List<Map<String, Object>> collections = collectionRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(c -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("id", c.getId());
                    entry.put("name", c.getName());
                    entry.put("season", c.getSeason());
                    entry.put("year", c.getYear());
                    entry.put("lifecycleStatus", c.getLifecycleStatus());
                    entry.put("garments", garmentRepository
                            .findAllByTenantIdAndCollectionIdOrderByCreatedAtDesc(tenantId, c.getId()).size());
                    return entry;
                }).toList();

        Map<String, Object> view = new LinkedHashMap<>();
        view.put("summary", summary);
        view.put("garmentsByStatus", garmentsByStatus);
        view.put("productionByStatus", productionByStatus);
        view.put("sustainability", sustainability);
        view.put("collections", collections);
        view.put("recentTrends", trendRepository.findAllByTenantIdOrderByObservedAtDesc(tenantId).stream().limit(5).toList());
        return view;
    }

    @GetMapping("/collections/{id}")
    public Map<String, Object> collection(@PathVariable Long id) {
        Long tenantId = TenantContext.require();
        com.coutureos.domain.Collection collection = collectionRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> ApiException.notFound("Collection not found"));
        List<Garment> garments = garmentRepository.findAllByTenantIdAndCollectionIdOrderByCreatedAtDesc(tenantId, id);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Garment.Status status : Garment.Status.values()) {
            byStatus.put(status.name(), garments.stream().filter(g -> g.getStatus() == status).count());
        }
        long unitsInProduction = 0;
        BigDecimal plannedRevenue = BigDecimal.ZERO;
        for (Garment garment : garments) {
            for (ProductionOrder order : productionOrderRepository.findAllByTenantIdAndGarmentId(tenantId, garment.getId())) {
                if (order.getStatus() != ProductionOrder.Status.CANCELLED) {
                    unitsInProduction += order.getQuantity();
                    if (garment.getSellPrice() != null) {
                        plannedRevenue = plannedRevenue.add(garment.getSellPrice()
                                .multiply(BigDecimal.valueOf(order.getQuantity())));
                    }
                }
            }
        }
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("collection", collection);
        view.put("garmentCount", garments.size());
        view.put("garmentsByStatus", byStatus);
        view.put("unitsInProduction", unitsInProduction);
        view.put("plannedRevenueAtRetail", plannedRevenue);
        view.put("samples", sampleRepository.findAllByTenantIdAndCollectionId(tenantId, id));
        return view;
    }
}
