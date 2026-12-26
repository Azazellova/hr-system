
package ru.hr.backend.hr.strategy;

import org.springframework.stereotype.Component;
import ru.hr.backend.clients.employee.dto.EmployeeRequest;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.clients.employee.EmployeeServiceClient;
import ru.hr.backend.hr.entity.HrRequest;
import ru.hr.backend.hr.entity.HrRequestType;

import ru.hr.backend.accounting.PayrollService;
import java.time.LocalDate;

@Component
public class HiringStrategy implements HrRequestStrategy {

    private final EmployeeServiceClient employeeService;

    private final PayrollService payroll;

    public HiringStrategy(EmployeeServiceClient employeeService, PayrollService payroll) {
        this.payroll = payroll;
        this.employeeService = employeeService;
    }

    @Override
    public HrRequestType getType() {
        return HrRequestType.HIRING;
    }

    @Override
    public void approve(HrRequest request) {

        // Проверяем оклад ДО создания сотрудника
        payroll.getContractSalary(request.getPositionId());

        // Повторное согласование после сбоя: сотрудник уже создан
        if (request.getEmployeeId() != null) {
            return;
        }

        EmployeeRequest employee = new EmployeeRequest();

        employee.setLastName(request.getLastName());
        employee.setFirstName(request.getFirstName());
        employee.setMiddleName(request.getMiddleName());
        employee.setBirthDate(request.getBirthDate());
        employee.setPhone(request.getPhone());
        employee.setEmail(request.getEmail());
        employee.setAddress(request.getAddress());

        employee.setDepartmentId(request.getDepartmentId());
        employee.setPositionId(request.getPositionId());

        employee.setEmploymentDate(
                request.getStartDate() == null
                        ? LocalDate.now()
                        : request.getStartDate()
        );

        employee.setWorkSchedule(request.getWorkSchedule());
        employee.setIsActive(true);
        employee.setEmploymentStatus("ACTIVE");

        EmployeeResponse created =
                employeeService.createEmployee(employee);

        request.setEmployeeId(created.getEmployeeId());
    }
}
