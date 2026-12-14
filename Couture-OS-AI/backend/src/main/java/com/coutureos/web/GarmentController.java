package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.*;
import com.coutureos.repository.*;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

import static com.coutureos.web.CollectionController.parse;

@RestController
@RequestMapping("/api")
public class GarmentController {

    private final GarmentRepository garmentRepository;
    private final CollectionRepository collectionRepository;
    private final DesignerRepository designerRepository;
    private final GarmentComponentRepository componentRepository;
    private final DesignRevisionRepository revisionRepository;
    private final FabricRepository fabricRepository;
    private final SustainabilityRecordRepository sustainabilityRepository;
    private final AuditService auditService;

    public GarmentController(GarmentRepository garmentRepository, CollectionRepository collectionRepository,
                             DesignerRepository designerRepository, GarmentComponentRepository componentRepository,
                             DesignRevisionRepository revisionRepository, FabricRepository fabricRepository,
                             SustainabilityRecordRepository sustainabilityRepository, AuditService auditService) {
        this.garmentRepository = garmentRepository;
        this.collectionRepository = collectionRepository;
        this.designerRepository = designerRepository;
        this.componentRepository = componentRepository;
        this.revisionRepository = revisionRepository;
        this.fabricRepository = fabricRepository;
        this.sustainabilityRepository = sustainabilityRepository;
        this.auditService = auditService;
    }

    public record GarmentRequest(
            @NotNull Long collectionId,
            Long designerId,
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Size(max = 80) String sku,
            String category,
            String silhouette,
            String description,
            String colorway,
            String paletteJson,
            BigDecimal sellPrice,
            String glbUrl,
            Boolean aiGenerated) {
    }

    public record StatusPatch(@NotBlank String status, String note) {
    }

    public record ComponentRequest(
            @NotBlank @Size(max = 120) String name,
            String componentType,
            Long fabricId,
            Integer quantity,
            String notes) {
    }

    public record RevisionRequest(
            @NotBlank @Size(max = 240) String summary,
            String changesJson,
            Boolean aiGenerated) {
    }

    private static final Map<Garment.Status, Set<Garment.Status>> TRANSITIONS = Map.of(
            Garment.Status.AI_CONCEPT, EnumSet.of(Garment.Status.DRAFT, Garment.Status.IN_REVIEW),
            Garment.Status.DRAFT, EnumSet.of(Garment.Status.IN_REVIEW, Garment.Status.SAMPLE, Garment.Status.ARCHIVED),
            Garment.Status.IN_REVIEW, EnumSet.of(Garment.Status.DRAFT, Garment.Status.SAMPLE, Garment.Status.ARCHIVED),
            Garment.Status.SAMPLE, EnumSet.of(Garment.Status.APPROVED, Garment.Status.IN_REVIEW, Garment.Status.ARCHIVED),
            Garment.Status.APPROVED, EnumSet.of(Garment.Status.IN_PRODUCTION, Garment.Status.ARCHIVED),
            Garment.Status.IN_PRODUCTION, EnumSet.of(Garment.Status.APPROVED, Garment.Status.ARCHIVED),
            Garment.Status.ARCHIVED, EnumSet.of(Garment.Status.DRAFT));

    @GetMapping("/garments")
    public List<Garment> garments(@RequestParam(required = false) Long collectionId) {
        Long tenantId = TenantContext.require();
        return collectionId == null
                ? garmentRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                : garmentRepository.findAllByTenantIdAndCollectionIdOrderByCreatedAtDesc(tenantId, collectionId);
    }

    @GetMapping("/garments/{id}")
    public Garment garment(@PathVariable Long id) {
        return findGarment(id);
    }

    @PostMapping("/garments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Garment create(@Valid @RequestBody GarmentRequest request) {
        Long tenantId = TenantContext.require();
        if (garmentRepository.existsByTenantIdAndSkuIgnoreCase(tenantId, request.sku().trim())) {
            throw ApiException.conflict("A garment with SKU " + request.sku() + " already exists");
        }
        Garment garment = new Garment();
        garment.setCollection(collectionRepository.findByIdAndTenantId(request.collectionId(), tenantId)
                .orElseThrow(() -> ApiException.badRequest("Collection not found for this tenant")));
        applyAssociations(garment, request, tenantId);
        garment.setSku(request.sku().trim());
        boolean ai = Boolean.TRUE.equals(request.aiGenerated());
        garment.setAiGenerated(ai);
        garment.setStatus(ai ? Garment.Status.AI_CONCEPT : Garment.Status.DRAFT);
        apply(garment, request);
        garmentRepository.save(garment);
        auditService.record(ai ? "AI_CONCEPT_CREATED" : "GARMENT_CREATED", "Garment", garment.getId(), garment.getName());
        return garment;
    }

    @PutMapping("/garments/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Garment update(@PathVariable Long id, @Valid @RequestBody GarmentRequest request) {
        Long tenantId = TenantContext.require();
        Garment garment = findGarment(id);
        if (!garment.getSku().equalsIgnoreCase(request.sku().trim())) {
            if (garmentRepository.existsByTenantIdAndSkuIgnoreCase(tenantId, request.sku().trim())) {
                throw ApiException.conflict("A garment with SKU " + request.sku() + " already exists");
            }
        }
        garment.setCollection(collectionRepository.findByIdAndTenantId(request.collectionId(), tenantId)
                .orElseThrow(() -> ApiException.badRequest("Collection not found for this tenant")));
        applyAssociations(garment, request, tenantId);
        garment.setSku(request.sku().trim());
        apply(garment, request);
        auditService.record("GARMENT_UPDATED", "Garment", id, garment.getName());
        return garmentRepository.save(garment);
    }

