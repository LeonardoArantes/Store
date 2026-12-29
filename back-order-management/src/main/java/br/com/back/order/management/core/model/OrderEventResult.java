package br.com.back.order.management.core.model;

import java.math.BigDecimal;

public record OrderEventResult(Long orderId, OrderStatus status, BigDecimal orderValue) {
    public static OrderEventResult from(PurchaseOrder order) {
        return new OrderEventResult(order.id(), order.status(), order.orderValue());
    }
}
