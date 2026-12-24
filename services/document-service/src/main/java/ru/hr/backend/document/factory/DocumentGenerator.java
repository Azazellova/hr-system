package ru.hr.backend.document.factory;

import ru.hr.backend.document.builder.DocumentBuilder;
import ru.hr.backend.document.dto.HiringDocumentRequest;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.document.dto.VacationDocumentRequest;
import ru.hr.backend.document.model.DocumentType;
import ru.hr.backend.document.dto.DismissalDocumentRequest;

public interface DocumentGenerator {

    DocumentType getType();

    default DocumentBuilder createBuilder(HiringDocumentRequest request) {
        throw new UnsupportedOperationException(
                "Генератор не поддерживает документы о приёме"
        );
    }

    default String createContent(IncreaseDocumentRequest request) {
        throw new UnsupportedOperationException(
                "Генератор не поддерживает документы о повышении"
        );
    }

    default String createContent(SickLeaveDocumentRequest request) {
        throw new UnsupportedOperationException(
                "Генератор не поддерживает документы о больничном"
        );
    }

    default String createContent(VacationDocumentRequest request) {
        throw new UnsupportedOperationException(
                "Генератор не поддерживает документы об отпуске"
        );
    }

    default String createContent(DismissalDocumentRequest request) {
        throw new UnsupportedOperationException(
                "Генератор не поддерживает документы об увольнении"
        );
    }

    String getTitle();
}