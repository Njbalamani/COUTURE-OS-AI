package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "production_order", uniqueConstraints = @UniqueConstraint(name = "uk_production_tenant_number", columnNames = {"tenant_id", "order_number"}))
@Getter
@Setter
@NoArgsConstructor
public class ProductionOrder extends TenantEntity {

    public enum Status {
        PLANNED, RELEASED, IN_PROGRESS, QUALITY_HOLD, COMPLETED, CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "garment_id", nullable = false)
    private Garment garment;

    @Column(name = "order_number", nullable = false, length = 80)
    private String orderNumber;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Status status = Status.PLANNED;

    @Column(length = 120)
    private String lineName;

    private LocalDate dueDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(length = 160)
    private String factoryName;
}
