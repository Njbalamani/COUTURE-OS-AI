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
import java.util.List;

import static com.coutureos.web.CollectionController.parse;

@RestController
@RequestMapping("/api")
public class MaterialController {

    private final SupplierRepository supplierRepository;
    private final FabricRepository fabricRepository;
    private final MaterialBatchRepository batchRepository;
    private final InventoryItemRepository inventoryRepository;
    private final GarmentRepository garmentRepository;
    private final AuditService auditService;

    public MaterialController(SupplierRepository supplierRepository, FabricRepository fabricRepository,
                              MaterialBatchRepository batchRepository, InventoryItemRepository inventoryRepository,
                              GarmentRepository garmentRepository, AuditService auditService) {
        this.supplierRepository = supplierRepository;
        this.fabricRepository = fabricRepository;
        this.batchRepository = batchRepository;
        this.inventoryRepository = inventoryRepository;
        this.garmentRepository = garmentRepository;
        this.auditService = auditService;
    }

    public record SupplierRequest(
            @NotBlank @Size(max = 160) String name,
            @Size(max = 80) String country,
            @Email String contactEmail,
            String phone,
            String certifications,
            @DecimalMin("0") @DecimalMax("5") Double rating,
            @Min(0) @Max(100) Integer sustainabilityScore) {
    }

    public record FabricRequest(
            Long supplierId,
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Size(max = 80) String sku,
            @Size(max = 240) String composition,
            @Min(10) @Max(2000) Integer weightGsm,
            @DecimalMin("0") BigDecimal pricePerMeter,
            @Pattern(regexp = "^#([0-9a-fA-F]{6})$") String colorHex,
            String propertiesJson,
            @Min(0) @Max(100) Integer sustainabilityScore,
            String careInstructions,
            @Min(0) @Max(100) Integer stretchPercent) {
    }

    public record BatchRequest(
            @NotNull Long fabricId,
            @NotBlank @Size(max = 80) String batchCode,
            @NotNull @DecimalMin("0") BigDecimal quantityMeters,
            String originCountry,
            LocalDate receivedAt,
            @Size(max = 120) String traceabilityCode,
            String notes) {
    }

    public record StatusPatch(@NotBlank String status) {
    }

    public record InventoryRequest(
            @NotBlank String kind,
            Long fabricId,
            Long garmentId,
            @NotBlank @Size(max = 120) String location,
            @NotNull @DecimalMin("0") BigDecimal quantity,
            String unit,
            BigDecimal reorderPoint) {
    }

    @GetMapping("/suppliers")
    public List<Supplier> suppliers() {
        return supplierRepository.findAllByTenantIdOrderByNameAsc(TenantContext.require());
    }

    @PostMapping("/suppliers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public Supplier createSupplier(@Valid @RequestBody SupplierRequest request) {
        Supplier supplier = new Supplier();
        apply(supplier, request);
        supplierRepository.save(supplier);
        auditService.record("SUPPLIER_CREATED", "Supplier", supplier.getId(), supplier.getName());
        return supplier;
    }

    @PutMapping("/suppliers/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public Supplier updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        Supplier supplier = findSupplier(id);
        apply(supplier, request);
        auditService.record("SUPPLIER_UPDATED", "Supplier", id, supplier.getName());
        return supplierRepository.save(supplier);
    }

    private void apply(Supplier supplier, SupplierRequest request) {
        supplier.setName(request.name().trim());
        supplier.setCountry(request.country());
        supplier.setContactEmail(request.contactEmail());
        supplier.setPhone(request.phone());
        supplier.setCertifications(request.certifications());
        supplier.setRating(request.rating());
        supplier.setSustainabilityScore(request.sustainabilityScore());
    }

    @GetMapping("/fabrics")
    public List<Fabric> fabrics(@RequestParam(required = false) Long supplierId) {
        Long tenantId = TenantContext.require();
        return supplierId == null
                ? fabricRepository.findAllByTenantIdOrderByNameAsc(tenantId)
                : fabricRepository.findAllByTenantIdAndSupplierId(tenantId, supplierId);
    }

    @PostMapping("/fabrics")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER','DESIGNER')")
    public Fabric createFabric(@Valid @RequestBody FabricRequest request) {
        Fabric fabric = new Fabric();
        apply(fabric, request);
        fabricRepository.save(fabric);
        auditService.record("FABRIC_CREATED", "Fabric", fabric.getId(), fabric.getName());
        return fabric;
    }

    @PutMapping("/fabrics/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER','DESIGNER')")
    public Fabric updateFabric(@PathVariable Long id, @Valid @RequestBody FabricRequest request) {
        Fabric fabric = findFabric(id);
        apply(fabric, request);
        auditService.record("FABRIC_UPDATED", "Fabric", id, fabric.getName());
        return fabricRepository.save(fabric);
    }

