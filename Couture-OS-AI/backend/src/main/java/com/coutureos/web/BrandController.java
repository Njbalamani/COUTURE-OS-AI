package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Designer;
import com.coutureos.domain.FashionBrand;
import com.coutureos.repository.DesignerRepository;
import com.coutureos.repository.FashionBrandRepository;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BrandController {

    private final FashionBrandRepository brandRepository;
    private final DesignerRepository designerRepository;
    private final AuditService auditService;

    public BrandController(FashionBrandRepository brandRepository, DesignerRepository designerRepository,
                           AuditService auditService) {
        this.brandRepository = brandRepository;
        this.designerRepository = designerRepository;
        this.auditService = auditService;
    }

    public record BrandRequest(
            @NotBlank @Size(max = 160) String name,
            @Size(max = 200) String tagline,
            String story,
            Integer foundedYear) {
    }

    public record DesignerRequest(
            Long brandId,
            @NotBlank @Size(max = 120) String fullName,
            String email,
            String bio,
            String specialty) {
    }

    @GetMapping("/brands")
    public List<FashionBrand> brands() {
        return brandRepository.findAllByTenantIdOrderByNameAsc(TenantContext.require());
    }

    @GetMapping("/brands/{id}")
    public FashionBrand brand(@PathVariable Long id) {
        return findBrand(id);
    }

    @PostMapping("/brands")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BRAND_MANAGER')")
    public FashionBrand createBrand(@Valid @RequestBody BrandRequest request) {
        FashionBrand brand = new FashionBrand();
        apply(brand, request);
        brandRepository.save(brand);
        auditService.record("BRAND_CREATED", "FashionBrand", brand.getId(), brand.getName());
        return brand;
    }

    @PutMapping("/brands/{id}")
    @PreAuthorize("hasRole('BRAND_MANAGER')")
    public FashionBrand updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        FashionBrand brand = findBrand(id);
        apply(brand, request);
        auditService.record("BRAND_UPDATED", "FashionBrand", id, brand.getName());
        return brandRepository.save(brand);
    }

    private void apply(FashionBrand brand, BrandRequest request) {
        brand.setName(request.name().trim());
        brand.setTagline(request.tagline());
        brand.setStory(request.story());
        brand.setFoundedYear(request.foundedYear());
    }

    @GetMapping("/designers")
    public List<Designer> designers(@RequestParam(required = false) Long brandId) {
        Long tenantId = TenantContext.require();
        return brandId == null
                ? designerRepository.findAllByTenantIdOrderByFullNameAsc(tenantId)
                : designerRepository.findAllByTenantIdAndBrandId(tenantId, brandId);
    }

    @PostMapping("/designers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Designer createDesigner(@Valid @RequestBody DesignerRequest request) {
        if (request.brandId() == null) {
            throw ApiException.badRequest("brandId is required");
        }
        Designer designer = new Designer();
        designer.setBrand(findBrand(request.brandId()));
        apply(designer, request);
        designerRepository.save(designer);
        auditService.record("DESIGNER_CREATED", "Designer", designer.getId(), designer.getFullName());
        return designer;
    }

    @PutMapping("/designers/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','DESIGNER')")
    public Designer updateDesigner(@PathVariable Long id, @Valid @RequestBody DesignerRequest request) {
        Designer designer = designerRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Designer not found"));
        if (request.brandId() != null) {
            designer.setBrand(findBrand(request.brandId()));
        }
        apply(designer, request);
        auditService.record("DESIGNER_UPDATED", "Designer", id, designer.getFullName());
        return designerRepository.save(designer);
    }

    private void apply(Designer designer, DesignerRequest request) {
        designer.setFullName(request.fullName().trim());
        designer.setEmail(request.email());
        designer.setBio(request.bio());
        designer.setSpecialty(request.specialty());
    }

    private FashionBrand findBrand(Long id) {
        return brandRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Brand not found"));
    }
}
