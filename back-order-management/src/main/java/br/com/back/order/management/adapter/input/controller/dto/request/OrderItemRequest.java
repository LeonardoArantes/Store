package br.com.back.order.management.adapter.input.controller.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank(message = "{0013}")
        @Length(max = 50, message = "{0014}")
        @Pattern(
                regexp = "^[A-Za-z0-9-]+$",
                message = "{0015}"
        )
        String sku,

        @NotNull(message = "{0016}")
        @Positive(message = "{0017}")
        Integer quantity,

        BigDecimal unitPrice) {
}
