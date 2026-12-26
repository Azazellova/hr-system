package ru.hr.backend.hr.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hr.backend.clients.employee.dto.EmployeeRequest;
import ru.hr.backend.clients.employee.dto.EmployeeResponse;
import ru.hr.backend.clients.employee.EmployeeServiceClient;
import ru.hr.backend.hr.event.PersonnelEvent;
import ru.hr.backend.clients.organization.OrganizationServiceClient;
import ru.hr.backend.clients.organization.dto.DepartmentResponse;
import ru.hr.backend.clients.organization.dto.PositionResponse;
import ru.hr.backend.hr.state.EmploymentState;
import ru.hr.backend.hr.state.EmploymentStates;

import java.time.LocalDate;

/** Facade: координирует кадровые операции через существующий сервис сотрудников. */
@Service
public class PersonnelService {
    private final EmployeeServiceClient employeeService;
    private final ApplicationEventPublisher eventPublisher;
    private final OrganizationServiceClient organizationService;

    public PersonnelService(EmployeeServiceClient employeeService, ApplicationEventPublisher eventPublisher,
                            OrganizationServiceClient organizationService) {
        this.employeeService = employeeService;
        this.eventPublisher = eventPublisher;
        this.organizationService = organizationService;
    }

    @Transactional
    public EmployeeResponse transfer(Long employeeId, Long departmentId, Long positionId, String reason) {
        EmployeeResponse current = employeeService.getEmployeeById(employeeId);
        EmploymentState state = EmploymentStates.from(current.getEmploymentStatus(), current.getIsActive());
        if ("DISMISSED".equalsIgnoreCase(state.status())) {
            throw new IllegalStateException("Нельзя перевести уволенного сотрудника");
        }

        DepartmentResponse department = organizationService.getDepartment(departmentId);
        PositionResponse position = organizationService.getPosition(positionId);
        if (!position.departmentId().equals(department.id())) {
            throw new IllegalArgumentException("Указанная должность не относится к выбранному подразделению");
        }

        EmployeeRequest request = toRequest(current);
        request.setDepartmentId(departmentId);
        request.setPositionId(positionId);
        EmployeeResponse updated = employeeService.updateEmployee(employeeId, request);
        publish(employeeId, "TRANSFER", updated.getEmploymentStatus(), reason);
        return updated;
    }

    @Transactional
    public EmployeeResponse activate(Long employeeId, String reason) {
        EmployeeResponse current = employeeService.getEmployeeById(employeeId);
        EmploymentState state = EmploymentStates.from(current.getEmploymentStatus(), current.getIsActive());
        state.activate();

        EmployeeRequest request = toRequest(current);
        request.setEmploymentStatus("ACTIVE");
        request.setIsActive(true);
        if (request.getEmploymentDate() == null) request.setEmploymentDate(LocalDate.now());
        request.setDismissalDate(null);
        EmployeeResponse updated = employeeService.updateEmployee(employeeId, request);
        publish(employeeId, "ACTIVATE", "ACTIVE", reason);
        return updated;
    }

    @Transactional
    public EmployeeResponse suspend(Long employeeId, String reason) {
        EmployeeResponse current = employeeService.getEmployeeById(employeeId);
        EmploymentState state = EmploymentStates.from(current.getEmploymentStatus(), current.getIsActive());
        state.suspend();

        EmployeeRequest request = toRequest(current);
        request.setEmploymentStatus("SUSPENDED");
        request.setIsActive(false);
        EmployeeResponse updated = employeeService.updateEmployee(employeeId, request);
        publish(employeeId, "SUSPEND", "SUSPENDED", reason);
        return updated;
    }

    @Transactional
    public EmployeeResponse dismiss(
            Long employeeId,
            LocalDate dismissalDate,
            String reason
    ) {
        EmployeeResponse current = employeeService.getEmployeeById(employeeId);

        EmploymentState state = EmploymentStates.from(
                current.getEmploymentStatus(),
                current.getIsActive()
        );
        // Повтор после сбоя: уже уволен этой же датой, только завершаем архивирование
        if ("DISMISSED".equals(state.status()) && dismissalDate.equals(current.getDismissalDate())) {
            return employeeService.archiveEmployee(employeeId);
        }
        state.dismiss();

        EmployeeRequest request = toRequest(current);
        request.setEmploymentStatus("DISMISSED");
        request.setIsActive(false);
        request.setDismissalDate(dismissalDate);

        EmployeeResponse updated =
                employeeService.updateEmployee(employeeId, request);

        EmployeeResponse archived =
                employeeService.archiveEmployee(employeeId);

        publish(employeeId, "DISMISS", "DISMISSED", reason);
        return archived;
    }

    private void publish(Long id, String action, String status, String reason) {
        eventPublisher.publishEvent(new PersonnelEvent(id, action, status, reason));
    }

    private EmployeeRequest toRequest(EmployeeResponse source) {
        EmployeeRequest request = new EmployeeRequest();
        request.setLastName(source.getLastName());
        request.setFirstName(source.getFirstName());
        request.setMiddleName(source.getMiddleName());
        request.setBirthDate(source.getBirthDate());
        request.setPhone(source.getPhone());
        request.setEmail(source.getEmail());
        request.setAddress(source.getAddress());
        request.setDepartmentId(source.getDepartmentId());
        request.setPositionId(source.getPositionId());
        request.setEmploymentDate(source.getEmploymentDate());
        request.setDismissalDate(source.getDismissalDate());
        request.setEmploymentStatus(source.getEmploymentStatus());
        request.setWorkSchedule(source.getWorkSchedule());
        request.setIsActive(source.getIsActive());
        return request;
    }


    @Transactional
    public EmployeeResponse increase(
            Long employeeId,
            Long positionId,
            String reason
    ) {
        // Получаем текущие данные сотрудника
        EmployeeResponse current =
                employeeService.getEmployeeById(employeeId);

        // Проверяем, что сотрудник не уволен
        EmploymentState state = EmploymentStates.from(
                current.getEmploymentStatus(),
                current.getIsActive()
        );

        if ("DISMISSED".equalsIgnoreCase(state.status())) {
            throw new IllegalStateException(
                    "Нельзя повысить уволенного сотрудника"
            );
        }

        // Получаем новую должность и подразделение, к которому она относится
        PositionResponse position =
                organizationService.getPosition(positionId);

        Long currentDepartmentId = current.getDepartmentId();
        Long targetDepartmentId = position.departmentId();

        // Получаем текущее подразделение сотрудника
        DepartmentResponse currentDepartment =
                organizationService.getDepartment(currentDepartmentId);

        Long parentDepartmentId =
                currentDepartment.parentDepartmentId();

        // Разрешаем повышение:
        // 1. В пределах текущего подразделения
        // 2. Из дочернего подразделения в родительское
        boolean sameDepartment =
                targetDepartmentId.equals(currentDepartmentId);

        boolean moveToParentDepartment =
                targetDepartmentId.equals(parentDepartmentId);

        if (!sameDepartment && !moveToParentDepartment) {
            throw new IllegalArgumentException(
                    "При повышении можно перейти только на должность "
                            + "в текущем или родительском подразделении"
            );
        }

        // Сохраняем прежние данные сотрудника
        EmployeeRequest request = toRequest(current);

        // Обновляем подразделение и должность
        request.setDepartmentId(targetDepartmentId);
        request.setPositionId(positionId);

        EmployeeResponse updated =
                employeeService.updateEmployee(employeeId, request);

        // Публикуем отдельное событие повышения
        publish(
                employeeId,
                "INCREASE",
                updated.getEmploymentStatus(),
                reason
        );

        return updated;
    }


}
