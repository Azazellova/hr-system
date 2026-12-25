package ru.hr.backend.hr.controller;

import org.junit.jupiter.api.Test;
import ru.hr.backend.hr.dto.HiringRequestCreate;
import ru.hr.backend.hr.entity.HrRequest;
import ru.hr.backend.hr.service.HrRequestService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicHiringControllerTest {
    private final HrRequestService service = mock(HrRequestService.class);
    private final PublicHiringController controller = new PublicHiringController(service);

    @Test
    void createHiring_delegatesToHiringWorkflow() {
        HiringRequestCreate input = new HiringRequestCreate();
        HrRequest created = new HrRequest();
        when(service.createHiring(input)).thenReturn(created);

        assertSame(created, controller.createHiring(input));
        verify(service).createHiring(input);
    }
}
