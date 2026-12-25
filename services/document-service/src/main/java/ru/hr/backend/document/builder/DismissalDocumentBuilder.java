package ru.hr.backend.document.builder;

import ru.hr.backend.document.dto.DismissalDocumentRequest;

import java.time.format.DateTimeFormatter;

public class DismissalDocumentBuilder {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String build(DismissalDocumentRequest request) {
        return """
                ПРИКАЗ ОБ УВОЛЬНЕНИИ

                Сотрудник: %s
                Табельный номер: %d
                Дата увольнения: %s
                Основание увольнения: %s
                ID кадрового события: %d

                Приказ сформирован автоматически кадровой системой.
                """.formatted(
                request.getEmployeeFullName(),
                request.getEmployeeId(),
                request.getDismissalDate().format(DATE_FORMAT),
                request.getReason(),
                request.getEventId()
        );
    }
}