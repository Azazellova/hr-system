package ru.hr.backend.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SickLeaveDocumentRequest(
        @NotNull Long employeeId,
        @NotNull Long eventId,
        @NotBlank String employeeFullName,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotBlank String reason
) {}