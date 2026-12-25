package ru.hr.backend.department.controller;

import org.junit.jupiter.api.Test;
import ru.hr.backend.department.dto.DepartmentResponse;
import ru.hr.backend.department.dto.PositionResponse;
import ru.hr.backend.department.service.OrganizationService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicOrganizationControllerTest {
    private final OrganizationService service = mock(OrganizationService.class);
    private final PublicOrganizationController controller = new PublicOrganizationController(service);

    @Test
    void getDepartments_returnsDepartmentList() {
        List<DepartmentResponse> expected = List.of(new DepartmentResponse(1L, "Разработка", null));
        when(service.getDepartments()).thenReturn(expected);

        assertEquals(expected, controller.getDepartments());
        verify(service).getDepartments();
    }

    @Test
    void getPositions_passesDepartmentFilter() {
        List<PositionResponse> expected = List.of(new PositionResponse(2L, "Разработчик", 1L));
        when(service.getPositions(1L)).thenReturn(expected);

        assertEquals(expected, controller.getPositions(1L));
        verify(service).getPositions(1L);
    }

    @Test
    void getPositions_withoutFilter_requestsAllPositions() {
        when(service.getPositions(null)).thenReturn(List.of());

        assertEquals(List.of(), controller.getPositions(null));
        verify(service).getPositions(null);
    }
}
