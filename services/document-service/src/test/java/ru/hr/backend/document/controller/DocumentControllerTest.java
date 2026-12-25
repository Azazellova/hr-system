package ru.hr.backend.document.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.document.dto.*;
import ru.hr.backend.document.service.DocumentService;
import ru.hr.backend.document.model.DocumentType;
import ru.hr.backend.document.model.DocumentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {
    @Mock private DocumentService service;
    @InjectMocks private DocumentController controller;

    private DocumentResponse response(DocumentType type) {
        return new DocumentResponse(1L, 10L, 20L, type, "Тестовый документ",
                LocalDateTime.of(2026, 1, 1, 10, 0), DocumentStatus.CREATED, "Текст документа");
    }

    @Test void createIncreaseOrder_DelegatesToService() {
        var request = new IncreaseDocumentRequest(10L, 20L, "Иван Иванов", "Специалист",
                "Руководитель", LocalDate.of(2026, 2, 1), "Повышение");
        var expected = response(DocumentType.INCREASE_ORDER);
        when(service.createIncreaseOrder(request)).thenReturn(expected);

        assertEquals(expected, controller.createIncreaseOrder(request));
        verify(service).createIncreaseOrder(request);
    }

    @Test void createSickLeaveDocument_DelegatesToService() {
        var request = new SickLeaveDocumentRequest(10L, 21L, "Иван Иванов",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), "Больничный лист");
        var expected = response(DocumentType.SICK_LEAVE_CERTIFICATE);
        when(service.createSickLeaveDocument(request)).thenReturn(expected);

        assertEquals(expected, controller.createSickLeaveDocument(request));
        verify(service).createSickLeaveDocument(request);
    }

    @Test void createVacationOrder_DelegatesToService() {
        var request = new VacationDocumentRequest(10L, 22L, "Иван Иванов",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 14), "Ежегодный отпуск");
        var expected = response(DocumentType.VACATION_ORDER);
        when(service.createVacationOrder(request)).thenReturn(expected);

        assertEquals(expected, controller.createVacationOrder(request));
        verify(service).createVacationOrder(request);
    }

    @Test void createDismissalOrder_DelegatesToService() {
        var request = new DismissalDocumentRequest(10L, 23L, "Иван Иванов",
                LocalDate.of(2026, 8, 1), "Собственное желание");
        var expected = response(DocumentType.DISMISSAL_ORDER);
        when(service.createDismissalOrder(request)).thenReturn(expected);

        assertEquals(expected, controller.createDismissalOrder(request));
        verify(service).createDismissalOrder(request);
    }

    @Test void getEmployeeDocuments_ReturnsAllDocumentTypes() {
        var expected = List.of(response(DocumentType.INCREASE_ORDER), response(DocumentType.VACATION_ORDER));
        when(service.getEmployeeDocuments(10L)).thenReturn(expected);

        assertEquals(expected, controller.getEmployeeDocuments(10L));
        verify(service).getEmployeeDocuments(10L);
    }
}
