package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.storage.StorageService;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private ProductService service;

    private Category category;
    private Supplier supplier;
    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Электроника")
                .build();

        supplier = Supplier.builder()
                .id(1L)
                .name("ООО Поставщик")
                .contactInfo("info@supplier.ru")
                .build();

        product = Product.builder()
                .id(10L)
                .title("Ноутбук")
                .category(category)
                .supplier(supplier)
                .price(50000)
                .stockQuantity(12)
                .lastRestockedAt(LocalDate.now())
                .build();

        request = new ProductRequest(
                "Ноутбук",
                category.getId(),
                supplier.getId(),
                50000,
                12);
    }

    @Test
    @DisplayName("findAll: должен возвращать страницу с отфильтрованными товарами")
    void findAll_ShouldReturnPageOfProductResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);
        ProductFilter filter = new ProductFilter(1L, 1L, false);

        when(repository.findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable)))
                .thenReturn(productPage);

        Page<ProductResponse> result = service.findAll(filter, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        ProductResponse response = result.getContent().get(0);
        assertEquals(product.getId(), response.id());
        assertEquals(product.getTitle(), response.title());
        assertEquals(category.getName(), response.categoryName());
        assertEquals(supplier.getName(), response.supplierName());
        assertEquals(product.getPrice(), response.price());
        assertEquals(product.getStockQuantity(), response.stockQuantity());

        verify(repository).findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable));
    }

    @Test
    @DisplayName("findById: должен возвращать DTO товара, если он найден")
    void findById_WhenExists_ShouldReturnProductResponse() {
        when(repository.findById(10L)).thenReturn(Optional.of(product));

        ProductResponse result = service.findById(10L);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Ноутбук", result.title());
        assertEquals("Электроника", result.categoryName());
        verify(repository).findById(10L);
    }

    @Test
    @DisplayName("findById: должен выбрасывать RuntimeException, если товар не найден")
    void findById_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.findById(99L));
        assertEquals("Product not found ", exception.getMessage());
        verify(repository).findById(99L);
    }

    @Test
    @DisplayName("create: должен создавать и сохранять товар при валидных категории и поставщике")
    void create_WhenCategoryAndSupplierExist_ShouldSaveAndReturnResponse() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(repository.save(any(Product.class))).thenReturn(product);

        ProductResponse result = service.create(request);

        assertNotNull(result);
        assertEquals(product.getId(), result.id());
        assertEquals(request.title(), result.title());
        assertEquals(category.getName(), result.categoryName());
        assertEquals(supplier.getName(), result.supplierName());

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(productCaptor.capture());

        Product savedEntity = productCaptor.getValue();
        assertEquals(request.title(), savedEntity.getTitle());
        assertEquals(category, savedEntity.getCategory());
        assertEquals(supplier, savedEntity.getSupplier());
        assertEquals(request.price(), savedEntity.getPrice());
        assertEquals(request.stockQuantity(), savedEntity.getStockQuantity());
    }

    @Test
    @DisplayName("create: должен выбрасывать RuntimeException, если категория не найдена")
    void create_WhenCategoryNotExists_ShouldThrowException() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.create(request));
        assertEquals("Category not found", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update: должен обновлять поля товара, если он найден")
    void update_WhenExists_ShouldUpdateAndReturnResponse() {
        ProductRequest updateRequest = new ProductRequest(
                "Новый Ноутбук",
                category.getId(),
                supplier.getId(),
                65000,
                5);

        when(repository.findById(10L)).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse result = service.update(updateRequest, 10L);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Новый Ноутбук", result.title());
        assertEquals(65000, result.price());
        assertEquals(5, result.stockQuantity());
        verify(repository).save(product);
    }

    @Test
    @DisplayName("update: должен выбрасывать RuntimeException, если товар не найден")
    void update_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(request, 99L));
        assertEquals("Product not found ", exception.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete: должен удалять товар, если он найден")
    void delete_WhenExists_ShouldDeleteProduct() {
        when(repository.findById(10L)).thenReturn(Optional.of(product));

        service.delete(10L);

        verify(repository).delete(product);
    }

    @Test
    @DisplayName("delete: должен выбрасывать RuntimeException, если товар не найден")
    void delete_WhenNotExists_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.delete(99L));
        assertEquals("Product not found ", exception.getMessage());
        verify(repository, never()).delete(any(Product.class));
    }

    @Test
    @DisplayName("uploadPhoto: должен сохранять файл в StorageService и обновлять photoUrl")
    void uploadPhoto_WhenExists_ShouldStorePhotoAndUpdateUrl() {
        MultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "image-bytes".getBytes());
        String expectedUrl = "https://example.com";

        when(repository.findById(10L)).thenReturn(Optional.of(product));
        when(storageService.store("product-photos", file)).thenReturn(expectedUrl);

        String actualUrl = service.uploadPhoto(10L, file);

        assertEquals(expectedUrl, actualUrl);
        assertEquals(expectedUrl, product.getPhotoUrl());
        verify(storageService).store("product-photos", file);
    }

    @Test
    @DisplayName("uploadPhoto: должен выбрасывать RuntimeException, если товар не найдено")
    void uploadPhoto_WhenNotExists_ShouldThrowException() {
        MultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", "image-bytes".getBytes());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.uploadPhoto(99L, file));
        assertEquals("Product not found ", exception.getMessage());
        verify(storageService, never()).store(any(), any());
    }
}
