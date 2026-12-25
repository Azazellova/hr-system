package ru.hr.backend.document.builder;

import ru.hr.backend.document.dto.VacationDocumentRequest;

import java.time.format.DateTimeFormatter;

public class VacationDocumentBuilder {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String build(VacationDocumentRequest request) {
        return """
                ПРИКАЗ О ПРЕДОСТАВЛЕНИИ ОТПУСКА

                Сотрудник: %s (ID сотрудника: %d)

                ПРИКАЗЫВАЮ:
                Предоставить сотруднику отпуск
                с %s по %s.

                Основание: %s.

                Кадровое событие № %d.

                Приказ сформирован информационной системой учёта кадров.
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