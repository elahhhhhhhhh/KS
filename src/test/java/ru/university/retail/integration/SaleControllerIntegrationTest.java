package ru.university.retail.integration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Sale;
import ru.university.retail.model.SaleItem;
import ru.university.retail.model.Store;
import ru.university.retail.model.Supplier;
import ru.university.retail.model.User;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SaleControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private SupplierRepository supplierRepository;
    @Autowired private StoreRepository storeRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private SaleRepository saleRepository;

    @Test
    void getAllSales_ShouldReturnPagedSales() throws Exception {
        Category cat = categoryRepository.save(Category.builder().name("Мебель").build());
        Supplier sup = supplierRepository.save(Supplier.builder().name("ООО Уют").build());
        Store store = storeRepository.save(Store.builder().address("ул. Ленина, 10").build());
        User user = userRepository.save(User.builder().username("admin").password("pass").build());
        Product prod = productRepository.save(Product.builder()
                .title("Диван").category(cat).supplier(sup).price(15000).stockQuantity(5).build());

        Sale sale = Sale.builder().store(store).cashier(user).soldAt(LocalDateTime.now()).build();
        sale.setItems(List.of(SaleItem.builder().sale(sale).product(prod).quantity(1).priceAtSaleTime(15000).build()));
        saleRepository.save(sale);

        mockMvc.perform(get("/api/sales").param("size", "20")
                .with(user("admin").authorities(new SimpleGrantedAuthority("PRODUCT:READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].storeAddress").value("ул. Ленина, 10"))
                .andExpect(jsonPath("$.content[0].total").value(15000));
    }
}
