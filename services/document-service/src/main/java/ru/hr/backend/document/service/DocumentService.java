package ru.hr.backend.document.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hr.backend.document.dto.DocumentResponse;
import ru.hr.backend.document.dto.HiringDocumentRequest;
import ru.hr.backend.document.entity.DocumentEntity;
import ru.hr.backend.document.factory.DocumentFactory;
import ru.hr.backend.document.factory.DocumentGenerator;
import ru.hr.backend.document.model.DocumentStatus;
import ru.hr.backend.document.model.DocumentType;
import ru.hr.backend.document.repository.DocumentRepository;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.document.dto.VacationDocumentRequest;
import ru.hr.backend.document.dto.DismissalDocumentRequest;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentService {
    private final DocumentRepository repository;
    private final DocumentFactory factory;

    public DocumentService(DocumentRepository repository, DocumentFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    @Transactional
    public List<DocumentResponse> createHiringDocuments(HiringDocumentRequest request) {
        DocumentType[] types = {
                DocumentType.EMPLOYMENT_CONTRACT,
                DocumentType.HIRING_ORDER
        };

        return java.util.Arrays.stream(types)
                .map(type -> createOne(request, type))
                .toList();
    }

    @Transactional
    public DocumentResponse createIncreaseOrder(
            IncreaseDocumentRequest request) {

        DocumentType type = DocumentType.INCREASE_ORDER;

        return repository.findByEventIdAndDocumentType(request.eventId(), type)
                .map(this::toResponse)
                .orElseGet(() -> {
                    DocumentGenerator generator = factory.getGenerator(type);
                    String content = generator.createContent(request);

                    DocumentEntity entity = new DocumentEntity(
                            request.employeeId(),
                            request.eventId(),
                            type,
                            generator.getTitle(),
                            LocalDateTime.now(),
                            content,
                            DocumentStatus.CREATED
                    );

                    return toResponse(repository.save(entity));
                });
    }

    @Transactional
    public DocumentResponse createDismissalOrder(
            DismissalDocumentRequest request) {

        DocumentType type = DocumentType.DISMISSAL_ORDER;

        return repository.findByEventIdAndDocumentType(request.getEventId(), type)
                .map(this::toResponse)
                .orElseGet(() -> {
                    DocumentGenerator generator = factory.getGenerator(type);
                    String content = generator.createContent(request);

                    DocumentEntity entity = new DocumentEntity(
                            request.getEmployeeId(),
                            request.getEventId(),
                            type,
                            generator.getTitle(),
                            LocalDateTime.now(),
                            content,
                            DocumentStatus.CREATED
                    );

                    return toResponse(repository.save(entity));
                });
    }

    @Transactional
    public DocumentResponse createSickLeaveDocument(
            SickLeaveDocumentRequest request) {

        DocumentType type = DocumentType.SICK_LEAVE_CERTIFICATE;

        return repository.findByEventIdAndDocumentType(request.eventId(), type)
                .map(this::toResponse)
                .orElseGet(() -> {
                    DocumentGenerator generator = factory.getGenerator(type);
                    String content = generator.createContent(request);

                    DocumentEntity entity = new DocumentEntity(
                            request.employeeId(),
                            request.eventId(),
                            type,
                            generator.getTitle(),
                            LocalDateTime.now(),
                            content,
                            DocumentStatus.CREATED
                    );

                    return toResponse(repository.save(entity));
                });
    }

    @Transactional
    public DocumentResponse createVacationOrder(
            VacationDocumentRequest request) {

        DocumentType type = DocumentType.VACATION_ORDER;

        return repository.findByEventIdAndDocumentType(request.eventId(), type)
                .map(this::toResponse)
                .orElseGet(() -> {
                    DocumentGenerator generator = factory.getGenerator(type);
                    String content = generator.createContent(request);

                    DocumentEntity entity = new DocumentEntity(
                            request.employeeId(),
                            request.eventId(),
                            type,
                            generator.getTitle(),
                            LocalDateTime.now(),
                            content,
                            DocumentStatus.CREATED
                    );

                    return toResponse(repository.save(entity));
                });
    }

    private DocumentResponse createOne(HiringDocumentRequest request, DocumentType type) {
        if (repository.existsByEventIdAndDocumentType(request.eventId(), type)) {
            throw new IllegalArgumentException(
                    "Документ типа " + type + " для события " + request.eventId() + " уже существует"
            );
        }

        DocumentGenerator generator = factory.getGenerator(type);
        String content = generator.createBuilder(request).build();

        DocumentEntity entity = new DocumentEntity(
                request.employeeId(),
                request.eventId(),
                type,
                generator.getTitle(),
                LocalDateTime.now(),
                content,
                DocumentStatus.CREATED
        );

        return toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getEmployeeDocuments(Long employeeId) {
        return repository.findAllByEmployeeIdOrderByCreationDateDesc(employeeId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(Long documentId) {
        DocumentEntity entity = repository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));
        return toResponse(entity);
    }

    private DocumentResponse toResponse(DocumentEntity e) {
        return new DocumentResponse(e.getDocumentId(), e.getEmployeeId(), e.getEventId(),
                e.getDocumentType(), e.getTitle(), e.getCreationDate(), e.getStatus(), e.getContent());
    }
}
