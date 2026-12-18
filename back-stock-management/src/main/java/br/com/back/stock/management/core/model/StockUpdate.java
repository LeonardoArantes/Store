package br.com.back.stock.management.core.model;

import java.math.BigDecimal;

public record StockUpdate(
        String messageId,
        String sku,
        String batch,
        Integer amountStock,
        BigDecimal unitValue) {
}
