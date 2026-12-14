package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.*;
import com.coutureos.repository.*;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.coutureos.web.CollectionController.parse;

@RestController
@RequestMapping("/api/production")
public class ProductionController {

    private final ProductionOrderRepository orderRepository;
    private final ProductionStageRepository stageRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final GarmentRepository garmentRepository;
    private final AuditService auditService;

    public ProductionController(ProductionOrderRepository orderRepository, ProductionStageRepository stageRepository,
                                QualityInspectionRepository inspectionRepository, GarmentRepository garmentRepository,
                                AuditService auditService) {
        this.orderRepository = orderRepository;
        this.stageRepository = stageRepository;
        this.inspectionRepository = inspectionRepository;
        this.garmentRepository = garmentRepository;
        this.auditService = auditService;
    }

    public record StageRequest(@NotBlank @Size(max = 120) String name, BigDecimal plannedHours) {
    }

    public record OrderRequest(
            @NotNull Long garmentId,
            @NotBlank @Size(max = 80) String orderNumber,
            @NotNull @Min(1) Integer quantity,
            String lineName,
            LocalDate dueDate,
            BigDecimal unitCost,
            String factoryName,
            List<StageRequest> stages) {
    }

    public record OrderUpdateRequest(
            @Min(1) Integer quantity,
            String lineName,
            LocalDate dueDate,
            BigDecimal unitCost,
            String factoryName) {
    }

    public record StatusPatch(@NotBlank String status) {
    }

    public record StageStatusPatch(@NotBlank String status) {
    }

    public record InspectionRequest(
            @NotNull Long orderId,
            Long stageId,
            @NotBlank @Size(max = 80) String inspectionType,
            @NotBlank String result,
            Integer defectsFound,
            String inspector,
            String notes) {
    }

    private static final Map<ProductionOrder.Status, Set<ProductionOrder.Status>> ORDER_TRANSITIONS = Map.of(
            ProductionOrder.Status.PLANNED, EnumSet.of(ProductionOrder.Status.RELEASED, ProductionOrder.Status.CANCELLED),
            ProductionOrder.Status.RELEASED, EnumSet.of(ProductionOrder.Status.IN_PROGRESS, ProductionOrder.Status.CANCELLED),
            ProductionOrder.Status.IN_PROGRESS, EnumSet.of(ProductionOrder.Status.QUALITY_HOLD, ProductionOrder.Status.COMPLETED, ProductionOrder.Status.CANCELLED),
            ProductionOrder.Status.QUALITY_HOLD, EnumSet.of(ProductionOrder.Status.IN_PROGRESS, ProductionOrder.Status.COMPLETED, ProductionOrder.Status.CANCELLED),
            ProductionOrder.Status.COMPLETED, EnumSet.noneOf(ProductionOrder.Status.class),
            ProductionOrder.Status.CANCELLED, EnumSet.noneOf(ProductionOrder.Status.class));

    private static final Map<ProductionStage.Status, Set<ProductionStage.Status>> STAGE_TRANSITIONS = Map.of(
            ProductionStage.Status.PENDING, EnumSet.of(ProductionStage.Status.IN_PROGRESS, ProductionStage.Status.BLOCKED),
            ProductionStage.Status.IN_PROGRESS, EnumSet.of(ProductionStage.Status.COMPLETE, ProductionStage.Status.BLOCKED),
            ProductionStage.Status.BLOCKED, EnumSet.of(ProductionStage.Status.IN_PROGRESS, ProductionStage.Status.PENDING),
            ProductionStage.Status.COMPLETE, EnumSet.of(ProductionStage.Status.IN_PROGRESS));

    @GetMapping("/orders")
    public List<ProductionOrder> orders(@RequestParam(required = false) Long garmentId) {
        Long tenantId = TenantContext.require();
        return garmentId == null
                ? orderRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                : orderRepository.findAllByTenantIdAndGarmentId(tenantId, garmentId);
    }

