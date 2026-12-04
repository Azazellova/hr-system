package ru.hr.backend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class OrganizationServiceClient {
    private final RestClient restClient;
    private final String internalSecret;

    public OrganizationServiceClient(
            @Value("${services.organization.url:http://localhost:8083}") String baseUrl,
            @Value("${security.internal-secret}") String internalSecret) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.internalSecret = internalSecret;
    }

    public List<Long> getManagedDepartmentIds(Long employeeId) {
        List<Long> result = restClient.get()
                .uri("/internal/access/managers/{employeeId}/department-ids", employeeId)
                .header("X-Internal-Service-Secret", internalSecret)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Long>>() {});
        return result == null ? List.of() : result;
    }
}
