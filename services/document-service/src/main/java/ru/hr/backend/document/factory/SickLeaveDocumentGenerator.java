package ru.hr.backend.document.factory;

import org.springframework.stereotype.Component;
import ru.hr.backend.document.builder.SickLeaveDocumentBuilder;
import ru.hr.backend.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.document.model.DocumentType;

@Component
public class SickLeaveDocumentGenerator implements DocumentGenerator {

    @Override
    public DocumentType getType() {
        return DocumentType.SICK_LEAVE_CERTIFICATE;
    }

    @Override
    public String getTitle() {
        return "Уведомление о периоде временной нетрудоспособности";
    }

    @Override
    public String createContent(SickLeaveDocumentRequest request) {
        return new SickLeaveDocumentBuilder().build(request);
    }
}