package ru.university.retail.repository.spec;

import org.springframework.data.jpa.domain.Specification;

import ru.university.retail.model.Product;

public class ProductSpecifications {
    private static final int LOW_STOCK_THRESHOLD = 5;

    public static Specification<Product> withFilter(
            Long categoryId,
            Long supplierId,
            Boolean lowStock) {

        return Specification.allOf(
                categoryIdEquals(categoryId),
                supplierIdEquals(supplierId),
                lowStock(lowStock));
    }

    private static Specification<Product> categoryIdEquals(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null
                : cb.equal(root.get("category").get("id"), categoryId);
    }

    private static Specification<Product> supplierIdEquals(Long supplierId) {
        return (root, query, cb) -> supplierId == null ? null
                : cb.equal(root.get("supplier").get("id"), supplierId);
    }

    // «заканчивается на складе»: условие добавляется только при lowStock=true
    private static Specification<Product> lowStock(Boolean lowStock) {
        return (root, query, cb) -> lowStock == null || !lowStock ? null
                : cb.lessThanOrEqualTo(root.get("stockQuantity"), LOW_STOCK_THRESHOLD);
    }
}
