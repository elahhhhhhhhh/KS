package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.retail.dto.AbcAnalysisDTO;
import ru.university.retail.dto.StockoutForecastDTO;
import ru.university.retail.model.Product;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleItemRepository;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private SaleItemRepository saleItemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private AnalyticsService service;

    @Test
    @DisplayName("topProducts: должен возвращать топ товаров за период")
    void topProducts_WhenValidPeriod_ShouldReturnList() {
        Product p = Product.builder().id(1L).title("Товар 1").build();
        when(saleItemRepository.revenueByProduct(any(LocalDateTime.class)))
                .thenReturn(List.<Object[]>of(new Object[] { p, 10000L }));

        List<AbcAnalysisDTO> result = service.topProducts("month");

        assertEquals(1, result.size());
        assertEquals(p, result.get(0).product());
        assertEquals(BigDecimal.valueOf(10000L), result.get(0).totalRevenue());
        verify(saleItemRepository).revenueByProduct(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("topProducts: должен выбрасывать RuntimeException при неизвестном периоде")
    void topProducts_WhenUnknownPeriod_ShouldThrowException() {
        assertThrows(RuntimeException.class, () -> service.topProducts("day"));
    }

    @Test
    @DisplayName("abc: должен распределять товары по классам A, B, C")
    void abc_ShouldAssignAbcClasses() {
        Product p1 = Product.builder().id(1L).title("A-товар").build();
        Product p2 = Product.builder().id(2L).title("B-товар").build();
        Product p3 = Product.builder().id(3L).title("C-товар").build();

        when(saleItemRepository.revenueByProduct(any(LocalDateTime.class)))
                .thenReturn(List.of(
                        new Object[] { p1, 850L },
                        new Object[] { p2, 110L },
                        new Object[] { p3, 40L }));

        List<AbcAnalysisDTO> result = service.abc();

        assertEquals(3, result.size());
        assertEquals("A", result.get(0).abcClass());
        assertEquals("B", result.get(1).abcClass());
        assertEquals("C", result.get(2).abcClass());
    }

    @Test
    @DisplayName("forecastStockout: должен рассчитывать оставшиеся дни и дату исчерпания")
    void forecastStockout_ShouldCalculateDaysLeft() {
        Product p = Product.builder().id(1L).title("Кофе").stockQuantity(20).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(saleItemRepository.sumQuantityByProductSince(org.mockito.ArgumentMatchers.eq(1L), any(LocalDateTime.class)))
                .thenReturn(60L);

        StockoutForecastDTO forecast = service.forecastStockout(1L, 30);

        assertEquals(2.0, forecast.avgDailySales());
        assertEquals(10, forecast.estimatedDaysLeft());
        assertEquals(LocalDate.now().plusDays(10), forecast.estimatedStockoutDate());
    }
}
