package ru.university.retail.dto;

public record LowStockEvent(Long productId, String productTitle, int remainingStock) {
}
