package br.com.back.order.management.core.model;

import java.util.List;

public record OrderEvent(OrderEventType eventType, Long orderId, String supplier, List<OrderItem> items,
                         String idempotencyKey) {
}
