package ru.hr.backend.dto;

import java.util.UUID;

public class LoginResponse {

    private Long employeeId;
    private Long roleId;
    private UUID sessionId;
    private String message;

    public LoginResponse() {
    }

    public LoginResponse(Long employeeId, Long roleId,
                         UUID sessionId, String message) {
        this.employeeId = employeeId;
        this.roleId = roleId;
        this.sessionId = sessionId;
        this.message = message;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public String getMessage() {
        return message;
    }
}
