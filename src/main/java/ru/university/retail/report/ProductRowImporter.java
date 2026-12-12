package ru.university.retail.report;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;

@Component
@RequiredArgsConstructor
public class ProductRowImporter {
    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void importRow(String title, String categoryName, String supplierName, int price, int stockQuantity) {
        Category category = categoryRepository.findByName(categoryName).orElseGet(
                () -> categoryRepository.save(
                        Category.builder().name(categoryName).build()));
        Supplier supplier = supplierRepository.findByName(supplierName).orElseGet(
                () -> supplierRepository.save(
                        Supplier.builder().name(supplierName).build()));
        repository.save(Product.builder()
                .title(title)
                .category(category)
                .supplier(supplier)
                .price(price)
                .stockQuantity(stockQuantity)
                .lastRestockedAt(LocalDate.now())
                .build());
    }
}
