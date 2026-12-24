package ru.hr.backend.clients.document.dto;

import java.time.LocalDate;

public record DismissalDocumentRequest(
        Long employeeId,
        Long eventId,
        String employeeFullName,
        LocalDate dismissalDate,
        String reason
) {
}