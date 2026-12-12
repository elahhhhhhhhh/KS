package ru.university.retail.dto;

import java.math.BigDecimal;

import ru.university.retail.model.Product;

public record AbcAnalysisDTO(
    Product product,
    BigDecimal totalRevenue,
    String abcClass
) {

}
