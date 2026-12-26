package ru.hr.backend.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import ru.hr.backend.client.EmployeeServiceClient;
import ru.hr.backend.client.OrganizationServiceClient;
import ru.hr.backend.config.AccessPolicy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование AccessService")
class AccessServiceTest {
    @Mock OrganizationServiceClient organization;
    @Mock EmployeeServiceClient employees;
    private AccessService service;
    @org.junit.jupiter.api.BeforeEach
    void setUp() { service = new AccessService(new ru.hr.backend.config.AccessPolicy(), organization, employees); }

    @Test void checkAccess_HrRole_AllowsRequest() {
        assertTrue(service.checkAccess(1L, 1L, "POST", "/anything"));
    }

    @Test void checkAccess_NullArgument_DeniesRequest() {
        assertFalse(service.checkAccess(null, 2L, "GET", "/employees/1"));
    }

    @Test void checkAccess_EmployeeReadsOwnProfile_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "GET", "/employees/15"));
    }

    @Test void checkAccess_EmployeeReadsOwnHrRequests_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "GET", "/hr/requests/employee/15"));
    }

    @Test void checkAccess_EmployeeReadsAnotherEmployeesHrRequests_DeniesRequest() {
        when(organization.getManagedDepartmentIds(15L)).thenReturn(java.util.List.of());
        assertFalse(service.checkAccess(15L, 2L, "GET", "/hr/requests/employee/25"));
    }

    @Test void checkAccess_ManagerReadsEmployeeFromManagedDepartment_AllowsRequest() {
        when(organization.getManagedDepartmentIds(15L)).thenReturn(java.util.List.of(3L));
        when(employees.getDepartmentId(25L)).thenReturn(3L);
        assertTrue(service.checkAccess(15L, 2L, "GET", "/employees/25"));
    }

    @Test void checkAccess_EmployeeWritesData_DeniesRequest() {
        assertFalse(service.checkAccess(15L, 2L, "POST", "/employees/15"));
    }

    @Test void checkAccess_UnknownRole_DeniesRequest() {
        assertFalse(service.checkAccess(15L, 99L, "GET", "/employees/15"));
    }

    @Test void checkAccess_OrganizationServiceUnavailable_DeniesRequest() {
        when(organization.getManagedDepartmentIds(15L)).thenThrow(new RestClientException("service unavailable"));
        assertFalse(service.checkAccess(15L, 2L, "GET", "/employees/25"));
    }

    @Test void checkAccess_EmployeeReadsDepartmentDirectory_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "GET", "/departments"));
    }

    @Test void checkAccess_EmployeeReadsDepartmentTree_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "GET", "/departments/tree"));
    }

    @Test void checkAccess_EmployeeReadsPositionsWithDepartmentFilter_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "GET", "/positions?departmentId=3"));
    }

    @Test void checkAccess_EmployeeCreatesOwnSickLeave_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "POST", "/hr/requests/sick-leaves"));
    }

    @Test void checkAccess_EmployeeCreatesOwnVacation_AllowsRequest() {
        assertTrue(service.checkAccess(15L, 2L, "POST", "/hr/requests/vacations"));
    }

    @Test void checkAccess_EmployeeCannotCreateHiringRequest_DeniesRequest() {
        assertFalse(service.checkAccess(15L, 2L, "POST", "/hr/requests/hiring"));
    }

    @Test void checkAccess_AdminCanManageOrganization_AllowsRequest() {
        assertTrue(service.checkAccess(4L, 4L, "POST", "/departments"));
    }

    @Test void checkAccess_AdminCannotApproveHrRequest_DeniesRequest() {
        assertFalse(service.checkAccess(4L, 4L, "POST", "/hr/requests/12/approve"));
    }
}
