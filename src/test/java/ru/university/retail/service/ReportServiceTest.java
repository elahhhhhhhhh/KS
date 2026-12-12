package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Sale;
import ru.university.retail.model.SaleItem;
import ru.university.retail.repository.SaleItemRepository;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private SaleItemRepository saleItemRepository;

    @InjectMocks
    private ReportService service;

    @Test
    @DisplayName("exportRevenueXlsx: должен формировать непустой Excel-файл")
    void exportRevenueXlsx_ShouldReturnValidXlsxBytes() {
        Category cat = Category.builder().id(1L).name("Посуда").build();
        Product prod = Product.builder().id(1L).title("Сковорода").category(cat).build();
        Sale sale = Sale.builder().id(1L).soldAt(LocalDateTime.now()).build();
        SaleItem item = SaleItem.builder().id(1L).product(prod).sale(sale).quantity(2).priceAtSaleTime(1500).build();

        when(saleItemRepository.findAll()).thenReturn(List.of(item));

        byte[] bytes = service.exportRevenueXlsx();

        assertTrue(bytes.length > 0);
        // XLSX starts with ZIP signature 'PK'
        assertTrue(bytes[0] == 'P' && bytes[1] == 'K');
    }
}
