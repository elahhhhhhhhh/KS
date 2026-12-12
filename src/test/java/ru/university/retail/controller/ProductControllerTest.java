package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import ru.university.retail.dto.CsvImportResult;
import ru.university.retail.dto.ProductFilter;
import ru.university.retail.dto.ProductRequest;
import ru.university.retail.dto.ProductResponse;
import ru.university.retail.report.ProductImportService;
import ru.university.retail.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService service;

    @Mock
    private ProductImportService importService;

    @InjectMocks
    private ProductController controller;

    private ProductResponse sampleResponse;
    private ProductRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = new ProductResponse(
                10L,
                "Ноутбук",
                "Электроника",
                "ООО Поставщик",
                50000,
                12,
                LocalDate.now());

        sampleRequest = new ProductRequest(
                "Ноутбук",
                1L,
                1L,
                50000,
                12);
    }

    @Test
    @DisplayName("getAll: должен вызывать service.findAll и возвращать страницу")
    void getAll_ShouldReturnPageFromService() {
        Pageable pageable = PageRequest.of(0, 10);
        ProductFilter filter = new ProductFilter(1L, 1L, false);
        Page<ProductResponse> expectedPage = new PageImpl<>(List.of(sampleResponse));

        when(service.findAll(filter, pageable)).thenReturn(expectedPage);

        Page<ProductResponse> result = controller.getAll(filter, pageable);

        assertEquals(expectedPage, result);
        verify(service).findAll(filter, pageable);
    }

    @Test
    @DisplayName("get: должен вызывать service.findById и возвращать объект")
    void get_ShouldReturnProductById() {
        when(service.findById(10L)).thenReturn(sampleResponse);

        ProductResponse result = controller.get(10L);

        assertEquals(sampleResponse, result);
        verify(service).findById(10L);
    }

    @Test
    @DisplayName("create: должен вызывать service.create и возвращать созданный объект")
    void create_ShouldReturnCreatedProduct() {
        when(service.create(sampleRequest)).thenReturn(sampleResponse);

        ProductResponse result = controller.create(sampleRequest);

        assertEquals(sampleResponse, result);
        verify(service).create(sampleRequest);
    }

    @Test
    @DisplayName("update: должен вызывать service.update и возвращать обновленный объект")
    void update_ShouldReturnUpdatedProduct() {
        when(service.update(sampleRequest, 10L)).thenReturn(sampleResponse);

        ProductResponse result = controller.update(sampleRequest, 10L);

        assertEquals(sampleResponse, result);
        verify(service).update(sampleRequest, 10L);
    }

    @Test
    @DisplayName("uploadPhoto: должен вызывать service.uploadPhoto и возвращать URL")
    void uploadPhoto_ShouldReturnPhotoUrl() {
        MultipartFile file = new MockMultipartFile("file", "test.png", "image/png", new byte[] { 1, 2, 3 });
        String expectedUrl = "http://cdn.local/test.png";

        when(service.uploadPhoto(10L, file)).thenReturn(expectedUrl);

        String result = controller.uploadPhoto(10L, file);

        assertEquals(expectedUrl, result);
        verify(service).uploadPhoto(10L, file);
    }

    @Test
    @DisplayName("importCsv: должен передавать InputStream в importService и возвращать результат")
    void importCsv_WhenValidFile_ShouldReturnImportResult() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        InputStream inputStream = new ByteArrayInputStream("title,categoryName\nНоутбук,Электроника".getBytes());
        CsvImportResult expectedResult = mock(CsvImportResult.class);

        when(file.getInputStream()).thenReturn(inputStream);
        when(importService.importCsv(inputStream)).thenReturn(expectedResult);

        CsvImportResult result = controller.importCsv(file);

        assertEquals(expectedResult, result);
        verify(importService).importCsv(inputStream);
    }

    @Test
    @DisplayName("importCsv: должен оборачивать IOException в UncheckedIOException")
    void importCsv_WhenIOExceptionOccurs_ShouldThrowUncheckedIOException() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenThrow(new IOException("Ошибка чтения файла"));

        assertThrows(UncheckedIOException.class, () -> controller.importCsv(file));
        verifyNoInteractions(importService);
    }

    @Test
    @DisplayName("delete: должен вызывать service.delete и возвращать 204 No Content")
    void delete_ShouldCallServiceAndReturnNoContent() {
        doNothing().when(service).delete(10L);

        ResponseEntity<Void> response = controller.delete(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(service).delete(10L);
    }
}