    @GetMapping("/orders/{id}")
    public Map<String, Object> order(@PathVariable Long id) {
        ProductionOrder order = findOrder(id);
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("order", order);
        view.put("stages", stageRepository.findAllByTenantIdAndOrderIdOrderBySequenceAsc(TenantContext.require(), id));
        view.put("inspections", inspectionRepository.findAllByTenantIdAndOrderIdOrderByInspectedAtDesc(TenantContext.require(), id));
        return view;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public Map<String, Object> createOrder(@Valid @RequestBody OrderRequest request) {
        Long tenantId = TenantContext.require();
        Garment garment = garmentRepository.findByIdAndTenantId(request.garmentId(), tenantId)
                .orElseThrow(() -> ApiException.badRequest("Garment not found for this tenant"));
        if (garment.getStatus() != Garment.Status.APPROVED && garment.getStatus() != Garment.Status.IN_PRODUCTION) {
            throw ApiException.badRequest("Only APPROVED garments can enter manufacturing. Current status: " + garment.getStatus());
        }
        if (orderRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .anyMatch(o -> o.getOrderNumber().equalsIgnoreCase(request.orderNumber()))) {
            throw ApiException.conflict("Production order number already exists");
        }
        ProductionOrder order = new ProductionOrder();
        order.setGarment(garment);
        order.setOrderNumber(request.orderNumber().trim());
        order.setQuantity(request.quantity());
        order.setLineName(request.lineName());
        order.setDueDate(request.dueDate());
        order.setUnitCost(request.unitCost());
        order.setFactoryName(request.factoryName());
        orderRepository.save(order);
        garment.setStatus(Garment.Status.IN_PRODUCTION);
        garmentRepository.save(garment);

        List<StageRequest> stages = (request.stages() == null || request.stages().isEmpty())
                ? List.of(new StageRequest("CUTTING", new BigDecimal("6")),
                          new StageRequest("STITCHING", new BigDecimal("16")),
                          new StageRequest("FINISHING", new BigDecimal("5")),
                          new StageRequest("QUALITY_CONTROL", new BigDecimal("3")))
                : request.stages();
        int sequence = 1;
        for (StageRequest stageRequest : stages) {
            ProductionStage stage = new ProductionStage();
            stage.setTenantId(tenantId);
            stage.setOrder(order);
            stage.setName(stageRequest.name().trim().toUpperCase(Locale.ROOT));
            stage.setSequence(sequence++);
            stage.setPlannedHours(stageRequest.plannedHours());
            stageRepository.save(stage);
        }
        auditService.record("PRODUCTION_ORDER_CREATED", "ProductionOrder", order.getId(), order.getOrderNumber());
        return order(order.getId());
    }

    @PutMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public ProductionOrder updateOrder(@PathVariable Long id, @Valid @RequestBody OrderUpdateRequest request) {
        ProductionOrder order = findOrder(id);
        if (order.getStatus() == ProductionOrder.Status.COMPLETED || order.getStatus() == ProductionOrder.Status.CANCELLED) {
            throw ApiException.badRequest("Completed or cancelled orders cannot be edited");
        }
        if (request.quantity() != null) {
            order.setQuantity(request.quantity());
        }
        if (request.lineName() != null) {
            order.setLineName(request.lineName());
        }
        if (request.dueDate() != null) {
            order.setDueDate(request.dueDate());
        }
        if (request.unitCost() != null) {
            order.setUnitCost(request.unitCost());
        }
        if (request.factoryName() != null) {
            order.setFactoryName(request.factoryName());
        }
        auditService.record("PRODUCTION_ORDER_UPDATED", "ProductionOrder", id, order.getOrderNumber());
        return orderRepository.save(order);
    }

    @PatchMapping("/orders/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public ProductionOrder orderStatus(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        ProductionOrder order = findOrder(id);
        ProductionOrder.Status target = parse(ProductionOrder.Status.class, patch.status());
        Set<ProductionOrder.Status> allowed = ORDER_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw ApiException.badRequest("Illegal order transition " + order.getStatus() + " -> " + target + ". Allowed: " + allowed);
        }
        order.setStatus(target);
        auditService.record("PRODUCTION_ORDER_STATUS", "ProductionOrder", id, "status=" + target);
        return orderRepository.save(order);
    }