    @PatchMapping("/garments/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Garment changeStatus(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        Garment garment = findGarment(id);
        Garment.Status target = parse(Garment.Status.class, patch.status());
        Set<Garment.Status> allowed = TRANSITIONS.getOrDefault(garment.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw ApiException.badRequest("Illegal transition " + garment.getStatus() + " -> " + target
                    + ". Allowed: " + allowed);
        }
        if (garment.isAiGenerated() && (target == Garment.Status.APPROVED || target == Garment.Status.IN_PRODUCTION)) {
            if (patch.note() == null || patch.note().isBlank()) {
                throw ApiException.badRequest("Approving an AI-generated concept requires a reviewer note for the audit trail");
            }
            auditService.record("AI_CONCEPT_APPROVED", "Garment", id, "note=" + patch.note());
        }
        garment.setStatus(target);
        auditService.record("GARMENT_STATUS", "Garment", id, "status=" + target);
        return garmentRepository.save(garment);
    }

    @GetMapping("/garments/{id}/components")
    public List<GarmentComponent> components(@PathVariable Long id) {
        findGarment(id);
        return componentRepository.findAllByTenantIdAndGarmentIdOrderByIdAsc(TenantContext.require(), id);
    }

    @PostMapping("/garments/{id}/components")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER','MANUFACTURER')")
    public GarmentComponent addComponent(@PathVariable Long id, @Valid @RequestBody ComponentRequest request) {
        Garment garment = findGarment(id);
        GarmentComponent component = new GarmentComponent();
        component.setTenantId(TenantContext.require());
        component.setGarment(garment);
        component.setName(request.name().trim());
        component.setComponentType(request.componentType());
        component.setQuantity(request.quantity() == null ? 1 : request.quantity());
        component.setNotes(request.notes());
        if (request.fabricId() != null) {
            component.setFabric(fabricRepository.findByIdAndTenantId(request.fabricId(), TenantContext.require())
                    .orElseThrow(() -> ApiException.badRequest("Fabric not found for this tenant")));
        }
        componentRepository.save(component);
        auditService.record("COMPONENT_ADDED", "GarmentComponent", component.getId(), garment.getSku() + " / " + component.getName());
        return component;
    }

    @DeleteMapping("/components/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public void deleteComponent(@PathVariable Long id) {
        GarmentComponent component = componentRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Component not found"));
        componentRepository.delete(component);
        auditService.record("COMPONENT_DELETED", "GarmentComponent", id, component.getName());
    }

    @GetMapping("/garments/{id}/revisions")
    public List<DesignRevision> revisions(@PathVariable Long id) {
        findGarment(id);
        return revisionRepository.findAllByTenantIdAndGarmentIdOrderByRevisionNumberDesc(TenantContext.require(), id);
    }

    @PostMapping("/garments/{id}/revisions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public DesignRevision addRevision(@PathVariable Long id, @Valid @RequestBody RevisionRequest request) {
        Garment garment = findGarment(id);
        int next = revisionRepository.findTopByTenantIdAndGarmentIdOrderByRevisionNumberDesc(TenantContext.require(), id)
                .map(r -> r.getRevisionNumber() + 1).orElse(1);
        DesignRevision revision = new DesignRevision();
        revision.setTenantId(TenantContext.require());
        revision.setGarment(garment);
        revision.setRevisionNumber(next);
        revision.setSummary(request.summary().trim());
        revision.setChangesJson(request.changesJson());
        revision.setAiGenerated(Boolean.TRUE.equals(request.aiGenerated()));
        revision.setCreatedBy(TenantContext.email().orElse("system"));
        revisionRepository.save(revision);
        auditService.record("REVISION_ADDED", "DesignRevision", revision.getId(), garment.getSku() + " r" + next);
        return revision;
    }

    @GetMapping("/garments/{id}/lifecycle")
    public Map<String, Object> garmentLifecycle(@PathVariable Long id) {
        Garment garment = findGarment(id);
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("garment", garment);
        view.put("components", componentRepository.findAllByTenantIdAndGarmentIdOrderByIdAsc(TenantContext.require(), id));
        view.put("revisions", revisionRepository.findAllByTenantIdAndGarmentIdOrderByRevisionNumberDesc(TenantContext.require(), id));
        view.put("sustainabilityRecords", sustainabilityRepository.findAllByTenantIdAndGarmentId(TenantContext.require(), id));
        return view;
    }

    private void applyAssociations(Garment garment, GarmentRequest request, Long tenantId) {
        if (request.designerId() != null) {
            garment.setDesigner(designerRepository.findByIdAndTenantId(request.designerId(), tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Designer not found for this tenant")));
        } else {
            garment.setDesigner(null);
        }
    }

    private void apply(Garment garment, GarmentRequest request) {
        garment.setName(request.name().trim());
        garment.setCategory(request.category());
        garment.setSilhouette(request.silhouette());
        garment.setDescription(request.description());
        garment.setColorway(request.colorway());
        garment.setPaletteJson(request.paletteJson());
        garment.setSellPrice(request.sellPrice());
        garment.setGlbUrl(request.glbUrl());
    }

    private Garment findGarment(Long id) {
        return garmentRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Garment not found"));
    }
}
