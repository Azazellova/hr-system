package ru.hr.backend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class EmployeeServiceClient {
    private final RestClient restClient;
    private final String internalSecret;

    public EmployeeServiceClient(
            @Value("${services.employee.url:http://localhost:8082}") String baseUrl,
            @Value("${security.internal-secret}") String internalSecret) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.internalSecret = internalSecret;
    }

    public Long getDepartmentId(Long employeeId) {
        Map<?, ?> employee = restClient.get()
                .uri("/internal/access/employees/{id}/department-id", employeeId)
                .header("X-Internal-Service-Secret", internalSecret)
                .retrieve()
                .body(Map.class);
        if (employee == null || employee.get("departmentId") == null) {
            return null;
        }
        Object value = employee.get("departmentId");
        return value instanceof Number number ? number.longValue() : Long.valueOf(value.toString());
    }
}
