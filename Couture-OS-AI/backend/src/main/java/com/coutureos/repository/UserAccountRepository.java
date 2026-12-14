package com.coutureos.repository;

import com.coutureos.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByTenantIdAndEmailIgnoreCase(Long tenantId, String email);

    Optional<UserAccount> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByTenantIdAndEmailIgnoreCase(Long tenantId, String email);

    List<UserAccount> findAllByTenantIdOrderByCreatedAtAsc(Long tenantId);
}
