package ru.university.retail.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.AbcAnalysisDTO;
import ru.university.retail.dto.StockoutForecastDTO;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Product;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleItemRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final SaleItemRepository saleItemRepository;
    private final ProductRepository productRepository;

    @Cacheable("analytics")
    public List<AbcAnalysisDTO> topProducts(String period) {
        log.info("Расчет топ-10 товаров за период: {}", period);
        LocalDateTime from = switch (period) {
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            case "year" -> LocalDateTime.now().minusYears(1);
            default -> throw new RuntimeException("Unknown period: " + period);
        };
        return saleItemRepository.revenueByProduct(from).stream()
                .limit(10)
                .map(row -> new AbcAnalysisDTO((Product) row[0], toBigDecimal(row[1]), null))
                .toList();
    }

    @Cacheable("analytics")
    public List<AbcAnalysisDTO> abc() {
        log.info("Выполнение ABC-анализа товаров");
        List<Object[]> rows = saleItemRepository.revenueByProduct(LocalDateTime.of(1970, 1, 1, 0, 0));
        BigDecimal all = rows.stream().map(r -> toBigDecimal(r[1])).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<AbcAnalysisDTO> result = new ArrayList<>();
        BigDecimal cumulative = BigDecimal.ZERO;
        for (Object[] row : rows) {
            BigDecimal revenue = toBigDecimal(row[1]);
            // доля выручки товаров выше по списку: до 80% - A, до 95% - B, остальное - C
            double share = all.doubleValue() == 0 ? 0 : cumulative.doubleValue() / all.doubleValue();
            String abcClass = share < 0.8 ? "A" : share < 0.95 ? "B" : "C";
            cumulative = cumulative.add(revenue);
            result.add(new AbcAnalysisDTO((Product) row[0], revenue, abcClass));
        }
        return result;
    }

    public StockoutForecastDTO forecastStockout(Long productId, int days) {
        log.info("Прогноз исчерпания остатка товара id={} за {} дней", productId, days);
        int safeDays = Math.max(1, days);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        long totalSold = saleItemRepository.sumQuantityByProductSince(
                productId, LocalDateTime.now().minusDays(safeDays));
        double avgDaily = totalSold / (double) safeDays;

        Integer daysLeft = avgDaily > 0 ? (int) Math.floor(product.getStockQuantity() / avgDaily) : null;
        LocalDate stockoutDate = daysLeft != null ? LocalDate.now().plusDays(daysLeft) : null;

        return new StockoutForecastDTO(
                product.getId(),
                product.getTitle(),
                product.getStockQuantity(),
                safeDays,
                totalSold,
                Math.round(avgDaily * 100.0) / 100.0,
                daysLeft,
                stockoutDate);
    }

    private BigDecimal toBigDecimal(Object value) {
        return BigDecimal.valueOf(((Number) value).longValue());
    }
}
