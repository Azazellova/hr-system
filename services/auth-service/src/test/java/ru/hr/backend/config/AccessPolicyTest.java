package ru.hr.backend.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccessPolicyTest {
    private final AccessPolicy policy = new AccessPolicy();

    @Test
    void employeeSelfServiceEndpointsAreLimitedToVacationAndSickLeave() {
        assertTrue(policy.isEmployeeSelfServiceCreate("POST", "/hr/requests/sick-leaves"));
        assertTrue(policy.isEmployeeSelfServiceCreate("POST", "/hr/requests/vacations"));
        assertFalse(policy.isEmployeeSelfServiceCreate("POST", "/hr/requests/hiring"));
        assertFalse(policy.isEmployeeSelfServiceCreate("GET", "/hr/requests/sick-leaves"));
    }

    @Test
    void organizationReferenceDataIsReadOnly() {
        assertTrue(policy.isOrganizationRead("GET", "/departments"));
        assertTrue(policy.isOrganizationRead("GET", "/departments/tree"));
        assertTrue(policy.isOrganizationRead("GET", "/positions?departmentId=7"));
        assertFalse(policy.isOrganizationRead("POST", "/departments"));
        assertFalse(policy.isOrganizationRead("DELETE", "/positions/7"));
    }

    @Test
    void adminCanManageDirectoriesButNotHrRequests() {
        assertTrue(policy.isAdminManagementRequest("POST", "/departments"));
        assertTrue(policy.isAdminManagementRequest("PUT", "/employees/7"));
        assertFalse(policy.isAdminManagementRequest("POST", "/hr/requests/sick-leaves"));
    }
}
