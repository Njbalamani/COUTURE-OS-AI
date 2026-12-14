package com.coutureos.service;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Tenant;
import com.coutureos.domain.UserAccount;
import com.coutureos.repository.TenantRepository;
import com.coutureos.repository.UserAccountRepository;
import com.coutureos.security.JwtService;
import com.coutureos.security.TenantContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final TenantRepository tenantRepository;
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(TenantRepository tenantRepository, UserAccountRepository userRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, AuditService auditService) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> login(String tenantSlug, String email, String password) {
        Tenant tenant = tenantRepository.findBySlug(tenantSlug.trim().toLowerCase())
                .filter(t -> "ACTIVE".equals(t.getStatus()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid tenant or credentials"));
        UserAccount user = userRepository.findByTenantIdAndEmailIgnoreCase(tenant.getId(), email.trim())
                .filter(UserAccount::isActive)
                .orElseThrow(() -> ApiException.unauthorized("Invalid tenant or credentials"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid tenant or credentials");
        }
        String token = jwtService.issue(user);
        Map<String, Object> payload = new HashMap<>();
        payload.put("token", token);
        payload.put("tokenType", "Bearer");
        payload.put("expiresIn", jwtService.expiresInSeconds());
        payload.put("user", userView(user));
        payload.put("tenant", tenantView(tenant));
        return payload;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> currentSession() {
        Long tenantId = TenantContext.require();
        String email = TenantContext.email().orElseThrow(() -> ApiException.unauthorized("No session"));
        UserAccount user = userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, email)
                .orElseThrow(() -> ApiException.unauthorized("Session user not found"));
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.unauthorized("Tenant not found"));
        Map<String, Object> payload = new HashMap<>();
        payload.put("user", userView(user));
        payload.put("tenant", tenantView(tenant));
        return payload;
    }

    @Transactional
    public Map<String, Object> createUser(String email, String fullName, String role, String password) {
        Long tenantId = TenantContext.require();
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(tenantId, normalizedEmail)) {
            throw ApiException.conflict("A user with this email already exists in this tenant");
        }
        UserAccount user = new UserAccount();
        user.setTenantId(tenantId);
        user.setEmail(normalizedEmail);
        user.setFullName(fullName.trim());
        user.setRole(UserAccount.Role.valueOf(role));
        user.setPasswordHash(passwordEncoder.encode(password));
        userRepository.save(user);
        auditService.record("USER_CREATED", "UserAccount", user.getId(), "role=" + role);
        return userView(user);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listUsers() {
        return userRepository.findAllByTenantIdOrderByCreatedAtAsc(TenantContext.require())
                .stream().map(this::userView).toList();
    }

    private Map<String, Object> userView(UserAccount user) {
        Map<String, Object> view = new HashMap<>();
        view.put("id", user.getId());
        view.put("email", user.getEmail());
        view.put("fullName", user.getFullName());
        view.put("role", user.getRole().name());
        return view;
    }

    private Map<String, Object> tenantView(Tenant tenant) {
        Map<String, Object> view = new HashMap<>();
        view.put("id", tenant.getId());
        view.put("name", tenant.getName());
        view.put("slug", tenant.getSlug());
        view.put("plan", tenant.getPlan());
        return view;
    }
}
