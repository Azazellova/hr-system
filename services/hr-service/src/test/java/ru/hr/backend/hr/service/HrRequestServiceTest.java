package ru.hr.backend.hr.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.clients.employee.EmployeeServiceClient;
import ru.hr.backend.clients.organization.OrganizationServiceClient;
import ru.hr.backend.hr.dto.HrRequestCreate;
import ru.hr.backend.hr.entity.HrRequestType;
import ru.hr.backend.hr.repository.HrRequestRepository;
import ru.hr.backend.hr.strategy.HrRequestStrategyFactory;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import ru.hr.backend.clients.auth.AuthServiceClient;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование HrRequestService")
class HrRequestServiceTest {
    @Mock HrRequestRepository repository;
    @Mock EmployeeServiceClient employeeService;
    @Mock OrganizationServiceClient organizationService;
    @Mock PersonnelService personnelService;
    @Mock HrRequestStrategyFactory strategyFactory;
    @Mock HiringDocumentCoordinator hiringDocuments;
    @Mock AuthServiceClient authService;
    @InjectMocks HrRequestService service;

    private HrRequestCreate baseRequest() {
        HrRequestCreate request = new HrRequestCreate();
        request.setType(HrRequestType.DISMISSAL);
        request.setEmployeeId(10L);
        request.setReason("Личное заявление");
        request.setStartDate(LocalDate.of(2026, 1, 1));
        return request;
    }

    @Test void create_MissingType_ThrowsException() {
        HrRequestCreate request = baseRequest(); request.setType(null);
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test void create_NonHiringWithoutEmployeeId_ThrowsException() {
        HrRequestCreate request = baseRequest(); request.setEmployeeId(null);
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test void create_BlankReason_ThrowsException() {
        HrRequestCreate request = baseRequest(); request.setReason("   ");
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test void create_ReasonLongerThan500Characters_ThrowsException() {
        HrRequestCreate request = baseRequest(); request.setReason("x".repeat(501));
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test void create_EndDateBeforeStartDate_ThrowsException() {
        HrRequestCreate request = baseRequest();
        request.setStartDate(LocalDate.of(2026, 5, 10));
        request.setEndDate(LocalDate.of(2026, 5, 9));
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }

    @Test void create_VacationWithoutPeriod_ThrowsException() {
        HrRequestCreate request = baseRequest(); request.setType(HrRequestType.VACATION);
        assertThrows(IllegalArgumentException.class, () -> service.create(request));
    }
}
