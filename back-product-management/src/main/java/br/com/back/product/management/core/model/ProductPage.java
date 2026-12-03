package br.com.back.product.management.core.model;

import java.util.List;

public record ProductPage(
        List<Product> data,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
