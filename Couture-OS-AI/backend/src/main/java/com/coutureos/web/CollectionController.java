package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Collection;
import com.coutureos.domain.Garment;
import com.coutureos.domain.Sample;
import com.coutureos.repository.CollectionRepository;
import com.coutureos.repository.FashionBrandRepository;
import com.coutureos.repository.GarmentRepository;
import com.coutureos.repository.SampleRepository;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CollectionController {

    private final CollectionRepository collectionRepository;
    private final FashionBrandRepository brandRepository;
    private final SampleRepository sampleRepository;
    private final GarmentRepository garmentRepository;
    private final AuditService auditService;

    public CollectionController(CollectionRepository collectionRepository, FashionBrandRepository brandRepository,
                                SampleRepository sampleRepository, GarmentRepository garmentRepository,
                                AuditService auditService) {
        this.collectionRepository = collectionRepository;
        this.brandRepository = brandRepository;
        this.sampleRepository = sampleRepository;
        this.garmentRepository = garmentRepository;
        this.auditService = auditService;
    }

    public record CollectionRequest(
            @NotNull Long brandId,
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Size(max = 40) String season,
            @NotNull @Min(2000) @Max(2100) Integer year,
            String description,
            String heroTagline,
            String paletteJson,
            String coverImageUrl) {
    }

    public record SampleRequest(
            @NotNull Long collectionId,
            Long garmentId,
            @NotBlank @Size(max = 80) String sampleCode,
            LocalDate dueDate,
            String notes) {
    }

    public record StatusPatch(@NotBlank String status) {
    }

    @GetMapping("/collections")
    public List<Collection> collections(@RequestParam(required = false) Long brandId) {
        Long tenantId = TenantContext.require();
        return brandId == null
                ? collectionRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                : collectionRepository.findAllByTenantIdAndBrandIdOrderByYearDesc(tenantId, brandId);
    }

    @GetMapping("/collections/{id}")
    public Collection collection(@PathVariable Long id) {
        return findCollection(id);
    }

    @PostMapping("/collections")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Collection create(@Valid @RequestBody CollectionRequest request) {
        Collection collection = new Collection();
        collection.setBrand(brandRepository.findByIdAndTenantId(request.brandId(), TenantContext.require())
                .orElseThrow(() -> ApiException.badRequest("Brand not found for this tenant")));
        apply(collection, request);
        collectionRepository.save(collection);
        auditService.record("COLLECTION_CREATED", "Collection", collection.getId(), collection.getName());
        return collection;
    }

    @PutMapping("/collections/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Collection update(@PathVariable Long id, @Valid @RequestBody CollectionRequest request) {
        Collection collection = findCollection(id);
        if (!collection.getBrand().getId().equals(request.brandId())) {
            collection.setBrand(brandRepository.findByIdAndTenantId(request.brandId(), TenantContext.require())
                    .orElseThrow(() -> ApiException.badRequest("Brand not found for this tenant")));
        }
        apply(collection, request);
        auditService.record("COLLECTION_UPDATED", "Collection", id, collection.getName());
        return collectionRepository.save(collection);
    }

    @PatchMapping("/collections/{id}/lifecycle")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Collection lifecycle(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        Collection collection = findCollection(id);
        Collection.LifecycleStatus target = parse(Collection.LifecycleStatus.class, patch.status());
        collection.setLifecycleStatus(target);
        auditService.record("COLLECTION_LIFECYCLE", "Collection", id, "status=" + target);
        return collectionRepository.save(collection);
    }

    private void apply(Collection collection, CollectionRequest request) {
        collection.setName(request.name().trim());
        collection.setSeason(request.season().trim());
        collection.setYear(request.year());
        collection.setDescription(request.description());
        collection.setHeroTagline(request.heroTagline());
        collection.setPaletteJson(request.paletteJson());
        collection.setCoverImageUrl(request.coverImageUrl());
    }

    @GetMapping("/samples")
    public List<Sample> samples(@RequestParam(required = false) Long collectionId) {
        Long tenantId = TenantContext.require();
        return collectionId == null
                ? sampleRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                : sampleRepository.findAllByTenantIdAndCollectionId(tenantId, collectionId);
    }

    @PostMapping("/samples")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Sample createSample(@Valid @RequestBody SampleRequest request) {
        Long tenantId = TenantContext.require();
        Sample sample = new Sample();
        sample.setCollection(collectionRepository.findByIdAndTenantId(request.collectionId(), tenantId)
                .orElseThrow(() -> ApiException.badRequest("Collection not found for this tenant")));
        if (request.garmentId() != null) {
            Garment garment = garmentRepository.findByIdAndTenantId(request.garmentId(), tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Garment not found for this tenant"));
            if (!garment.getCollection().getId().equals(sample.getCollection().getId())) {
                throw ApiException.badRequest("Sample garment must belong to the same collection");
            }
            sample.setGarment(garment);
        }
        sample.setSampleCode(request.sampleCode().trim());
        sample.setDueDate(request.dueDate());
        sample.setNotes(request.notes());
        sampleRepository.save(sample);
        auditService.record("SAMPLE_CREATED", "Sample", sample.getId(), sample.getSampleCode());
        return sample;
    }

    @PatchMapping("/samples/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Sample sampleStatus(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        Sample sample = sampleRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Sample not found"));
        Sample.Status status = parse(Sample.Status.class, patch.status());
        sample.setStatus(status);
        auditService.record("SAMPLE_STATUS", "Sample", id, "status=" + status);
        return sampleRepository.save(sample);
    }

    private Collection findCollection(Long id) {
        return collectionRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Collection not found"));
    }

    static <E extends Enum<E>> E parse(Class<E> type, String raw) {
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase());
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid status '" + raw + "'. Allowed: " +
                    String.join(", ", java.util.Arrays.stream(type.getEnumConstants()).map(Enum::name).toList()));
        }
    }
}
