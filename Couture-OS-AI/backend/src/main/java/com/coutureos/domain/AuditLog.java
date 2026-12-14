package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log", indexes = @Index(name = "idx_audit_tenant_created", columnList = "tenant_id,created_at"))
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    @Column(length = 160)
    private String actorEmail;

    @Column(nullable = false, length = 120)
    private String action;

    @Column(length = 80)
    private String entityType;

    private Long entityId;

    @Column(columnDefinition = "text")
    private String details;

    @Column(length = 80)
    private String ipAddress;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
