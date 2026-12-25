package ru.hr.backend.hr.service;

import org.springframework.stereotype.Service;
import ru.hr.backend.clients.document.DocumentServiceClient;
import ru.hr.backend.clients.document.dto.DismissalDocumentRequest;
import ru.hr.backend.clients.employee.EmployeeServiceClient;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.hr.entity.HrRequest;

@Service
public class DismissalDocumentCoordinator {

    private final EmployeeServiceClient employeeService;
    private final DocumentServiceClient documentService;

    public DismissalDocumentCoordinator(
            EmployeeServiceClient employeeService,
            DocumentServiceClient documentService) {
        this.employeeService = employeeService;
        this.documentService = documentService;
    }

    public void createDismissalOrder(HrRequest request) {

        EmployeeResponse employee =
                employeeService.getEmployeeById(request.getEmployeeId());

        DismissalDocumentRequest documentRequest =
                new DismissalDocumentRequest(
                        request.getEmployeeId(),
                        request.getId(),
                        getFullName(employee),
                        request.getStartDate(),
                        request.getReason()
                );

        documentService.createDismissalOrder(documentRequest);
    }

    private String getFullName(EmployeeResponse employee) {
        return String.join(" ",
                employee.getLastName(),
                employee.getFirstName(),
                employee.getMiddleName() == null
                        ? ""
                        : employee.getMiddleName()
        ).trim();
    }
}