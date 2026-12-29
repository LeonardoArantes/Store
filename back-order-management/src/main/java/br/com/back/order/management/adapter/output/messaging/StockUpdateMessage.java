package br.com.back.order.management.adapter.output.messaging;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record StockUpdateMessage(
        @NotBlank(message = "{0033}")
        String messageId,
        @JsonProperty("SKU") @JsonAlias("sku") @NotBlank(message = "{0013}")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "{0015}") String sku,
        @NotBlank(message = "{0034}")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "{0035}")
        String batch,
        @JsonProperty("amount_stock") @NotNull(message = "{0036}")
        @PositiveOrZero(message = "{0037}") Integer amountStock,
        @JsonProperty("unit_value") @NotNull(message = "{0038}")
        @DecimalMin(value = "0.0", message = "{0039}") BigDecimal unitValue) {
    public static StockUpdateMessage from(String sku, int quantity, BigDecimal unitPrice) {
        return new StockUpdateMessage(UUID.randomUUID().toString(), sku,
                "order-" + UUID.randomUUID(), quantity, unitPrice);
    }
}
