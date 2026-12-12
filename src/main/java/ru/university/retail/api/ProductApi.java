package ru.university.retail.api;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.retail.dto.CsvImportResult;
import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;

@RequestMapping("/api/products")
@Tag(name = "Каталог товаров")
public interface ProductApi {
        @Operation(summary = "Каталог с фильтрами по категории, поставщику и остатку (lowStock)")
        @GetMapping()
        public Page<ProductResponse> getAll(
                        @ParameterObject ProductFilter filter,
                        @ParameterObject @PageableDefault(page = 0, size = 10, sort = "id") Pageable pageable);

        @Operation(summary = "Карточка товара")
        @GetMapping("/{id}")
        public ProductResponse get(
                        @PathVariable Long id);

        @Operation(summary = "Добавить товар в каталог")
        @PostMapping
        public ProductResponse create(
                        @RequestBody @Valid ProductRequest entity);

        @Operation(summary = "Изменить товар")
        @PutMapping
        public ProductResponse update(
                        @RequestBody @Valid ProductRequest entity, Long id);

        @Operation(summary = "Загрузить фото товара")
        @PostMapping(value = "/{id}/photo", consumes = "multipart/form-data")
        public String uploadPhoto(@PathVariable Long id, @RequestPart("file") MultipartFile file);

        @Operation(summary = "Импорт товаров из CSV")
        @PostMapping(value = "/import", consumes = "multipart/form-data")
        public CsvImportResult importCsv(@RequestPart("file") MultipartFile file);

        @Operation(summary = "Удалить товар")
        @DeleteMapping
        public ResponseEntity<Void> delete(Long id);
}
