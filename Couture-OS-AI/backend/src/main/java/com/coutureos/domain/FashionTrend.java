package com.coutureos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "fashion_trend")
@Getter
@Setter
@NoArgsConstructor
public class FashionTrend extends TenantEntity {

    public enum Direction {
        RISING, STABLE, DECLINING
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String season;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 160)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Direction direction = Direction.STABLE;

    @Column(nullable = false)
    private Double confidence = 0.5;

    @Column(length = 120)
    private String source;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(columnDefinition = "text")
    private String colorHexes;

    private LocalDate observedAt;
}
