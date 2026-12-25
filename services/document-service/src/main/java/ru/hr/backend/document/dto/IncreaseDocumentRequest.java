package ru.hr.backend.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record IncreaseDocumentRequest(
        @NotNull @Positive Long employeeId,
        @NotNull @Positive Long eventId,
        @NotBlank String employeeFullName,
        @NotBlank String oldPositionName,
        @NotBlank String newPositionName,
        @NotNull LocalDate effectiveDate,
        @NotBlank String reason
) {}
