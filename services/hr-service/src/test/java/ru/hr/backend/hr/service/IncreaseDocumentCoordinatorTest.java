package ru.hr.backend.hr.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.clients.document.DocumentServiceClient;
import ru.hr.backend.clients.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.clients.organization.OrganizationServiceClient;
import ru.hr.backend.clients.organization.dto.PositionResponse;
import ru.hr.backend.hr.entity.HrRequest;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncreaseDocumentCoordinatorTest {
    @Mock private OrganizationServiceClient organizationService;
    @Mock private DocumentServiceClient documentService;
    @InjectMocks private IncreaseDocumentCoordinator coordinator;

    @Test void createDocument_UsesBeforeAndAfterPositions() {
        var employee = new EmployeeResponse();
        employee.setEmployeeId(7L);
        employee.setLastName("Иванов");
        employee.setFirstName("Иван");
        employee.setMiddleName("Иванович");
        employee.setPositionId(3L);
        when(organizationService.getPosition(3L)).thenReturn(new PositionResponse(3L, "Специалист", 1L));
        when(organizationService.getPosition(4L)).thenReturn(new PositionResponse(4L, "Руководитель", 1L));

        var request = new HrRequest();
        request.setId(25L);
        request.setEmployeeId(7L);
        request.setPositionId(4L);
        request.setStartDate(LocalDate.of(2026, 2, 1));
        request.setReason("Повышение");

        coordinator.createDocument(request, employee);

        ArgumentCaptor<IncreaseDocumentRequest> captor = ArgumentCaptor.forClass(IncreaseDocumentRequest.class);
        verify(documentService).createIncreaseOrder(captor.capture());
        var document = captor.getValue();
        assertAll(
                () -> assertEquals(7L, document.employeeId()),
                () -> assertEquals(25L, document.eventId()),
                () -> assertEquals("Иванов Иван Иванович", document.employeeFullName()),
                () -> assertEquals("Специалист", document.oldPositionName()),
                () -> assertEquals("Руководитель", document.newPositionName()),
                () -> assertEquals(LocalDate.of(2026, 2, 1), document.effectiveDate()),
                () -> assertEquals("Повышение", document.reason())
        );
    }
}
