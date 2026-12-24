package ru.hr.backend.document.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.hr.backend.document.dto.DocumentResponse;
import ru.hr.backend.document.dto.HiringDocumentRequest;
import ru.hr.backend.document.service.DocumentService;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.document.dto.VacationDocumentRequest;
import ru.hr.backend.document.dto.DismissalDocumentRequest;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DocumentController {
    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping("/documents/hiring")
    @ResponseStatus(HttpStatus.CREATED)
    public List<DocumentResponse> createHiringDocuments(
            @Valid @RequestBody HiringDocumentRequest request) {
        return service.createHiringDocuments(request);
    }

    @PostMapping("/documents/increases")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createIncreaseOrder(
            @Valid @RequestBody IncreaseDocumentRequest request) {
        return service.createIncreaseOrder(request);
    }

    @PostMapping("/documents/sick-leaves")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createSickLeaveDocument(
            @Valid @RequestBody SickLeaveDocumentRequest request) {
        return service.createSickLeaveDocument(request);
    }

    @PostMapping("/documents/vacations")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createVacationOrder(
            @Valid @RequestBody VacationDocumentRequest request) {
        return service.createVacationOrder(request);
    }

    @PostMapping("/documents/dismissals")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createDismissalOrder(
            @Valid @RequestBody DismissalDocumentRequest request) {
        return service.createDismissalOrder(request);
    }

    @GetMapping("/documents/{documentId}")
    public DocumentResponse getDocument(@PathVariable Long documentId) {
        return service.getDocument(documentId);
    }

    @GetMapping("/employees/{employeeId}/documents")
    public List<DocumentResponse> getEmployeeDocuments(@PathVariable Long employeeId) {
        return service.getEmployeeDocuments(employeeId);
    }
}
