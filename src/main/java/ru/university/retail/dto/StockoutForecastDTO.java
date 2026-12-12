package ru.university.retail.dto;

import java.time.LocalDate;

public record StockoutForecastDTO(
        Long productId,
        String productTitle,
        int currentStock,
        int daysAnalyzed,
        long totalSoldInPeriod,
        double avgDailySales,
        Integer estimatedDaysLeft,
        LocalDate estimatedStockoutDate
) {
}