    private void apply(Fabric fabric, FabricRequest request) {
        if (request.supplierId() != null) {
            fabric.setSupplier(findSupplier(request.supplierId()));
        } else {
            fabric.setSupplier(null);
        }
        fabric.setName(request.name().trim());
        fabric.setSku(request.sku().trim());
        fabric.setComposition(request.composition());
        fabric.setWeightGsm(request.weightGsm());
        fabric.setPricePerMeter(request.pricePerMeter());
        fabric.setColorHex(request.colorHex());
        fabric.setPropertiesJson(request.propertiesJson());
        fabric.setSustainabilityScore(request.sustainabilityScore());
        fabric.setCareInstructions(request.careInstructions());
        fabric.setStretchPercent(request.stretchPercent());
    }

    @GetMapping("/batches")
    public List<MaterialBatch> batches(@RequestParam(required = false) Long fabricId) {
        Long tenantId = TenantContext.require();
        return fabricId == null
                ? batchRepository.findAllByTenantIdOrderByReceivedAtDesc(tenantId)
                : batchRepository.findAllByTenantIdAndFabricId(tenantId, fabricId);
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public MaterialBatch createBatch(@Valid @RequestBody BatchRequest request) {
        MaterialBatch batch = new MaterialBatch();
        batch.setFabric(findFabric(request.fabricId()));
        batch.setBatchCode(request.batchCode().trim());
        batch.setQuantityMeters(request.quantityMeters());
        batch.setOriginCountry(request.originCountry());
        batch.setReceivedAt(request.receivedAt() == null ? LocalDate.now() : request.receivedAt());
        batch.setTraceabilityCode(request.traceabilityCode() == null || request.traceabilityCode().isBlank()
                ? "TRACE-" + java.util.UUID.randomUUID().toString().substring(0, 12).toUpperCase()
                : request.traceabilityCode().trim());
        batch.setNotes(request.notes());
        batchRepository.save(batch);
        auditService.record("MATERIAL_BATCH_CREATED", "MaterialBatch", batch.getId(), batch.getTraceabilityCode());
        return batch;
    }

    @PatchMapping("/batches/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public MaterialBatch batchStatus(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        MaterialBatch batch = batchRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Material batch not found"));
        MaterialBatch.Status status = parse(MaterialBatch.Status.class, patch.status());
        batch.setStatus(status);
        auditService.record("MATERIAL_BATCH_STATUS", "MaterialBatch", id, "status=" + status);
        return batchRepository.save(batch);
    }

    @GetMapping("/inventory")
    public List<InventoryItem> inventory() {
        return inventoryRepository.findAllByTenantIdOrderByLocationAsc(TenantContext.require());
    }

    @PostMapping("/inventory")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public InventoryItem createInventory(@Valid @RequestBody InventoryRequest request) {
        InventoryItem item = new InventoryItem();
        apply(item, request);
        inventoryRepository.save(item);
        auditService.record("INVENTORY_CREATED", "InventoryItem", item.getId(), item.getKind() + " @ " + item.getLocation());
        return item;
    }

    @PutMapping("/inventory/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','MANUFACTURER')")
    public InventoryItem updateInventory(@PathVariable Long id, @Valid @RequestBody InventoryRequest request) {
        InventoryItem item = inventoryRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Inventory item not found"));
        apply(item, request);
        auditService.record("INVENTORY_UPDATED", "InventoryItem", id, item.getLocation());
        return inventoryRepository.save(item);
    }

    private void apply(InventoryItem item, InventoryRequest request) {
        InventoryItem.Kind kind = parse(InventoryItem.Kind.class, request.kind());
        item.setKind(kind);
        if (kind == InventoryItem.Kind.FABRIC) {
            if (request.fabricId() == null) {
                throw ApiException.badRequest("fabricId is required for FABRIC inventory");
            }
            item.setFabric(findFabric(request.fabricId()));
            item.setGarment(null);
        } else {
            if (request.garmentId() == null) {
                throw ApiException.badRequest("garmentId is required for GARMENT inventory");
            }
            item.setGarment(garmentRepository.findByIdAndTenantId(request.garmentId(), TenantContext.require())
                    .orElseThrow(() -> ApiException.badRequest("Garment not found for this tenant")));
            item.setFabric(null);
        }
        item.setLocation(request.location().trim());
        item.setQuantity(request.quantity());
        item.setUnit(request.unit() == null || request.unit().isBlank() ? "m" : request.unit());
        item.setReorderPoint(request.reorderPoint());
    }

    private Supplier findSupplier(Long id) {
        return supplierRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.badRequest("Supplier not found for this tenant"));
    }

    private Fabric findFabric(Long id) {
        return fabricRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.badRequest("Fabric not found for this tenant"));
    }
}
