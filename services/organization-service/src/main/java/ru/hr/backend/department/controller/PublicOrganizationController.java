package ru.hr.backend.department.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.hr.backend.department.dto.DepartmentResponse;
import ru.hr.backend.department.dto.PositionResponse;
import ru.hr.backend.department.service.OrganizationService;

import java.util.List;

/** Read-only organization data required by the public vacancy application form. */
@RestController
@RequestMapping("/public")
public class PublicOrganizationController {
    private final OrganizationService service;

    public PublicOrganizationController(OrganizationService service) {
        this.service = service;
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> getDepartments() {
        return service.getDepartments();
    }

    @GetMapping("/positions")
    public List<PositionResponse> getPositions(
            @RequestParam(required = false) Long departmentId
    ) {
        return service.getPositions(departmentId);
    }
}
