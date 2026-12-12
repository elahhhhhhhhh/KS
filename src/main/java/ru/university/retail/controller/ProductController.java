package ru.university.retail.controller;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.api.ProductApi;
import ru.university.retail.dto.CsvImportResult;
import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.report.ProductImportService;
import ru.university.retail.service.ProductService;

@Slf4j
@RequiredArgsConstructor
@RestController
public class ProductController implements ProductApi {
    private final ProductService service;
    private final ProductImportService importService;

    public Page<ProductResponse> getAll(ProductFilter filter, Pageable pageable) {
        log.info("GET /api/products");
        return service.findAll(filter, pageable);
    }

    public ProductResponse get(Long id) {
        log.info("GET /api/products/{}", id);
        return service.findById(id);
    }

    public ProductResponse create(ProductRequest request) {
        log.info("POST /api/products: {}", request.title());
        return service.create(request);
    }

    public ProductResponse update(ProductRequest request, Long id) {
        log.info("PUT /api/products?id={}", id);
        return service.update(request, id);
    }

    public String uploadPhoto(Long id, MultipartFile file) {
        log.info("POST /api/products/{}/photo, filename={}", id, file.getOriginalFilename());
        return service.uploadPhoto(id, file);
    }

    public CsvImportResult importCsv(MultipartFile file) {
        log.info("POST /api/products/import, filename={}", file.getOriginalFilename());
        try {
            return importService.importCsv(file.getInputStream());
        } catch (IOException e) {
            log.error("Ошибка чтения CSV файла: {}", e.getMessage());
            throw new UncheckedIOException(e);
        }
    }

    public ResponseEntity<Void> delete(Long id) {
        log.info("DELETE /api/products?id={}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
