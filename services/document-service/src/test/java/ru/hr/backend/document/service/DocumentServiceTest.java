package ru.hr.backend.document.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.document.dto.HiringDocumentRequest;
import ru.hr.backend.document.entity.DocumentEntity;
import ru.hr.backend.document.factory.DocumentFactory;
import ru.hr.backend.document.factory.DocumentGenerator;
import ru.hr.backend.document.builder.DocumentBuilder;
import ru.hr.backend.document.model.DocumentType;
import ru.hr.backend.document.repository.DocumentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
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
    @Test void getDocument_MissingId_ThrowsNotFoundException() {
        when(repository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(DocumentNotFoundException.class, () -> service.getDocument(77L));
    }
    @Test void getEmployeeDocuments_NoDocuments_ReturnsEmptyList() {
        when(repository.findAllByEmployeeIdOrderByCreationDateDesc(5L)).thenReturn(java.util.List.of());
        assertTrue(service.getEmployeeDocuments(5L).isEmpty());
    }
}
