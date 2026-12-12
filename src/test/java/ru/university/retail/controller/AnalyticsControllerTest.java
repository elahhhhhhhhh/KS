package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.retail.dto.AbcAnalysisDTO;
import ru.university.retail.dto.StockoutForecastDTO;
import ru.university.retail.model.Product;
import ru.university.retail.service.AnalyticsService;

@ExtendWith(MockitoExtension.class)
class AnalyticsControllerTest {

    @Mock
    private AnalyticsService service;

    @InjectMocks
    private AnalyticsController controller;

    @Test
    @DisplayName("topProducts: должен вызывать service.topProducts и возвращать список")
    void topProducts_ShouldReturnList() {
        List<AbcAnalysisDTO> expected = List.of(
                new AbcAnalysisDTO(Product.builder().id(1L).title("Товар").build(), BigDecimal.TEN, null));
        when(service.topProducts("month")).thenReturn(expected);

        List<AbcAnalysisDTO> result = controller.topProducts("month");

        assertEquals(expected, result);
        verify(service).topProducts("month");
    }

    @Test
    @DisplayName("abc: должен вызывать service.abc и возвращать список")
    void abc_ShouldReturnList() {
        List<AbcAnalysisDTO> expected = List.of(
                new AbcAnalysisDTO(Product.builder().id(1L).title("Товар").build(), BigDecimal.TEN, "A"));
        when(service.abc()).thenReturn(expected);

        List<AbcAnalysisDTO> result = controller.abc();

        assertEquals(expected, result);
        verify(service).abc();
    }

    @Test
    @DisplayName("forecast: должен вызывать service.forecastStockout")
    void forecast_ShouldReturnForecast() {
        StockoutForecastDTO expected = new StockoutForecastDTO(1L, "Кофе", 10, 30, 30L, 1.0, 10, null);
        when(service.forecastStockout(1L, 30)).thenReturn(expected);

        StockoutForecastDTO result = controller.forecast(1L, 30);

        assertEquals(expected, result);
        verify(service).forecastStockout(1L, 30);
    }
}
