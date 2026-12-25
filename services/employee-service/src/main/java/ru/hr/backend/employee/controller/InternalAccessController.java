package ru.hr.backend.employee.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.hr.backend.employee.entity.Employee;
import ru.hr.backend.employee.repository.EmployeeRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/** Internal endpoint used only by Auth Service to resolve an employee's department. */
@RestController
@RequestMapping("/internal/access/employees")
public class InternalAccessController {
    private final EmployeeRepository employeeRepository;
    private final String internalSecret;

    public InternalAccessController(
            EmployeeRepository employeeRepository,
            @Value("${security.internal-secret}") String internalSecret) {
        this.employeeRepository = employeeRepository;
        this.internalSecret = internalSecret;
    }

    @GetMapping("/{employeeId}/department-id")
    public ResponseEntity<Map<String, Long>> getDepartmentId(
            @PathVariable Long employeeId,
            @RequestHeader(value = "X-Internal-Service-Secret", required = false) String suppliedSecret) {
        if (!isValidSecret(suppliedSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null || employee.getDepartmentId() == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("departmentId", employee.getDepartmentId()));
    }

    private boolean isValidSecret(String suppliedSecret) {
        return suppliedSecret != null
                && internalSecret != null
                && !internalSecret.isBlank()
                && MessageDigest.isEqual(
                        internalSecret.getBytes(StandardCharsets.UTF_8),
                        suppliedSecret.getBytes(StandardCharsets.UTF_8));
    }
}
