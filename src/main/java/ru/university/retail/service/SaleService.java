package ru.university.retail.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.LowStockEvent;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class SaleService {
    private final SaleRepository repository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    // продажа списывает остатки, поэтому сбрасываем кеш товаров и аналитики
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "analytics", allEntries = true)
    })
    @Transactional
    public SaleResponse create(SaleRequest request) {
        log.info("Создание продажи: storeId={}, cashierId={}, позиций={}",
                request.storeId(), request.cashierId(), request.items().size());
        Store store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new RuntimeException("Store not found"));
        User cashier = userRepository.findById(request.cashierId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Sale sale = Sale.builder()
                .store(store)
                .cashier(cashier)
                .soldAt(LocalDateTime.now())
                .build();

        List<SaleItem> items = new ArrayList<>();
        for (SaleRequest.Item item : request.items()) {
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            if (product.getStockQuantity() < item.quantity()) {
                throw new RuntimeException("Not enough stock for product " + product.getTitle());
            }
            product.setStockQuantity(product.getStockQuantity() - item.quantity());
            if (product.getStockQuantity() <= 5) {
                log.warn("Низкий остаток товара id={} ({}): осталось {} шт.",
                        product.getId(), product.getTitle(), product.getStockQuantity());
                eventPublisher.publishEvent(
                        new LowStockEvent(product.getId(), product.getTitle(), product.getStockQuantity()));
            }
            items.add(SaleItem.builder()
                    .sale(sale)
                    .product(product)
                    .quantity(item.quantity())
                    .priceAtSaleTime(product.getPrice())
                    .build());
        }
        sale.setItems(items);

        Sale saved = repository.save(sale);
        log.info("Продажа id={} успешно сохранена", saved.getId());
        eventPublisher.publishEvent(new ReportRequestedEvent("sale-" + saved.getId(), LocalDateTime.now()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> findAll(Long storeId, LocalDate from, LocalDate to, Pageable pageable) {
        log.info("Поиск продаж: storeId={}, from={}, to={}", storeId, from, to);
        LocalDateTime fromTime = from == null ? null : from.atStartOfDay();
        LocalDateTime toTime = to == null ? null : to.plusDays(1).atStartOfDay();
        Specification<Sale> spec = Specification.allOf(
                (root, q, cb) -> storeId == null ? null : cb.equal(root.get("store").get("id"), storeId),
                (root, q, cb) -> fromTime == null ? null : cb.greaterThanOrEqualTo(root.get("soldAt"), fromTime),
                (root, q, cb) -> toTime == null ? null : cb.lessThan(root.get("soldAt"), toTime));
        return repository.findAll(spec, pageable).map(this::toResponse);
    }

    private SaleResponse toResponse(Sale sale) {
        List<SaleResponse.Item> items = sale.getItems().stream()
                .map(i -> new SaleResponse.Item(i.getProduct().getTitle(), i.getQuantity(), i.getPriceAtSaleTime()))
                .toList();
        int total = items.stream().mapToInt(i -> i.quantity() * i.priceAtSaleTime()).sum();
        return new SaleResponse(sale.getId(),
                sale.getStore().getAddress(),
                sale.getCashier().getUsername(),
                sale.getSoldAt(),
                total,
                items);
    }
}
