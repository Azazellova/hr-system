package ru.hr.backend.document.builder;

import ru.hr.backend.document.dto.SickLeaveDocumentRequest;

import java.time.format.DateTimeFormatter;

public class SickLeaveDocumentBuilder {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String build(SickLeaveDocumentRequest request) {
        return """
                УВЕДОМЛЕНИЕ О ПЕРИОДЕ ВРЕМЕННОЙ НЕТРУДОСПОСОБНОСТИ

                Сотрудник: %s (ID сотрудника: %d)

                Период отсутствия:
                с %s по %s.

                Основание: %s.

                Кадровое событие № %d.

                Документ сформирован информационной системой учёта кадров.
                """.formatted(
                request.employeeFullName(),
                request.employeeId(),
                request.startDate().format(DATE),
                request.endDate().format(DATE),
                request.reason(),
                request.eventId()
        );
    }
}