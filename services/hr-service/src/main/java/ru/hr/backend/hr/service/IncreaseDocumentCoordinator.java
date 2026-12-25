package ru.hr.backend.hr.service;

import org.springframework.stereotype.Service;
import ru.hr.backend.clients.document.DocumentServiceClient;
import ru.hr.backend.clients.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.clients.organization.OrganizationServiceClient;
import ru.hr.backend.clients.organization.dto.PositionResponse;
import ru.hr.backend.hr.entity.HrRequest;

@Service
public class IncreaseDocumentCoordinator {
    private final OrganizationServiceClient organizationService;
    private final DocumentServiceClient documentService;

    public IncreaseDocumentCoordinator(OrganizationServiceClient organizationService,
                                       DocumentServiceClient documentService) {
        this.organizationService = organizationService;
        this.documentService = documentService;
    }

    public void createDocument(HrRequest request, EmployeeResponse employeeBefore) {
        if (employeeBefore == null || employeeBefore.getPositionId() == null) {
            throw new IllegalStateException("Не удалось определить прежнюю должность сотрудника");
        }
        PositionResponse oldPosition = organizationService.getPosition(employeeBefore.getPositionId());
        PositionResponse newPosition = organizationService.getPosition(request.getPositionId());
        String fullName = String.join(" ", employeeBefore.getLastName(), employeeBefore.getFirstName(),
                employeeBefore.getMiddleName() == null ? "" : employeeBefore.getMiddleName()).trim();

        documentService.createIncreaseOrder(new IncreaseDocumentRequest(
                request.getEmployeeId(), request.getId(), fullName, oldPosition.name(),
                newPosition.name(), request.getStartDate(), request.getReason()));
    }
}
