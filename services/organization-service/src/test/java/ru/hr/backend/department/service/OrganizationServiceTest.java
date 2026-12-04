package ru.hr.backend.department.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.department.dto.DepartmentRequest;
import ru.hr.backend.department.dto.PositionRequest;
import ru.hr.backend.department.entity.Department;
import ru.hr.backend.department.entity.Position;
import ru.hr.backend.department.repository.DepartmentRepository;
import ru.hr.backend.department.repository.PositionRepository;
import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование OrganizationService")
class OrganizationServiceTest {
    @Mock DepartmentRepository departments;
    @Mock PositionRepository positions;
    @InjectMocks OrganizationService service;
    private Department department;
    @BeforeEach void setUp() { department = new Department("Разработка"); department.setId(1L); }
    @Test void createDepartment_NewName_SavesDepartment() {
        when(departments.existsByNameIgnoreCase("Разработка")).thenReturn(false);
        when(departments.save(any(Department.class))).thenAnswer(i -> { Department d=i.getArgument(0); d.setId(1L); return d; });
        assertEquals("Разработка", service.createDepartment(new DepartmentRequest(" Разработка ")).name());
    }
    @Test void createDepartment_DuplicateName_ThrowsException() {
        when(departments.existsByNameIgnoreCase("Разработка")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createDepartment(new DepartmentRequest("Разработка")));
    }
    @Test void getDepartment_ExistingId_ReturnsDepartment() {
        when(departments.findById(1L)).thenReturn(Optional.of(department));
        assertEquals("Разработка", service.getDepartment(1L).name());
    }
    @Test void deleteDepartment_ContainsPosition_ThrowsException() {
        when(departments.findById(1L)).thenReturn(Optional.of(department)); when(positions.existsByDepartmentId(1L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.deleteDepartment(1L));
    }
    @Test void deleteDepartment_EmptyDepartment_DeletesDepartment() {
        when(departments.findById(1L)).thenReturn(Optional.of(department));
        when(positions.existsByDepartmentId(1L)).thenReturn(false); when(departments.existsByParentDepartment_Id(1L)).thenReturn(false);
        service.deleteDepartment(1L); verify(departments).delete(department); assertEquals(1L, department.getId());
    }
    @Test void createPosition_ExistingDepartment_SavesPosition() {
        when(departments.findById(1L)).thenReturn(Optional.of(department));
        when(positions.existsByNameIgnoreCaseAndDepartmentId("Разработчик", 1L)).thenReturn(false);
        when(positions.save(any(Position.class))).thenAnswer(i -> { Position p=i.getArgument(0); p.setId(4L); return p; });
        assertEquals("Разработчик", service.createPosition(new PositionRequest("Разработчик", 1L)).name());
    }
    @Test void createPosition_DuplicateInDepartment_ThrowsException() {
        when(departments.findById(1L)).thenReturn(Optional.of(department));
        when(positions.existsByNameIgnoreCaseAndDepartmentId("Разработчик", 1L)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createPosition(new PositionRequest("Разработчик", 1L)));
    }
    @Test void getManagedDepartmentIds_InvalidManager_ReturnsEmptyList() {
        assertTrue(service.getManagedDepartmentIds(0L).isEmpty());
    }
}
