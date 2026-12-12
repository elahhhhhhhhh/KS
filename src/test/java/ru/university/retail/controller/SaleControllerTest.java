package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import ru.university.retail.dto.SaleRequest;
import ru.university.retail.dto.SaleResponse;
import ru.university.retail.service.SaleService;

@ExtendWith(MockitoExtension.class)
class SaleControllerTest {

    @Mock
    private SaleService service;

    @InjectMocks
    private SaleController controller;

    @Test
    @DisplayName("create: должен вызывать service.create и возвращать SaleResponse")
    void create_ShouldReturnSaleResponse() {
        SaleRequest request = new SaleRequest(1L, 1L, List.of(new SaleRequest.Item(1L, 2)));
        SaleResponse expected = new SaleResponse(1L, "ул. Ленина, 1", "admin", LocalDateTime.now(), 600, List.of());
        when(service.create(request)).thenReturn(expected);

        SaleResponse result = controller.create(request);

        assertEquals(expected, result);
        verify(service).create(request);
    }

    @Test
    @DisplayName("getAll: должен вызывать service.findAll и возвращать страницу продаж")
    void getAll_ShouldReturnPageOfSales() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDate date = LocalDate.now();
        SaleResponse item = new SaleResponse(1L, "ул. Ленина, 1", "admin", LocalDateTime.now(), 600, List.of());
        Page<SaleResponse> expected = new PageImpl<>(List.of(item));
        when(service.findAll(1L, date, date, pageable)).thenReturn(expected);

        Page<SaleResponse> result = controller.getAll(1L, date, date, pageable);

        assertEquals(expected, result);
        verify(service).findAll(1L, date, date, pageable);
    }
}
