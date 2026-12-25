package ru.hr.backend.clients.auth.dto;

public class AuthAccountResponse {

    private Long employeeId;
    private String login;
    private String temporaryPassword;
    private String message;

    public AuthAccountResponse() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getLogin() {
        return login;
    }

    public String getTemporaryPassword() {
        return temporaryPassword;
    }

    public String getMessage() {
        return message;
    }
}