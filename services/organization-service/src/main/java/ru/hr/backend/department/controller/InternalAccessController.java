package ru.hr.backend.department.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.hr.backend.department.service.OrganizationService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/** Internal API for Auth Service. Not published through API Gateway. */
@RestController
@RequestMapping("/internal/access")
public class InternalAccessController {
    private final OrganizationService organizationService;
    private final String internalSecret;

    public InternalAccessController(
            OrganizationService organizationService,
            @Value("${security.internal-secret}") String internalSecret) {
        this.organizationService = organizationService;
        this.internalSecret = internalSecret;
    }

    @GetMapping("/managers/{employeeId}/department-ids")
    public ResponseEntity<List<Long>> getManagedDepartmentIds(
            @PathVariable Long employeeId,
            @RequestHeader(value = "X-Internal-Service-Secret", required = false) String suppliedSecret) {
        if (!isValidSecret(suppliedSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(organizationService.getManagedDepartmentIds(employeeId));
    }

    private boolean isValidSecret(String suppliedSecret) {
        return suppliedSecret != null
                && !internalSecret.isBlank()
                && MessageDigest.isEqual(
                        internalSecret.getBytes(StandardCharsets.UTF_8),
                        suppliedSecret.getBytes(StandardCharsets.UTF_8));
    }
}
