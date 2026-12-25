package ru.hr.backend.document.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.document.dto.HiringDocumentRequest;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.document.dto.VacationDocumentRequest;
import ru.hr.backend.document.dto.DismissalDocumentRequest;
import ru.hr.backend.document.entity.DocumentEntity;
import ru.hr.backend.document.factory.DocumentFactory;
import ru.hr.backend.document.factory.DocumentGenerator;
import ru.hr.backend.document.builder.DocumentBuilder;
import ru.hr.backend.document.model.DocumentType;
import ru.hr.backend.document.repository.DocumentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование DocumentService")
class DocumentServiceTest {
    @Mock DocumentRepository repository;
    @Mock DocumentFactory factory;
    @Mock DocumentGenerator generator;
    @Mock DocumentBuilder builder;
    @InjectMocks DocumentService service;
    private HiringDocumentRequest request() {
        return new HiringDocumentRequest(5L, 10L, "Иван Иванов", "Разработка", "Разработчик", LocalDate.of(2025,1,1), new BigDecimal("50000"), "ООО Ромашка", "Д-10");
    }
    @Test void createHiringDocuments_NewEvent_CreatesTwoDocuments() {
        when(repository.existsByEventIdAndDocumentType(anyLong(), any())).thenReturn(false);
        when(factory.getGenerator(any())).thenReturn(generator);
        when(generator.createBuilder(any())).thenReturn(builder);
        when(builder.build()).thenReturn("Содержимое");
        when(generator.getTitle()).thenReturn("Документ");
        when(repository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));
        var result = service.createHiringDocuments(request());
        assertEquals(2, result.size()); verify(repository, times(2)).save(any(DocumentEntity.class));
    }
    @Test void createHiringDocuments_DuplicateFirstDocument_ThrowsException() {
        when(repository.existsByEventIdAndDocumentType(10L, DocumentType.EMPLOYMENT_CONTRACT)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createHiringDocuments(request()));
    }
    @Test void createIncreaseOrder_NewEvent_SavesIncreaseOrder() {
        var request = new IncreaseDocumentRequest(5L, 11L, "Иван Иванов", "Специалист",
                "Руководитель", LocalDate.of(2026, 2, 1), "Повышение");
        when(repository.findByEventIdAndDocumentType(11L, DocumentType.INCREASE_ORDER))
                .thenReturn(Optional.empty());
        when(factory.getGenerator(DocumentType.INCREASE_ORDER)).thenReturn(generator);
        when(generator.createContent(request)).thenReturn("Приказ о повышении");
        when(generator.getTitle()).thenReturn("Приказ о повышении");
        when(repository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.createIncreaseOrder(request);

        assertEquals(DocumentType.INCREASE_ORDER, result.documentType());
        assertEquals("Приказ о повышении", result.content());
        verify(repository).save(any(DocumentEntity.class));
    }

    @Test void createSickLeaveDocument_NewEvent_SavesCertificate() {
        var request = new SickLeaveDocumentRequest(5L, 12L, "Иван Иванов",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), "Больничный лист");
        when(repository.findByEventIdAndDocumentType(12L, DocumentType.SICK_LEAVE_CERTIFICATE))
                .thenReturn(Optional.empty());
        when(factory.getGenerator(DocumentType.SICK_LEAVE_CERTIFICATE)).thenReturn(generator);
        when(generator.createContent(request)).thenReturn("Уведомление о больничном");
        when(generator.getTitle()).thenReturn("Уведомление о больничном");
        when(repository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.createSickLeaveDocument(request);

        assertEquals(DocumentType.SICK_LEAVE_CERTIFICATE, result.documentType());
        assertEquals("Уведомление о больничном", result.content());
        verify(repository).save(any(DocumentEntity.class));
    }

    @Test void createVacationOrder_NewEvent_SavesVacationOrder() {
        var request = new VacationDocumentRequest(5L, 13L, "Иван Иванов",
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 14), "Ежегодный отпуск");
        when(repository.findByEventIdAndDocumentType(13L, DocumentType.VACATION_ORDER))
                .thenReturn(Optional.empty());
        when(factory.getGenerator(DocumentType.VACATION_ORDER)).thenReturn(generator);
        when(generator.createContent(request)).thenReturn("Приказ об отпуске");
        when(generator.getTitle()).thenReturn("Приказ об отпуске");
        when(repository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.createVacationOrder(request);

        assertEquals(DocumentType.VACATION_ORDER, result.documentType());
        assertEquals("Приказ об отпуске", result.content());
        verify(repository).save(any(DocumentEntity.class));
    }

    @Test void createDismissalOrder_NewEvent_SavesDismissalOrder() {
        var request = new DismissalDocumentRequest(5L, 14L, "Иван Иванов",
                LocalDate.of(2026, 8, 1), "Собственное желание");
        when(repository.findByEventIdAndDocumentType(14L, DocumentType.DISMISSAL_ORDER))
                .thenReturn(Optional.empty());
        when(factory.getGenerator(DocumentType.DISMISSAL_ORDER)).thenReturn(generator);
        when(generator.createContent(request)).thenReturn("Приказ об увольнении");
        when(generator.getTitle()).thenReturn("Приказ об увольнении");
        when(repository.save(any(DocumentEntity.class))).thenAnswer(i -> i.getArgument(0));

        var result = service.createDismissalOrder(request);

        assertEquals(DocumentType.DISMISSAL_ORDER, result.documentType());
        assertEquals("Приказ об увольнении", result.content());
        verify(repository).save(any(DocumentEntity.class));
    }

    @Test void createSickLeaveDocument_ExistingEvent_ReturnsExistingDocument() {
        var request = new SickLeaveDocumentRequest(5L, 15L, "Иван Иванов",
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), "Больничный лист");
        var existing = new DocumentEntity(5L, 15L, DocumentType.SICK_LEAVE_CERTIFICATE,
                "Больничный", java.time.LocalDateTime.now(), "Уже создан",
                ru.hr.backend.document.model.DocumentStatus.CREATED);
        when(repository.findByEventIdAndDocumentType(15L, DocumentType.SICK_LEAVE_CERTIFICATE))
                .thenReturn(Optional.of(existing));

        var result = service.createSickLeaveDocument(request);

        assertEquals("Уже создан", result.content());
        verify(repository, never()).save(any(DocumentEntity.class));
    }

    @Test void getDocument_MissingId_ThrowsNotFoundException() {
        when(repository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(DocumentNotFoundException.class, () -> service.getDocument(77L));
    }
    @Test void getEmployeeDocuments_NoDocuments_ReturnsEmptyList() {
        when(repository.findAllByEmployeeIdOrderByCreationDateDesc(5L)).thenReturn(java.util.List.of());
        assertTrue(service.getEmployeeDocuments(5L).isEmpty());
    }
}
