package com.coutureos.web;

import com.coutureos.domain.AuditLog;
import com.coutureos.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','ANALYST')")
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "25") int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        Page<AuditLog> result = auditService.list(pageable);
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("content", result.getContent());
        view.put("page", result.getNumber());
        view.put("size", result.getSize());
        view.put("totalElements", result.getTotalElements());
        view.put("totalPages", result.getTotalPages());
        return view;
    }
}
