package com.coutureos.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_account", uniqueConstraints = @UniqueConstraint(name = "uk_user_tenant_email", columnNames = {"tenant_id", "email"}))
@Getter
@Setter
@NoArgsConstructor
public class UserAccount extends TenantEntity {

    public enum Role {
        BRAND_MANAGER, DESIGNER, MANUFACTURER, SUSTAINABILITY_OFFICER, ANALYST, VIEWER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 120)
    private String passwordHash;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Role role = Role.VIEWER;

    @Column(nullable = false)
    private boolean active = true;
}
