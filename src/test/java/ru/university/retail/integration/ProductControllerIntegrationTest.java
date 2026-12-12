package ru.university.retail.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.university.retail.controller.ProductController;
import ru.university.retail.dto.CsvImportResult;
import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.jwt.JwtAuthFilter;
import ru.university.retail.report.ProductImportService;
import ru.university.retail.service.ProductService;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = ProductController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
@WithMockUser(username = "admin", authorities = { "product:read", "product:write", "product:delete" })
class ProductControllerIntegrationTest {

    private static final String BASE_URL = "/api/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService service;

    @MockitoBean
    private ProductImportService importService;

    @MockitoBean
    private CacheManager cacheManager;

    @Test
    @DisplayName("POST /api/products: должен вернуть 200 OK при валидном запросе")
    void create_WhenValidRequest_ShouldReturn200() throws Exception {
        ProductRequest request = new ProductRequest(
                "Сковорода",
                1L,
                1L,
                2500,
                15);
        ProductResponse response = new ProductResponse(
                10L,
                "Сковорода",
                "Посуда",
                "ООО Поставщик",
                2500,
                15,
                LocalDate.now());

        when(service.create(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.title").value("Сковорода"))
                .andExpect(jsonPath("$.price").value(2500))
                .andExpect(jsonPath("$.stockQuantity").value(15));
    }

    @Test
    @DisplayName("POST /api/products: должен вернуть 400 Bad Request при невалидных полях")
    void create_WhenInvalidRequest_ShouldReturn400() throws Exception {
        ProductRequest invalidRequest = new ProductRequest(
                "   ",
                null,
                null,
                0,
                -1);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("GET /api/products: должен корректно парсить параметры фильтрации и пагинации")
    void getAll_ShouldPassFiltersToService() throws Exception {
        ProductResponse item = new ProductResponse(
                1L, "Чайник", "Техника", "ООО Техника", 4200, 7, LocalDate.now());
        when(service.findAll(any(ProductFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get(BASE_URL)
                .param("category", "2")
                .param("supplier", "1")
                .param("lowStock", "false")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Чайник"));
    }

    @Test
    @DisplayName("GET /api/products/{id}: должен возвращать карточку товара")
    void get_ShouldReturnProduct() throws Exception {
        ProductResponse item = new ProductResponse(
                1L, "Чайник", "Техника", "ООО Техника", 4200, 7, LocalDate.now());
        when(service.findById(1L)).thenReturn(item);

        mockMvc.perform(get(BASE_URL + "/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Чайник"));
    }

    @Test
    @DisplayName("PUT /api/products: должен обновлять товар (id передается как query-параметр)")
    void update_ShouldReturnUpdatedProduct() throws Exception {
        ProductRequest request = new ProductRequest(
                "Чайник Pro",
                1L,
                1L,
                5000,
                10);
        ProductResponse response = new ProductResponse(
                10L,
                "Чайник Pro",
                "Техника",
                "ООО Техника",
                5000,
                10,
                LocalDate.now());

        when(service.update(any(ProductRequest.class), eq(10L))).thenReturn(response);

        mockMvc.perform(put(BASE_URL)
                .param("id", "10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.title").value("Чайник Pro"));
    }

    @Test
    @DisplayName("POST /api/products/{id}/photo: должен принимать MultipartFile")
    void uploadPhoto_ShouldReturnUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "product.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake-image-content".getBytes());

        when(service.uploadPhoto(eq(10L), any())).thenReturn("https://cdn.site");

        mockMvc.perform(multipart(BASE_URL + "/{id}/photo", 10L)
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("https://cdn.site"));
    }

    @Test
    @DisplayName("POST /api/products/import: должен принимать CSV файл и возвращать CsvImportResult")
    void importCsv_ShouldReturnImportResult() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                "title,categoryName,supplierName,price,stockQuantity\nЧайник,Техника,ООО Техника,4200,7".getBytes());
        CsvImportResult importResult = mock(CsvImportResult.class);
        when(importService.importCsv(any(InputStream.class))).thenReturn(importResult);

        mockMvc.perform(multipart(BASE_URL + "/import")
                .file(file))
                .andExpect(status().isOk());

        verify(importService).importCsv(any(InputStream.class));
    }

    @Test
    @DisplayName("DELETE /api/products: должен вернуть 204 No Content (id передается как query-параметр)")
    void delete_ShouldReturn204() throws Exception {
        doNothing().when(service).delete(10L);

        mockMvc.perform(delete(BASE_URL)
                .param("id", "10"))
                .andExpect(status().isNoContent());
    }
}
