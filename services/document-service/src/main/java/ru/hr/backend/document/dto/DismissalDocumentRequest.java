package ru.hr.backend.document.dto;

import java.time.LocalDate;

public class DismissalDocumentRequest {

    private Long employeeId;
    private Long eventId;
    private String employeeFullName;
    private LocalDate dismissalDate;
    private String reason;

    public DismissalDocumentRequest() {
    }

    public DismissalDocumentRequest(
            Long employeeId,
            Long eventId,
            String employeeFullName,
            LocalDate dismissalDate,
            String reason
    ) {
        this.employeeId = employeeId;
        this.eventId = eventId;
        this.employeeFullName = employeeFullName;
        this.dismissalDate = dismissalDate;
        this.reason = reason;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEmployeeFullName() {
        return employeeFullName;
    }

    public LocalDate getDismissalDate() {
        return dismissalDate;
    }

    public String getReason() {
        return reason;
    }
}