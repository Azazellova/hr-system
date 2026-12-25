package ru.hr.backend.dto;

public class CreateAccountResponse {

    private Long employeeId;
    private String login;
    private String temporaryPassword;
    private String message;

    public CreateAccountResponse() {
    }

    public CreateAccountResponse(
            Long employeeId,
            String login,
            String temporaryPassword,
            String message) {

        this.employeeId = employeeId;
        this.login = login;
        this.temporaryPassword = temporaryPassword;
        this.message = message;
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