    @PostMapping("/orders/{id}/stages")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public ProductionStage addStage(@PathVariable Long id, @Valid @RequestBody StageRequest request) {
        ProductionOrder order = findOrder(id);
        if (order.getStatus() == ProductionOrder.Status.COMPLETED || order.getStatus() == ProductionOrder.Status.CANCELLED) {
            throw ApiException.badRequest("Cannot add stages to a closed order");
        }
        List<ProductionStage> existing = stageRepository.findAllByTenantIdAndOrderIdOrderBySequenceAsc(TenantContext.require(), id);
        ProductionStage stage = new ProductionStage();
        stage.setTenantId(TenantContext.require());
        stage.setOrder(order);
        stage.setName(request.name().trim().toUpperCase(Locale.ROOT));
        stage.setSequence(existing.stream().mapToInt(ProductionStage::getSequence).max().orElse(0) + 1);
        stage.setPlannedHours(request.plannedHours());
        stageRepository.save(stage);
        auditService.record("PRODUCTION_STAGE_ADDED", "ProductionStage", stage.getId(), order.getOrderNumber() + " / " + stage.getName());
        return stage;
    }

    @PatchMapping("/stages/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public ProductionStage stageStatus(@PathVariable Long id, @Valid @RequestBody StageStatusPatch patch) {
        Long tenantId = TenantContext.require();
        ProductionStage stage = stageRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> ApiException.notFound("Production stage not found"));
        ProductionStage.Status target = parse(ProductionStage.Status.class, patch.status());
        Set<ProductionStage.Status> allowed = STAGE_TRANSITIONS.getOrDefault(stage.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw ApiException.badRequest("Illegal stage transition " + stage.getStatus() + " -> " + target + ". Allowed: " + allowed);
        }
        stage.setStatus(target);
        if (target == ProductionStage.Status.IN_PROGRESS && stage.getStartedAt() == null) {
            stage.setStartedAt(LocalDateTime.now());
        }
        if (target == ProductionStage.Status.COMPLETE) {
            stage.setCompletedAt(LocalDateTime.now());
        }
        stageRepository.save(stage);

