package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Garment;
import com.coutureos.domain.SustainabilityRecord;
import com.coutureos.repository.GarmentRepository;
import com.coutureos.repository.SustainabilityRecordRepository;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

import static com.coutureos.web.CollectionController.parse;

@RestController
@RequestMapping("/api/sustainability")
public class SustainabilityController {

    private final SustainabilityRecordRepository recordRepository;
    private final GarmentRepository garmentRepository;
    private final AuditService auditService;

    public SustainabilityController(SustainabilityRecordRepository recordRepository,
                                    GarmentRepository garmentRepository, AuditService auditService) {
        this.recordRepository = recordRepository;
        this.garmentRepository = garmentRepository;
        this.auditService = auditService;
    }

    public record RecordRequest(
            Long garmentId,
            @NotBlank String recordType,
            @DecimalMin("0") BigDecimal materialRecoveredKg,
            @DecimalMin("0") BigDecimal co2SavedKg,
            String notes,
            String partnerName,
            LocalDate recordedAt) {
    }

    public record StatusPatch(@NotBlank String status) {
    }

    @GetMapping("/records")
    public List<SustainabilityRecord> records(@RequestParam(required = false) Long garmentId) {
        Long tenantId = TenantContext.require();
        return garmentId == null
                ? recordRepository.findAllByTenantIdOrderByRecordedAtDesc(tenantId)
                : recordRepository.findAllByTenantIdAndGarmentId(tenantId, garmentId);
    }

    @PostMapping("/records")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','SUSTAINABILITY_OFFICER')")
    public SustainabilityRecord create(@Valid @RequestBody RecordRequest request) {
        Long tenantId = TenantContext.require();
        SustainabilityRecord record = new SustainabilityRecord();
        if (request.garmentId() != null) {
            Garment garment = garmentRepository.findByIdAndTenantId(request.garmentId(), tenantId)
                    .orElseThrow(() -> ApiException.badRequest("Garment not found for this tenant"));
            record.setGarment(garment);
        }
        record.setRecordType(parse(SustainabilityRecord.RecordType.class, request.recordType()));
        record.setMaterialRecoveredKg(request.materialRecoveredKg());
        record.setCo2SavedKg(request.co2SavedKg());
        record.setNotes(request.notes());
        record.setPartnerName(request.partnerName());
        record.setRecordedAt(request.recordedAt() == null ? LocalDate.now() : request.recordedAt());
        recordRepository.save(record);
        auditService.record("SUSTAINABILITY_RECORD_CREATED", "SustainabilityRecord", record.getId(),
                record.getRecordType() + " recovered=" + record.getMaterialRecoveredKg());
        return record;
    }

    @PatchMapping("/records/{id}/status")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','SUSTAINABILITY_OFFICER')")
    public SustainabilityRecord updateStatus(@PathVariable Long id, @Valid @RequestBody StatusPatch patch) {
        SustainabilityRecord record = recordRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Sustainability record not found"));
        record.setStatus(parse(SustainabilityRecord.Status.class, patch.status()));
        auditService.record("SUSTAINABILITY_STATUS", "SustainabilityRecord", id, "status=" + record.getStatus());
        return recordRepository.save(record);
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        Long tenantId = TenantContext.require();
        List<SustainabilityRecord> records = recordRepository.findAllByTenantIdOrderByRecordedAtDesc(tenantId);
        BigDecimal recovered = records.stream()
                .map(SustainabilityRecord::getMaterialRecoveredKg)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal co2 = records.stream()
                .map(SustainabilityRecord::getCo2SavedKg)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal disposed = records.stream()
                .filter(r -> r.getRecordType() == SustainabilityRecord.RecordType.DISPOSAL)
                .map(SustainabilityRecord::getMaterialRecoveredKg)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Map<String, Object>> byType = new LinkedHashMap<>();
        for (SustainabilityRecord.RecordType type : SustainabilityRecord.RecordType.values()) {
            List<SustainabilityRecord> matching = records.stream().filter(r -> r.getRecordType() == type).toList();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("count", matching.size());
            entry.put("recoveredKg", matching.stream().map(SustainabilityRecord::getMaterialRecoveredKg)
                    .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
            byType.put(type.name(), entry);
        }
        double circularity = 0;
        BigDecimal totalOutcome = recovered.add(disposed);
        if (totalOutcome.compareTo(BigDecimal.ZERO) > 0) {
            circularity = recovered.multiply(BigDecimal.valueOf(100))
                    .divide(totalOutcome, 2, RoundingMode.HALF_UP).doubleValue();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", records.size());
        result.put("verified", records.stream().filter(r -> r.getStatus() == SustainabilityRecord.Status.VERIFIED).count());
        result.put("materialRecoveredKg", recovered);
        result.put("co2SavedKg", co2);
        result.put("materialDisposedKg", disposed);
        result.put("circularityPercent", circularity);
        result.put("byType", byType);
        return result;
    }
}
