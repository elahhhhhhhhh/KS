package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ru.university.retail.dto.LowStockEvent;
import ru.university.retail.dto.ReportComplitedEvent;

class ReportSseControllerTest {

    @Test
    @DisplayName("subscribe, onReportCompleted и onLowStock: должен создавать SseEmitter и отправлять события")
    void subscribeAndOnReportCompleted_ShouldWorkWithoutErrors() {
        ReportSseController controller = new ReportSseController();

        SseEmitter emitter = controller.subscribe();
        assertNotNull(emitter);

        assertDoesNotThrow(() -> controller.onReportCompleted(new ReportComplitedEvent("sale-1", "COMPLETED")));
        assertDoesNotThrow(() -> controller.onLowStock(new LowStockEvent(1L, "Кофе", 3)));
    }
}
