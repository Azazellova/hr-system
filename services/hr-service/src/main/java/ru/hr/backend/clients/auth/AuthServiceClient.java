package ru.hr.backend.clients.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.hr.backend.clients.auth.dto.AuthAccountRequest;
import ru.hr.backend.clients.auth.dto.AuthAccountResponse;

@Service
public class AuthServiceClient {

    private final RestClient client;
    private final String internalSecret;

    public AuthServiceClient(
            RestClient.Builder builder,
            @Value("${clients.auth.url}") String baseUrl,
            @Value("${clients.auth.internal-secret}") String internalSecret
    ) {
        this.client = builder.baseUrl(baseUrl).build();
        this.internalSecret = internalSecret;
    }

    public AuthAccountResponse createEmployeeAccount(Long employeeId) {

        AuthAccountRequest request = new AuthAccountRequest(
                employeeId,
                2L,
                "employee" + employeeId
        );

        return client.post()
                .uri("/auth/internal/accounts")
                .header("X-Internal-Auth-Secret", internalSecret)
                .body(request)
                .retrieve()
                .body(AuthAccountResponse.class);
    }
}