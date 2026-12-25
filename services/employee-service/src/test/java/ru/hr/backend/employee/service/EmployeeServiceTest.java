package ru.hr.backend.employee.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.employee.dto.EmployeeRequest;
import ru.hr.backend.employee.entity.Employee;
import ru.hr.backend.employee.repository.EmployeeRepository;
import ru.hr.backend.common.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование EmployeeService")
class EmployeeServiceTest {
    @Mock EmployeeRepository repository;
    @InjectMocks EmployeeService service;
    private Employee employee;
    @BeforeEach void setUp() {
        employee = new Employee(); employee.setEmployeeId(7L); employee.setLastName("Иванов");
        employee.setFirstName("Иван"); employee.setIsActive(true); employee.setDepartmentId(3L);
    }
    @Test void getAllEmployees_ExistingRecords_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(employee));
        assertEquals(1, service.getAllEmployees().size());
    }
    @Test void getEmployeeById_ExistingId_ReturnsEmployee() {
        when(repository.findById(7L)).thenReturn(Optional.of(employee));
        assertEquals("Иванов", service.getEmployeeById(7L).getLastName());
    }
    @Test void getEmployeeById_MissingId_ThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getEmployeeById(99L));
    }
    @Test void createEmployee_ValidRequest_NormalizesAndSaves() {
        EmployeeRequest request = request(); request.setLastName("  Иванов   "); request.setEmail(" TEST@MAIL.RU ");
        when(repository.save(any(Employee.class))).thenAnswer(inv -> { Employee e=inv.getArgument(0); e.setEmployeeId(8L); return e; });
        var response = service.createEmployee(request);
        assertEquals("Иванов", response.getLastName()); assertEquals("test@mail.ru", response.getEmail());
        assertEquals(true, response.getIsActive());
    }
    @Test void updateEmployee_MissingId_ThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.updateEmployee(99L, request()));
    }
    @Test void deleteEmployee_ExistingId_DeletesEntity() {
        when(repository.findById(7L)).thenReturn(Optional.of(employee));
        service.deleteEmployee(7L);
        verify(repository).delete(employee);
        assertEquals(7L, employee.getEmployeeId());
    }
    @Test void searchByLastName_BlankQuery_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> service.searchByLastName("  "));
    }
    @Test void searchByLastName_ValidQuery_ReturnsMatches() {
        when(repository.findByLastNameContainingIgnoreCase("иван")).thenReturn(List.of(employee));
        assertEquals(1, service.searchByLastName(" иван ").size());
    }
    @Test void getByDepartment_ExistingDepartment_ReturnsEmployees() {
        when(repository.findByDepartmentId(3L)).thenReturn(List.of(employee));
        assertEquals(1, service.getByDepartment(3L).size());
    }
    @Test void changeStatus_ExistingEmployee_UpdatesStatus() {
        when(repository.findById(7L)).thenReturn(Optional.of(employee));
        when(repository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));
        assertFalse(service.changeStatus(7L, false).getIsActive());
    }
    private EmployeeRequest request() {
        EmployeeRequest r = new EmployeeRequest(); r.setLastName("Иванов"); r.setFirstName("Иван"); return r;
    }
}
