package br.com.back.product.management.adapter.input.controller.dto.response;

import java.math.BigDecimal;

public record ProductItemResponse(
        String sku,
        String name,
        String description,
        String category,
        String brand,
        String barCode,
        BigDecimal costPrice,
        BigDecimal sellPrice,
        BigDecimal weight
) { }
