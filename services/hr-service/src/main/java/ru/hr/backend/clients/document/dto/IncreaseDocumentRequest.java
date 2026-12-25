package ru.hr.backend.clients.document.dto;

import java.time.LocalDate;

public record IncreaseDocumentRequest(
        Long employeeId,
        Long eventId,
        String employeeFullName,
        String oldPositionName,
        String newPositionName,
        LocalDate effectiveDate,
        String reason
) {}
