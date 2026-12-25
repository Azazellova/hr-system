package ru.hr.backend.accounting;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.hr.backend.accounting.model.Worktime;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестирование PayrollService")
class PayrollServiceTest {
    @Mock AccountingAdapter accounting;
    @InjectMocks PayrollService service;
    private Worktime worktime(double planned, double worked, Double overtime) {
        Worktime w = new Worktime(); w.setPlannedHours(planned); w.setWorkedHours(worked); w.setOvertimeHours(overtime); return w;
    }
    @Test void calculate_RegularAndOvertime_ReturnsCalculatedSalary() {
        when(accounting.getMonthlySalary(3L)).thenReturn(new BigDecimal("60000"));
        // 60000 / 160 = 375; (150 + 2*10) * 375 = 63750
        assertEquals(new BigDecimal("63750.00"), service.calculate(3L, worktime(160,150,10.0)));
    }
    @Test void calculate_NullOvertime_TreatsAsZero() {
        when(accounting.getMonthlySalary(3L)).thenReturn(new BigDecimal("60000"));
        assertEquals(new BigDecimal("37500.00"), service.calculate(3L, worktime(160,100,null)));
    }
    @Test void calculate_NullWorktime_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(3L, null));
    }
    @Test void calculate_ZeroPlannedHours_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(3L, worktime(0,100,0.0)));
    }
    @Test void calculate_NegativeWorkedHours_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(3L, worktime(160,-1,0.0)));
    }
    @Test void calculate_NegativeOvertime_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(3L, worktime(160,100,-2.0)));
    }
}
