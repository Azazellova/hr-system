package ru.hr.backend.document.factory;

import org.springframework.stereotype.Component;
import ru.hr.backend.document.builder.DismissalDocumentBuilder;
import ru.hr.backend.document.dto.DismissalDocumentRequest;
import ru.hr.backend.document.model.DocumentType;

@Component
public class DismissalDocumentGenerator implements DocumentGenerator {

    private final DismissalDocumentBuilder builder =
            new DismissalDocumentBuilder();

    @Override
    public DocumentType getType() {
        return DocumentType.DISMISSAL_ORDER;
    }

    @Override
    public String createContent(DismissalDocumentRequest request) {
        return builder.build(request);
    }

    @Override
    public String getTitle() {
        return "Приказ об увольнении";
    }
}