package ru.hr.backend.document.factory;

import org.springframework.stereotype.Component;
import ru.hr.backend.document.builder.VacationDocumentBuilder;
import ru.hr.backend.document.dto.VacationDocumentRequest;
import ru.hr.backend.document.model.DocumentType;

@Component
public class VacationDocumentGenerator implements DocumentGenerator {

    @Override
    public DocumentType getType() {
        return DocumentType.VACATION_ORDER;
    }

    @Override
    public String getTitle() {
        return "Приказ о предоставлении отпуска";
    }

    @Override
    public String createContent(VacationDocumentRequest request) {
        return new VacationDocumentBuilder().build(request);
    }
}