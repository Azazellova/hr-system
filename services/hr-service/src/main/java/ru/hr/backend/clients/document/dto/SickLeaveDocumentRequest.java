package ru.hr.backend.clients.document.dto;

import java.time.LocalDate;

public record SickLeaveDocumentRequest(
        Long employeeId,
        Long eventId,
        String employeeFullName,
        LocalDate startDate,
        LocalDate endDate,
        String reason
) {}