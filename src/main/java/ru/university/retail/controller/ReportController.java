package ru.university.retail.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.exception.InvalidFileException;
import ru.university.retail.service.ReportService;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Отчеты")
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    @Operation(summary = "Выгрузка отчета по выручке в Excel (тепловая карта по категориям и дням)")
    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenue(@RequestParam(defaultValue = "xlsx") String format) {
        log.info("GET /api/reports/revenue/export?format={}", format);
        if (!"xlsx".equalsIgnoreCase(format)) {
            throw new InvalidFileException("Поддерживается только формат xlsx");
        }
        byte[] bytes = service.exportRevenueXlsx();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"revenue-report.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }
}
