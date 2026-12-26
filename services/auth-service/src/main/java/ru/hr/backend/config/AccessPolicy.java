package ru.hr.backend.config;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AccessPolicy {
    private static final Pattern EMPLOYEE_PATH = Pattern.compile("^/employees/(\\d+)$");
    private static final Pattern EMPLOYEE_DEPARTMENT_PATH = Pattern.compile("^/employees/department/(\\d+)$");
    private static final Pattern DEPARTMENT_PATH = Pattern.compile("^/departments/(\\d+)$");
    private static final Pattern POSITION_PATH = Pattern.compile("^/positions/(\\d+)$");
    private static final Pattern DOCUMENTS_PATH = Pattern.compile("^/api/employees/(\\d+)/documents(?:/.*)?$");
    private static final Pattern HR_REQUESTS_PATH = Pattern.compile("^/hr/requests/employee/(\\d+)$");
    private static final Pattern DEPARTMENT_QUERY = Pattern.compile("(?:^|&)departmentId=(\\d+)(?:&|$)");

    public boolean isHr(Long roleId) {
        return RoleConstants.HR.equals(roleId);
    }

    public boolean isAdmin(Long roleId) {
        return RoleConstants.ADMIN.equals(roleId);
    }

    public boolean isGet(String method) {
        return HttpMethod.GET.matches(method);
    }

    public boolean isEmployeeSelfServiceCreate(String method, String pathAndQuery) {
        if (!HttpMethod.POST.matches(method)) return false;
        String path = pathOnly(pathAndQuery);
        return "/hr/requests/vacations".equals(path)
                || "/hr/requests/sick-leaves".equals(path);
    }

    /** Read-only organization reference data is available to every signed-in role. */
    public boolean isOrganizationRead(String method, String pathAndQuery) {
        if (!isGet(method)) return false;
        String path = pathOnly(pathAndQuery);
        return "/departments".equals(path)
                || "/departments/tree".equals(path)
                || DEPARTMENT_PATH.matcher(path).matches()
                || "/positions".equals(path)
                || POSITION_PATH.matcher(path).matches();
    }

    /** Admin manages employee and organization directories, but not HR requests. */
    public boolean isAdminManagementRequest(String method, String pathAndQuery) {
        if (!(HttpMethod.GET.matches(method)
                || HttpMethod.POST.matches(method)
                || HttpMethod.PUT.matches(method)
                || HttpMethod.PATCH.matches(method)
                || HttpMethod.DELETE.matches(method))) return false;
        String path = pathOnly(pathAndQuery);
        return path.equals("/employees") || path.startsWith("/employees/")
                || path.equals("/departments") || path.startsWith("/departments/")
                || path.equals("/positions") || path.startsWith("/positions/");
    }

    public Long employeeIdFromPath(String method, String pathAndQuery) {
        if (!isGet(method)) return null;
        String path = pathOnly(pathAndQuery);
        Matcher employee = EMPLOYEE_PATH.matcher(path);
        if (employee.matches()) return Long.valueOf(employee.group(1));
        Matcher documents = DOCUMENTS_PATH.matcher(path);
        if (documents.matches()) return Long.valueOf(documents.group(1));
        Matcher requests = HR_REQUESTS_PATH.matcher(path);
        return requests.matches() ? Long.valueOf(requests.group(1)) : null;
    }

    public Long departmentIdFromPath(String method, String pathAndQuery) {
        if (!isGet(method)) return null;
        String path = pathOnly(pathAndQuery);
        Matcher employeeDepartment = EMPLOYEE_DEPARTMENT_PATH.matcher(path);
        if (employeeDepartment.matches()) return Long.valueOf(employeeDepartment.group(1));
        Matcher department = DEPARTMENT_PATH.matcher(path);
        if (department.matches()) return Long.valueOf(department.group(1));
        if ("/positions".equals(path)) {
            int queryStart = pathAndQuery.indexOf('?');
            if (queryStart < 0 || queryStart == pathAndQuery.length() - 1) return null;
            String query = pathAndQuery.substring(queryStart + 1);
            Matcher matcher = DEPARTMENT_QUERY.matcher(query);
            if (!matcher.find()) return null;
            Long id = Long.valueOf(matcher.group(1));
            if (matcher.find()) return null;
            return id;
        }
        return null;
    }

    private String pathOnly(String pathAndQuery) {
        int queryStart = pathAndQuery.indexOf('?');
        return queryStart >= 0 ? pathAndQuery.substring(0, queryStart) : pathAndQuery;
    }
}
