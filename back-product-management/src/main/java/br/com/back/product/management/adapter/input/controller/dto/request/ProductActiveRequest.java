package br.com.back.product.management.adapter.input.controller.dto.request;

import jakarta.validation.constraints.NotNull;

public record ProductActiveRequest(
        @NotNull(message = "{0024}")
        Boolean isActive
) {
}