        ProductionOrder order = stage.getOrder();
        if (order.getStatus() == ProductionOrder.Status.PLANNED || order.getStatus() == ProductionOrder.Status.RELEASED) {
            order.setStatus(ProductionOrder.Status.IN_PROGRESS);
        }
        List<ProductionStage> stages = stageRepository.findAllByTenantIdAndOrderIdOrderBySequenceAsc(tenantId, order.getId());
        if (!stages.isEmpty() && stages.stream().allMatch(s -> s.getStatus() == ProductionStage.Status.COMPLETE)) {
            order.setStatus(ProductionOrder.Status.COMPLETED);
        } else if (order.getStatus() == ProductionOrder.Status.COMPLETED) {
            order.setStatus(ProductionOrder.Status.IN_PROGRESS);
        }
        orderRepository.save(order);
        auditService.record("PRODUCTION_STAGE_STATUS", "ProductionStage", id, stage.getName() + "=" + target);
        return stage;
    }

    @GetMapping("/inspections")
    public List<QualityInspection> inspections(@RequestParam Long orderId) {
        findOrder(orderId);
        return inspectionRepository.findAllByTenantIdAndOrderIdOrderByInspectedAtDesc(TenantContext.require(), orderId);
    }

    @PostMapping("/inspections")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public QualityInspection createInspection(@Valid @RequestBody InspectionRequest request) {
        Long tenantId = TenantContext.require();
        ProductionOrder order = findOrder(request.orderId());
        QualityInspection inspection = new QualityInspection();
        inspection.setTenantId(tenantId);
        inspection.setOrder(order);
        if (request.stageId() != null) {
            ProductionStage stage = stageRepository.findByIdAndTenantId(request.stageId(), tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Production stage not found"));
            if (!stage.getOrder().getId().equals(order.getId())) {
                throw ApiException.badRequest("Inspection stage does not belong to the order");
            }
            inspection.setStage(stage);
        }
        QualityInspection.Result result = parse(QualityInspection.Result.class, request.result());
        int defects = request.defectsFound() == null ? 0 : request.defectsFound();
        if (result == QualityInspection.Result.PASS && defects > 0) {
            throw ApiException.badRequest("A PASS inspection cannot record defects");
        }
        if (result == QualityInspection.Result.FAIL && defects == 0) {
            throw ApiException.badRequest("A FAIL inspection must record at least one defect");
        }
        inspection.setInspectionType(request.inspectionType().trim());
        inspection.setResult(result);
        inspection.setDefectsFound(defects);
        inspection.setInspector(request.inspector());
        inspection.setNotes(request.notes());
        inspection.setInspectedAt(LocalDateTime.now());
        inspectionRepository.save(inspection);

        if (result == QualityInspection.Result.FAIL) {
            order.setStatus(ProductionOrder.Status.QUALITY_HOLD);
        } else if (result == QualityInspection.Result.PASS && order.getStatus() == ProductionOrder.Status.QUALITY_HOLD) {
            order.setStatus(ProductionOrder.Status.IN_PROGRESS);
        }
        orderRepository.save(order);
        auditService.record("QUALITY_INSPECTION", "QualityInspection", inspection.getId(),
                order.getOrderNumber() + " result=" + result + " defects=" + defects);
        return inspection;
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        Long tenantId = TenantContext.require();
        List<ProductionOrder> orders = orderRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId);
        List<QualityInspection> inspections = new ArrayList<>();
        for (ProductionOrder order : orders) {
            inspections.addAll(inspectionRepository.findAllByTenantIdAndOrderIdOrderByInspectedAtDesc(tenantId, order.getId()));
        }
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ProductionOrder.Status status : ProductionOrder.Status.values()) {
            byStatus.put(status.name(), orderRepository.countByTenantIdAndStatus(tenantId, status));
        }
        long totalUnits = orders.stream().mapToLong(ProductionOrder::getQuantity).sum();
        BigDecimal plannedCost = orders.stream()
                .filter(o -> o.getUnitCost() != null)
                .map(o -> o.getUnitCost().multiply(BigDecimal.valueOf(o.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long failed = inspections.stream().filter(i -> i.getResult() == QualityInspection.Result.FAIL).count();
        long passed = inspections.stream().filter(i -> i.getResult() == QualityInspection.Result.PASS).count();
        long defects = inspections.stream().mapToLong(i -> i.getDefectsFound() == null ? 0 : i.getDefectsFound()).sum();
        double defectRate = inspections.isEmpty() ? 0 : Math.round((failed * 10000.0 / inspections.size())) / 100.0;

        Map<String, Map<String, Object>> capacity = new LinkedHashMap<>();
        for (ProductionOrder order : orders) {
            String line = order.getLineName() == null || order.getLineName().isBlank() ? "UNASSIGNED" : order.getLineName();
            Map<String, Object> lineStats = capacity.computeIfAbsent(line, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("orders", 0L);
                m.put("units", 0L);
                return m;
            });
            lineStats.put("orders", (Long) lineStats.get("orders") + 1);
            lineStats.put("units", (Long) lineStats.get("units") + order.getQuantity());
        }
        List<Map<String, Object>> stagesSummary = new ArrayList<>();
        for (ProductionStage.Status status : ProductionStage.Status.values()) {
            long count = stageRepository.findAll().stream()
                    .filter(s -> s.getTenantId().equals(tenantId) && s.getStatus() == status).count();
            stagesSummary.add(Map.of("status", status.name(), "count", count));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalOrders", orders.size());
        result.put("totalUnits", totalUnits);
        result.put("ordersByStatus", byStatus);
        result.put("plannedCost", plannedCost);
        result.put("inspections", inspections.size());
        result.put("passed", passed);
        result.put("failed", failed);
        result.put("defects", defects);
        result.put("defectRatePercent", defectRate);
        result.put("lineCapacity", capacity);
        result.put("stagesByStatus", stagesSummary);
        return result;
    }

    private ProductionOrder findOrder(Long id) {
        return orderRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Production order not found"));
    }
}
