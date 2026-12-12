package ru.university.retail.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.storage.StorageService;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", authorities = {
        "PRODUCT:READ",
        "PRODUCT:WRITE",
        "PRODUCT:DELETE"
})
class ProductFullIntegrationTest {

    private static final String BASE_URL = "/api/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private StorageService storageService;

    private Category savedCategory;
    private Supplier savedSupplier;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        supplierRepository.deleteAll();

        if (cacheManager.getCache("products") != null) {
            Objects.requireNonNull(cacheManager.getCache("products")).clear();
        }

        Category category = new Category();
        category.setName("Электроника");
        savedCategory = categoryRepository.save(category);

        Supplier supplier = new Supplier();
        supplier.setName("ООО Поставщик");
        supplier.setContactInfo("info@supplier.ru");
        savedSupplier = supplierRepository.save(supplier);
    }

    private RequestPostProcessor adminUser() {
        return user("admin").authorities(
                new SimpleGrantedAuthority("PRODUCT:READ"),
                new SimpleGrantedAuthority("PRODUCT:WRITE"),
                new SimpleGrantedAuthority("PRODUCT:DELETE"));
    }

    @Test
    @DisplayName("Полный цикл: создание -> поиск по спецификации -> обновление -> фото -> удаление")
    void fullCrudAndSpecificationFlow() throws Exception {
        // 1. Создание товара
        ProductRequest createRequest = new ProductRequest(
                "Монитор LG",
                savedCategory.getId(),
                savedSupplier.getId(),
                25000,
                3);

        String responseJson = mockMvc.perform(post(BASE_URL)
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Монитор LG"))
                .andExpect(jsonPath("$.categoryName").value("Электроника"))
                .andExpect(jsonPath("$.supplierName").value("ООО Поставщик"))
                .andReturn().getResponse().getContentAsString();

        ProductResponse created = objectMapper.readValue(responseJson, ProductResponse.class);
        assertThat(productRepository.findById(created.id())).isPresent();

        // 2. Поиск через ProductSpecifications (category, supplier, lowStock=true, т.к. stockQuantity = 3 <= 5)
        mockMvc.perform(get(BASE_URL)
                .with(adminUser())
                .param("category", savedCategory.getId().toString())
                .param("supplier", savedSupplier.getId().toString())
                .param("lowStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Монитор LG"));

        // 3. Обновление товара (id как query-параметр согласно ProductApi)
        ProductRequest updateRequest = new ProductRequest(
                "Монитор LG UltraWide",
                savedCategory.getId(),
                savedSupplier.getId(),
                30000,
                8);

        mockMvc.perform(put(BASE_URL)
                .with(adminUser())
                .param("id", created.id().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Монитор LG UltraWide"))
                .andExpect(jsonPath("$.price").value(30000));

        // 4. Загрузка фото
        MockMultipartFile photo = new MockMultipartFile(
                "file", "monitor.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes());
        when(storageService.store(eq("product-photos"), any())).thenReturn("https://s3/monitor.png");

        mockMvc.perform(multipart(BASE_URL + "/{id}/photo", created.id())
                .file(photo)
                .with(adminUser()))
                .andExpect(status().isOk())
                .andExpect(content().string("https://s3/monitor.png"));

        Product inDb = productRepository.findById(created.id()).orElseThrow();
        assertThat(inDb.getPhotoUrl()).isEqualTo("https://s3/monitor.png");

        // 5. Удаление товара (id как query-параметр согласно ProductApi)
        mockMvc.perform(delete(BASE_URL)
                .with(adminUser())
                .param("id", created.id().toString()))
                .andExpect(status().isNoContent());

        assertThat(productRepository.findById(created.id())).isEmpty();
    }

    @Test
    @DisplayName("Кэширование: findById должен кэшироваться и сбрасываться при создании")
    void caching_ShouldCacheAndEvictOnCreate() throws Exception {
        Product saved = productRepository.save(Product.builder()
                .title("Клавиатура")
                .category(savedCategory)
                .supplier(savedSupplier)
                .price(3500)
                .stockQuantity(10)
                .build());

        mockMvc.perform(get(BASE_URL + "/{id}", saved.getId()).with(adminUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Клавиатура"));

        assertThat(cacheManager.getCache("products")).isNotNull();
        assertThat(cacheManager.getCache("products").get(saved.getId())).isNotNull();

        ProductRequest secondRequest = new ProductRequest(
                "Мышь",
                savedCategory.getId(),
                savedSupplier.getId(),
                1500,
                20);

        mockMvc.perform(post(BASE_URL)
                .with(adminUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isOk());

        assertThat(cacheManager.getCache("products").get(saved.getId())).isNull();
    }
}
