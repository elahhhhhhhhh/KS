package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ru.university.retail.exception.InvalidFileException;
import ru.university.retail.service.ReportService;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService service;

    @InjectMocks
    private ReportController controller;

    @Test
    @DisplayName("exportRevenue: должен возвращать xlsx-файл при format=xlsx")
    void exportRevenue_ShouldReturnXlsxResponse() {
        byte[] expected = new byte[] { 1, 2, 3 };
        when(service.exportRevenueXlsx()).thenReturn(expected);

        ResponseEntity<byte[]> response = controller.exportRevenue("xlsx");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(service).exportRevenueXlsx();
    }

    @Test
    @DisplayName("exportRevenue: должен выбрасывать InvalidFileException при неподдерживаемом формате")
    void exportRevenue_WhenUnsupportedFormat_ShouldThrow() {
        assertThrows(InvalidFileException.class, () -> controller.exportRevenue("pdf"));
    }
}
