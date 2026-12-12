package ru.university.retail.service;

import java.time.LocalDate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.repository.spec.ProductSpecifications;
import ru.university.retail.storage.StorageService;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StorageService storageService;

    @Cacheable("products")
    public Page<ProductResponse> findAll(ProductFilter filter, Pageable pageable) {
        log.info("Поиск товаров с фильтром: {}, страница: {}", filter, pageable);
        return repository.findAll(ProductSpecifications.withFilter(
                filter.category(), filter.supplier(), filter.lowStock()), pageable)
                .map(this::toResponse);
    }

    @Cacheable("products")
    public ProductResponse findById(Long id) {
        log.info("Получение товара по id: {}", id);
        return toResponse(repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found ")));
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse create(ProductRequest request) {
        log.info("Создание товара: {}", request.title());

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Product product = Product.builder()
                .title(request.title())
                .category(category)
                .supplier(supplier)
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .lastRestockedAt(LocalDate.now())
                .build();

        return toResponse(repository.save(product));

    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(),
                product.getTitle(),
                product.getCategory().getName(),
                product.getSupplier().getName(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getLastRestockedAt());
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse update(ProductRequest request, Long id) {
        log.info("Обновление товара id={}: {}", id, request.title());
        Product product = repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found "));
        product.setTitle(request.title());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return toResponse(repository.save(product));

    }
    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id){
        log.info("Удаление товара id={}", id);
        Product product = repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found "));
        repository.delete(product);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public String uploadPhoto(Long id, MultipartFile file) {
        log.info("Загрузка фото для товара id={}", id);
        Product product = repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found "));
        String url = storageService.store("product-photos", file);
        product.setPhotoUrl(url);
        log.info("Фото для товара id={} сохранено по пути {}", id, url);
        return url;
    }
}
