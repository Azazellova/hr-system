package ru.hr.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import ru.hr.backend.client.EmployeeServiceClient;
import ru.hr.backend.client.OrganizationServiceClient;
import ru.hr.backend.config.AccessPolicy;
import ru.hr.backend.config.RoleConstants;

import java.util.List;

@Service
public class AccessService {
    private final AccessPolicy policy;
    private final OrganizationServiceClient organizationClient;
    private final EmployeeServiceClient employeeClient;

    public AccessService(AccessPolicy policy,
                         OrganizationServiceClient organizationClient,
                         EmployeeServiceClient employeeClient) {
        this.policy = policy;
        this.organizationClient = organizationClient;
        this.employeeClient = employeeClient;
    }

    public boolean checkAccess(Long requesterId, Long roleId, String method, String path) {
        if (requesterId == null || roleId == null || method == null || path == null) return false;

        if (policy.isHr(roleId)) return true;

        if (policy.isAdmin(roleId)) {
            if (policy.isAdminManagementRequest(method, path)) return true;
            Long requestedEmployeeId = policy.employeeIdFromPath(method, path);
            return requesterId.equals(requestedEmployeeId);
        }

        if (!RoleConstants.EMPLOYEE.equals(roleId)) return false;

        // Employees may submit only their own vacation and sick-leave requests.
        // The controller additionally validates employeeId from the JSON body
        // against the authenticated ID supplied by the Gateway.
        if (policy.isEmployeeSelfServiceCreate(method, path)) return true;

        if (!policy.isGet(method)) return false;

        // Department and position names/IDs are reference data, not private records.
        if (policy.isOrganizationRead(method, path)) return true;

        Long requestedEmployeeId = policy.employeeIdFromPath(method, path);
        if (requesterId.equals(requestedEmployeeId)) return true;

        try {
            List<Long> managedDepartments = organizationClient.getManagedDepartmentIds(requesterId);
            if (managedDepartments.isEmpty()) return false;

            if (requestedEmployeeId != null) {
                Long targetDepartment = employeeClient.getDepartmentId(requestedEmployeeId);
                return targetDepartment != null && managedDepartments.contains(targetDepartment);
            }

            Long requestedDepartmentId = policy.departmentIdFromPath(method, path);
            return requestedDepartmentId != null && managedDepartments.contains(requestedDepartmentId);
        } catch (RestClientException ex) {
            // Fail closed: if a service needed for the decision is unavailable, deny access.
            return false;
        }
    }
}
