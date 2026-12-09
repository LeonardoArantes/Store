package br.com.back.product.management.adapter.input.controller.dto.response;

import java.util.List;

public record ProductListResponse(
        List<ProductItemResponse> data,
        int page,
        int size,
        long totalElements,
        int totalPages
) { }
