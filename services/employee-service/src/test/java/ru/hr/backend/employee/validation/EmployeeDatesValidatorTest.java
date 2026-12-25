package ru.hr.backend.employee.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import jakarta.validation.ConstraintValidatorContext;
import ru.hr.backend.employee.dto.EmployeeRequest;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Тестирование проверки дат сотрудника")
class EmployeeDatesValidatorTest {
    private final EmployeeDatesValidator validator = new EmployeeDatesValidator();
    private ConstraintValidatorContext context() {
        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        ConstraintValidatorContext.ConstraintViolationBuilder builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        when(builder.addConstraintViolation()).thenReturn(context);
        return context;
    }
    @Test void isValid_NullRequest_ReturnsTrue() { assertTrue(validator.isValid(null, null)); }
    @Test void isValid_BirthBeforeEmployment_ReturnsTrue() {
        EmployeeRequest r = new EmployeeRequest(); r.setBirthDate(LocalDate.of(1990,1,1)); r.setEmploymentDate(LocalDate.of(2020,1,1));
        assertTrue(validator.isValid(r, null));
    }
    @Test void isValid_BirthAfterEmployment_ReturnsFalse() {
        EmployeeRequest r = new EmployeeRequest(); r.setBirthDate(LocalDate.of(2022,1,1)); r.setEmploymentDate(LocalDate.of(2020,1,1));
        assertFalse(validator.isValid(r, context()));
    }
    @Test void isValid_DismissalWithoutEmployment_ReturnsFalse() {
        EmployeeRequest r = new EmployeeRequest(); r.setDismissalDate(LocalDate.of(2022,1,1));
        assertFalse(validator.isValid(r, context()));
    }
    @Test void isValid_DismissalBeforeEmployment_ReturnsFalse() {
        EmployeeRequest r = new EmployeeRequest(); r.setEmploymentDate(LocalDate.of(2022,1,1)); r.setDismissalDate(LocalDate.of(2021,1,1));
        assertFalse(validator.isValid(r, context()));
    }
}
