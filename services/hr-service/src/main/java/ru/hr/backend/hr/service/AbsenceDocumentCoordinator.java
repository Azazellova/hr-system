package ru.hr.backend.hr.service;

import org.springframework.stereotype.Service;
import ru.hr.backend.clients.document.DocumentServiceClient;
import ru.hr.backend.clients.document.dto.SickLeaveDocumentRequest;
import ru.hr.backend.clients.document.dto.VacationDocumentRequest;
import ru.hr.backend.clients.employee.EmployeeServiceClient;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.hr.entity.HrRequest;

@Service
public class AbsenceDocumentCoordinator {

    private final EmployeeServiceClient employeeService;
    private final DocumentServiceClient documentService;

    public AbsenceDocumentCoordinator(
            EmployeeServiceClient employeeService,
            DocumentServiceClient documentService) {
        this.employeeService = employeeService;
        this.documentService = documentService;
    }

    public void createSickLeaveDocument(HrRequest request) {

        EmployeeResponse employee =
                employeeService.getEmployeeById(request.getEmployeeId());

        SickLeaveDocumentRequest documentRequest =
                new SickLeaveDocumentRequest(
                        request.getEmployeeId(),
                        request.getId(),
                        getFullName(employee),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getReason()
                );

        documentService.createSickLeaveDocument(documentRequest);
    }

    public void createVacationOrder(HrRequest request) {

        EmployeeResponse employee =
                employeeService.getEmployeeById(request.getEmployeeId());

        VacationDocumentRequest documentRequest =
                new VacationDocumentRequest(
                        request.getEmployeeId(),
                        request.getId(),
                        getFullName(employee),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getReason()
                );

        documentService.createVacationOrder(documentRequest);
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