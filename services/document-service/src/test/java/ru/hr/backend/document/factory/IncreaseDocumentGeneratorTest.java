package ru.hr.backend.document.factory;

import org.junit.jupiter.api.Test;
import ru.hr.backend.document.dto.IncreaseDocumentRequest;
import ru.hr.backend.document.model.DocumentType;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class IncreaseDocumentGeneratorTest {
    private final IncreaseDocumentGenerator generator = new IncreaseDocumentGenerator();

    @Test void getType_ReturnsIncreaseOrder() {
        assertEquals(DocumentType.INCREASE_ORDER, generator.getType());
    }

    @Test void createContent_IncludesEmployeePositionsDateAndReason() {
        var request = new IncreaseDocumentRequest(7L, 15L, "Иван Иванов", "Специалист",
                "Руководитель", LocalDate.of(2026, 2, 1), "Повышение квалификации");

        String content = generator.createContent(request);

        assertAll(
                () -> assertTrue(content.contains("Иван Иванов")),
                () -> assertTrue(content.contains("Специалист")),
                () -> assertTrue(content.contains("Руководитель")),
                () -> assertTrue(content.contains("01.02.2026")),
                () -> assertTrue(content.contains("Повышение квалификации")),
                () -> assertTrue(content.contains("15"))
        );
    }
}
