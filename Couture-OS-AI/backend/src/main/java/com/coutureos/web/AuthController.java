package com.coutureos.web;

import com.coutureos.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequest(
            @NotBlank String tenantSlug,
            @NotBlank @Email String email,
            @NotBlank String password) {
    }

    public record CreateUserRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Pattern(regexp = "BRAND_MANAGER|DESIGNER|MANUFACTURER|SUSTAINABILITY_OFFICER|ANALYST|VIEWER") String role,
            @NotBlank @Size(min = 10, max = 100) String password) {
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.tenantSlug(), request.email(), request.password());
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        return authService.currentSession();
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','ANALYST')")
    public List<Map<String, Object>> users() {
        return authService.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BRAND_MANAGER')")
    public Map<String, Object> createUser(@Valid @RequestBody CreateUserRequest request) {
        return authService.createUser(request.email(), request.fullName(), request.role(), request.password());
    }
}
