package ru.hr.backend.hr.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.hr.backend.hr.dto.HiringRequestCreate;
import ru.hr.backend.hr.entity.HrRequest;
import ru.hr.backend.hr.service.HrRequestService;

/** Public endpoint used by candidates who do not have an account yet. */
@RestController
@RequestMapping("/public/hr/requests")
public class PublicHiringController {
    private final HrRequestService service;

    public PublicHiringController(HrRequestService service) {
        this.service = service;
    }

    @PostMapping("/hiring")
    @ResponseStatus(HttpStatus.CREATED)
    public HrRequest createHiring(@Valid @RequestBody HiringRequestCreate request) {
        return service.createHiring(request);
    }
}
