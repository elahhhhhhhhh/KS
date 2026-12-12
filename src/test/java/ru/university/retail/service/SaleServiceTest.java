package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import ru.university.retail.dto.ReportRequestedEvent;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.dto.SaleResponse;
import ru.university.retail.model.Product;
import ru.university.retail.model.Sale;
import ru.university.retail.model.SaleItem;
import ru.university.retail.model.Store;
import ru.university.retail.model.User;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository repository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SaleService service;

    private Store store;
    private User cashier;
    private Product product;

    @BeforeEach
    void setUp() {
        store = Store.builder().id(1L).address("ул. Ленина, 1").build();
        cashier = User.builder().id(1L).username("cashier").password("pass").build();
        product = Product.builder().id(10L).title("Кофе").price(300).stockQuantity(10).build();
    }

    @Test
    @DisplayName("create: должен создавать продажу, списывать остаток и публиковать ReportRequestedEvent")
    void create_ShouldSaveSaleDeductStockAndPublishEvent() {
        SaleRequest request = new SaleRequest(1L, 1L, List.of(new SaleRequest.Item(10L, 2)));

        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(repository.save(any(Sale.class))).thenAnswer(inv -> {
            Sale s = inv.getArgument(0);
            s.setId(5L);
            return s;
        });

        SaleResponse response = service.create(request);

        assertEquals(5L, response.id());
        assertEquals(600, response.total());
        assertEquals(8, product.getStockQuantity());
        verify(eventPublisher).publishEvent(any(ReportRequestedEvent.class));
    }

    @Test
    @DisplayName("create: должен выбрасывать RuntimeException при нехватке товара на складе")
    void create_WhenNotEnoughStock_ShouldThrowException() {
        SaleRequest request = new SaleRequest(1L, 1L, List.of(new SaleRequest.Item(10L, 50)));

        when(storeRepository.findById(1L)).thenReturn(Optional.of(store));
        when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThrows(RuntimeException.class, () -> service.create(request));
    }

    @Test
    @DisplayName("findAll: должен возвращать страницу продаж")
    void findAll_ShouldReturnPageOfSales() {
        Pageable pageable = PageRequest.of(0, 10);
        Sale sale = Sale.builder()
                .id(1L)
                .store(store)
                .cashier(cashier)
                .soldAt(LocalDateTime.now())
                .items(List.of(SaleItem.builder().product(product).quantity(1).priceAtSaleTime(300).build()))
                .build();

        when(repository.findAll(ArgumentMatchers.<Specification<Sale>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sale)));

        Page<SaleResponse> result = service.findAll(1L, LocalDate.now(), LocalDate.now(), pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("cashier", result.getContent().get(0).cashierName());
    }
}
