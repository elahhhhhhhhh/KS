package ru.university.retail.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.dto.SaleResponse;
import ru.university.retail.service.SaleService;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/sales")
@Tag(name = "Продажи")
public class SaleController {
    private final SaleService service;

    @Operation(summary = "Зарегистрировать продажу (списывает остаток со склада, при нехватке товара откат)")
    @PostMapping
    public SaleResponse create(@RequestBody @Valid SaleRequest request) {
        log.info("POST /api/sales: storeId={}, cashierId={}", request.storeId(), request.cashierId());
        return service.create(request);
    }

    @Operation(summary = "История продаж по магазину и периоду, с пагинацией")
    @GetMapping
    public Page<SaleResponse> getAll(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable) {
        log.info("GET /api/sales: storeId={}, from={}, to={}", storeId, from, to);
        return service.findAll(storeId, from, to, pageable);
    }
}
