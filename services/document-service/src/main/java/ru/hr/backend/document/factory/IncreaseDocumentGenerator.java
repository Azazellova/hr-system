package ru.hr.backend.document.factory;

import org.springframework.stereotype.Component;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.model.DocumentType;

import java.time.format.DateTimeFormatter;

@Component
public class IncreaseDocumentGenerator implements DocumentGenerator {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public DocumentType getType() {
        return DocumentType.INCREASE_ORDER;
    }

    @Override
    public String getTitle() {
        return "Приказ о повышении";
    }

    @Override
    public String createContent(IncreaseDocumentRequest request) {
        return ("""
                ПРИКАЗ О ПОВЫШЕНИИ

                Сотрудник: %s (ID сотрудника: %d)
                Прежняя должность: %s
                Новая должность: %s
                Дата вступления в силу: %s
                Основание: %s
                Кадровое событие № %d.

                Приказ сформирован информационной системой учёта кадров.
                """).formatted(
                request.employeeFullName(), request.employeeId(),
                request.oldPositionName(), request.newPositionName(),
                request.effectiveDate().format(DATE), request.reason(), request.eventId());
    }
}
