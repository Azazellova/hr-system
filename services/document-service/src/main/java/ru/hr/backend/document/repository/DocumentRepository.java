package ru.hr.backend.document.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.hr.backend.document.entity.DocumentEntity;
import ru.hr.backend.document.model.DocumentType;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    List<DocumentEntity> findAllByEmployeeIdOrderByCreationDateDesc(Long employeeId);

    boolean existsByEventIdAndDocumentType(Long eventId, DocumentType documentType);

    Optional<DocumentEntity> findByEventIdAndDocumentType(
            Long eventId,
            DocumentType documentType
    );
}