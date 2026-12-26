package ru.hr.backend.controller;

import org.springframework.http.HttpStatus;
import ru.hr.backend.dto.LoginRequest;
import ru.hr.backend.dto.LoginResponse;
import ru.hr.backend.service.AuthService;
import ru.hr.backend.dto.ChangePasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hr.backend.dto.CreateAccountRequest;
import ru.hr.backend.dto.CreateAccountResponse;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import ru.hr.backend.service.AccessService;
import ru.hr.backend.config.RoleConstants;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AccessService accessService;

    @Value("${security.internal-secret}")
    private String internalSecret;

    public AuthController(AuthService authService, AccessService accessService) {
        this.authService = authService;
        this.accessService = accessService;
    }

    // Вход в систему
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/accounts")
    public ResponseEntity<CreateAccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.ok(authService.createAccount(request));
    }

    @PostMapping("/internal/accounts")
    public ResponseEntity<CreateAccountResponse> createInternalAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @RequestHeader(
                    value = "X-Internal-Auth-Secret",
                    required = false
            ) String suppliedSecret
    ) {
        if (suppliedSecret == null || !MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                suppliedSecret.getBytes(StandardCharsets.UTF_8)
        )) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.createAccount(request));
    }

    // Получение временного пароля сотрудника
    @GetMapping("/accounts/{employeeId}/temporary-password")
    public ResponseEntity<Map<String, String>> getTemporaryPassword(
            @PathVariable Long employeeId) {

        String temporaryPassword =
                authService.getTemporaryPassword(employeeId);

        return ResponseEntity.ok(
                Map.of("login", authService.getLogin(employeeId),
                        "temporaryPassword", temporaryPassword)
        );
    }

    // Выход из системы
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            Authentication authentication,
            @RequestHeader("X-Session-Id") UUID sessionId) {

        Long employeeId = (Long) authentication.getPrincipal();

        authService.logout(employeeId, sessionId);

        return ResponseEntity.ok(
                Map.of("message", "Выход из системы выполнен успешно")
        );
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(Authentication authentication) {
        Long employeeId = (Long) authentication.getPrincipal();

        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "employeeId", employeeId,
                "role", role
        ));
    }

    // Смена пароля сотрудника
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        Long employeeId = (Long) authentication.getPrincipal();

        authService.changePassword(employeeId, request);

        return ResponseEntity.ok(
                Map.of("message", "Пароль успешно изменён")
        );
    }

    @GetMapping("/check-access")
    public ResponseEntity<Void> checkAccess(
            Authentication authentication,
            @RequestHeader("X-Original-Method") String method,
            @RequestHeader("X-Original-URI") String path,
            @RequestHeader(value = "X-Internal-Auth-Secret", required = false) String suppliedSecret) {

        if (suppliedSecret == null || !MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                suppliedSecret.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Long employeeId = (Long) authentication.getPrincipal();
        boolean isHr = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_HR"::equals);
        boolean isEmployee = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_EMPLOYEE"::equals);
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isHr && !isEmployee && !isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Long roleId = isHr ? RoleConstants.HR
                : isAdmin ? RoleConstants.ADMIN : RoleConstants.EMPLOYEE;

        boolean allowed = accessService.checkAccess(employeeId, roleId, method, path);

        if (allowed) {
            String role = isHr ? "HR" : isAdmin ? "ADMIN" : "EMPLOYEE";
            return ResponseEntity.noContent()
                    .header("X-Authenticated-Role", role)
                    .build();
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
