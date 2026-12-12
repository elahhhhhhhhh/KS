package ru.university.retail.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.university.retail.model.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    @Query("select si.product, sum(si.quantity * si.priceAtSaleTime) from SaleItem si "
            + "where si.sale.soldAt >= :from group by si.product "
            + "order by sum(si.quantity * si.priceAtSaleTime) desc")
    List<Object[]> revenueByProduct(@Param("from") LocalDateTime from);

    @Query("select coalesce(sum(si.quantity), 0) from SaleItem si "
            + "where si.product.id = :productId and si.sale.soldAt >= :from")
    long sumQuantityByProductSince(@Param("productId") Long productId, @Param("from") LocalDateTime from);

}
