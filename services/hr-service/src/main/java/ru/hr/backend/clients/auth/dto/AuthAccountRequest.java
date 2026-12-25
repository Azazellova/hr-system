package ru.hr.backend.clients.auth.dto;

public class AuthAccountRequest {

    private Long employeeId;
    private Long roleId;
    private String login;

    public AuthAccountRequest() {
    }

    public AuthAccountRequest(Long employeeId, Long roleId, String login) {
        this.employeeId = employeeId;
        this.roleId = roleId;
        this.login = login;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public String getLogin() {
        return login;
    }
}