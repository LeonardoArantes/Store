package br.com.back.stock.management.adapter.input.listener.dto.request;

import br.com.back.stock.management.core.model.StockUpdate;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record StockUpdateRequest(

        @NotBlank(message = "messageId is required")
        String messageId,

        @JsonProperty("SKU")
        @JsonAlias("sku")
        @NotBlank(message = "sku is required")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "sku must contain only letters and digits")
        String sku,

        @NotBlank(message = "batch is required")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "batch must contain only letters and digits")
        String batch,

        @NotNull(message = "amount_stock is required")
        @PositiveOrZero(message = "amount_stock must not be negative")
        Integer amountStock,

        @NotNull(message = "unit_value is required")
        @DecimalMin(value = "0.0", message = "unit_value must not be negative")
        BigDecimal unitValue) {

}
