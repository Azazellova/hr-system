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
import ru.hr.backend.hr.dto.IncreaseRequestCreate;
import ru.hr.backend.hr.dto.DismissalRequestCreate;
import ru.hr.backend.hr.dto.VacationRequestCreate;
import ru.hr.backend.hr.dto.SickLeaveRequestCreate;
import ru.hr.backend.hr.entity.HrRequest;
import ru.hr.backend.hr.entity.HrRequestStatus;
import ru.hr.backend.clients.organization.dto.PositionResponse;
import ru.hr.backend.hr.entity.HrRequestType;
import ru.hr.backend.hr.repository.HrRequestRepository;
import ru.hr.backend.hr.strategy.HrRequestStrategyFactory;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import ru.hr.backend.clients.auth.AuthServiceClient;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
    @Mock IncreaseDocumentCoordinator increaseDocuments;
    @Mock AbsenceDocumentCoordinator absenceDocuments;
    @Mock DismissalDocumentCoordinator dismissalDocuments;
    @InjectMocks HrRequestService service;

    private HrRequestCreate baseRequest() {
        HrRequestCreate request = new HrRequestCreate();
        request.setType(HrRequestType.DISMISSAL);
        request.setEmployeeId(10L);
        request.setReason("Личное заявление");
        request.setStartDate(LocalDate.of(2026, 1, 1));
        return request;
    }

    @Test void createIncrease_ValidRequest_SavesPendingIncrease() {
        var input = new IncreaseRequestCreate();
        input.setEmployeeId(10L);
        input.setPositionId(20L);
        input.setStartDate(LocalDate.of(2026, 2, 1));
        input.setReason("Повышение");
        when(organizationService.getPosition(20L)).thenReturn(new PositionResponse(20L, "Руководитель", 2L));
        when(repository.save(any(HrRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HrRequest result = service.createIncrease(input);

        assertEquals(HrRequestType.INCREASE, result.getType());
        assertEquals(HrRequestStatus.PENDING, result.getStatus());
        assertEquals(10L, result.getEmployeeId());
        assertEquals(20L, result.getPositionId());
        verify(employeeService).getEmployeeById(10L);
        verify(repository).save(any(HrRequest.class));
    }

    @Test void createDismissal_ValidRequest_SavesPendingDismissal() {
        var input = new DismissalRequestCreate();
        input.setEmployeeId(10L);
        input.setStartDate(LocalDate.of(2026, 2, 1));
        input.setReason("Собственное желание");
        when(repository.save(any(HrRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HrRequest result = service.createDismissal(input);

        assertEquals(HrRequestType.DISMISSAL, result.getType());
        assertEquals(HrRequestStatus.PENDING, result.getStatus());
        verify(employeeService).getEmployeeById(10L);
    }

    @Test void createVacation_ValidPeriod_SavesPendingVacation() {
        var input = new VacationRequestCreate();
        input.setEmployeeId(10L);
        input.setStartDate(LocalDate.of(2026, 7, 1));
        input.setEndDate(LocalDate.of(2026, 7, 14));
        input.setReason("Ежегодный отпуск");
        when(repository.save(any(HrRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HrRequest result = service.createVacation(input);

        assertEquals(HrRequestType.VACATION, result.getType());
        assertEquals(HrRequestStatus.PENDING, result.getStatus());
        assertEquals(input.getStartDate(), result.getStartDate());
        assertEquals(input.getEndDate(), result.getEndDate());
    }

    @Test void createSickLeave_ValidPeriod_SavesPendingSickLeave() {
        var input = new SickLeaveRequestCreate();
        input.setEmployeeId(10L);
        input.setStartDate(LocalDate.of(2026, 3, 1));
        input.setEndDate(LocalDate.of(2026, 3, 5));
        input.setReason("Временная нетрудоспособность");
        when(repository.save(any(HrRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HrRequest result = service.createSickLeave(input);

        assertEquals(HrRequestType.SICK_LEAVE, result.getType());
        assertEquals(HrRequestStatus.PENDING, result.getStatus());
        assertEquals(input.getStartDate(), result.getStartDate());
        assertEquals(input.getEndDate(), result.getEndDate());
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
