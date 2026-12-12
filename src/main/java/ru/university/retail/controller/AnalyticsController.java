package ru.university.retail.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.AbcAnalysisDTO;
import ru.university.retail.dto.StockoutForecastDTO;
import ru.university.retail.service.AnalyticsService;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Аналитика")
public class AnalyticsController {
    private final AnalyticsService service;

    @Operation(summary = "Топ-10 товаров по выручке за неделю, месяц или год")
    @GetMapping("/top-products")
    public List<AbcAnalysisDTO> topProducts(@RequestParam(defaultValue = "month") String period) {
        log.info("GET /api/analytics/top-products?period={}", period);
        return service.topProducts(period);
    }

    @Operation(summary = "ABC-анализ товаров по выручке")
    @GetMapping("/abc")
    public List<AbcAnalysisDTO> abc() {
        log.info("GET /api/analytics/abc");
        return service.abc();
    }

    @Operation(summary = "Прогноз даты исчерпания остатка товара на складе")
    @GetMapping("/forecast")
    public StockoutForecastDTO forecast(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "30") int days) {
        log.info("GET /api/analytics/forecast?productId={}&days={}", productId, days);
        return service.forecastStockout(productId, days);
    }
}
