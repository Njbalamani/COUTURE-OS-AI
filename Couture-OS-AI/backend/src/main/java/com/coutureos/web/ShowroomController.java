package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Collection;
import com.coutureos.domain.Garment;
import com.coutureos.domain.VirtualShowroom;
import com.coutureos.repository.CollectionRepository;
import com.coutureos.repository.GarmentRepository;
import com.coutureos.repository.VirtualShowroomRepository;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ShowroomController {

    private final VirtualShowroomRepository showroomRepository;
    private final CollectionRepository collectionRepository;
    private final GarmentRepository garmentRepository;
    private final AuditService auditService;

    public ShowroomController(VirtualShowroomRepository showroomRepository, CollectionRepository collectionRepository,
                              GarmentRepository garmentRepository, AuditService auditService) {
        this.showroomRepository = showroomRepository;
        this.collectionRepository = collectionRepository;
        this.garmentRepository = garmentRepository;
        this.auditService = auditService;
    }

    public record ShowroomRequest(
            @NotNull Long collectionId,
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "slug must be lowercase kebab-case") String slug,
            String themeJson,
            String heroImageUrl,
            String soundtrackUrl,
            String description,
            Boolean published) {
    }

    public record PublishPatch(@NotNull Boolean published) {
    }

    @GetMapping("/showrooms")
    public List<VirtualShowroom> list() {
        return showroomRepository.findAllByTenantIdOrderByCreatedAtDesc(TenantContext.require());
    }

    @GetMapping("/showrooms/{id}")
    public VirtualShowroom get(@PathVariable Long id) {
        return findShowroom(id);
    }

    @PostMapping("/showrooms")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public VirtualShowroom create(@Valid @RequestBody ShowroomRequest request) {
        if (showroomRepository.existsBySlug(request.slug())) {
            throw ApiException.conflict("Showroom slug is already in use");
        }
        VirtualShowroom showroom = new VirtualShowroom();
        apply(showroom, request);
        showroomRepository.save(showroom);
        auditService.record("SHOWROOM_CREATED", "VirtualShowroom", showroom.getId(), showroom.getSlug());
        return showroom;
    }

    @PutMapping("/showrooms/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public VirtualShowroom update(@PathVariable Long id, @Valid @RequestBody ShowroomRequest request) {
        VirtualShowroom showroom = findShowroom(id);
        if (!showroom.getSlug().equals(request.slug()) && showroomRepository.existsBySlug(request.slug())) {
            throw ApiException.conflict("Showroom slug is already in use");
        }
        apply(showroom, request);
        auditService.record("SHOWROOM_UPDATED", "VirtualShowroom", id, showroom.getSlug());
        return showroomRepository.save(showroom);
    }

    @PatchMapping("/showrooms/{id}/publish")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public VirtualShowroom publish(@PathVariable Long id, @Valid @RequestBody PublishPatch patch) {
        VirtualShowroom showroom = findShowroom(id);
        showroom.setPublished(patch.published());
        auditService.record(patch.published() ? "SHOWROOM_PUBLISHED" : "SHOWROOM_UNPUBLISHED", "VirtualShowroom", id, showroom.getSlug());
        return showroomRepository.save(showroom);
    }

    private void apply(VirtualShowroom showroom, ShowroomRequest request) {
        Collection collection = collectionRepository.findByIdAndTenantId(request.collectionId(), TenantContext.require())
                .orElseThrow(() -> ApiException.badRequest("Collection not found for this tenant"));
        showroom.setCollection(collection);
        showroom.setName(request.name().trim());
        showroom.setSlug(request.slug().trim());
        showroom.setThemeJson(request.themeJson());
        showroom.setHeroImageUrl(request.heroImageUrl());
        showroom.setSoundtrackUrl(request.soundtrackUrl());
        showroom.setDescription(request.description());
        if (request.published() != null) {
            showroom.setPublished(request.published());
        }
    }

    private VirtualShowroom findShowroom(Long id) {
        return showroomRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Showroom not found"));
    }

    @GetMapping("/public/showrooms/{slug}")
    public Map<String, Object> publicShowroom(@PathVariable String slug) {
        VirtualShowroom showroom = showroomRepository.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> ApiException.notFound("Published showroom not found"));
        List<Garment> garments = garmentRepository
                .findAllByTenantIdAndCollectionIdOrderByCreatedAtDesc(showroom.getTenantId(), showroom.getCollection().getId());
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("showroom", showroom);
        view.put("brand", showroom.getCollection().getBrand());
        view.put("garments", garments);
        return view;
    }
}
