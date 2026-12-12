package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IdGeneratorServiceTest {

    @Test
    @DisplayName("next: должен последовательно инкрементировать ID")
    void next_ShouldIncrementSequentially() {
        IdGeneratorService service = new IdGeneratorService();

        assertEquals(1L, service.next());
        assertEquals(2L, service.next());
        assertEquals(3L, service.next());
    }
}
