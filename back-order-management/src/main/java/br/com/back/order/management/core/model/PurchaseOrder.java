package br.com.back.order.management.core.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class PurchaseOrder {
    private final Long id;
    private final String supplier;
    private final String idempotencyKey;
    private final LocalDate orderDate;
    private OrderStatus status;
    private BigDecimal orderValue;
    private LocalDateTime updateDate;
    private final List<OrderItem> items;

    public PurchaseOrder(Long id, String supplier, String idempotencyKey, LocalDate orderDate,
                         LocalDateTime updateDate, OrderStatus status, BigDecimal orderValue,
                         List<OrderItem> items) {
        this.id = id;
        this.supplier = supplier;
        this.idempotencyKey = idempotencyKey;
        this.orderDate = orderDate;
        this.updateDate = updateDate;
        this.status = status;
        this.orderValue = orderValue;
        this.items = new ArrayList<>(items);
    }

    public Long id() { return id; }
    public String supplier() { return supplier; }
    public String idempotencyKey() { return idempotencyKey; }
    public LocalDate orderDate() { return orderDate; }
    public LocalDateTime updateDate() { return updateDate; }
    public OrderStatus status() { return status; }
    public BigDecimal orderValue() { return orderValue; }
    public List<OrderItem> items() { return List.copyOf(items); }

    public void transitionTo(OrderStatus newStatus, LocalDateTime changedAt) {
        status = newStatus;
        updateDate = changedAt;
    }

    public void replaceReceivedQuantities(List<OrderItem> receivedItems, LocalDateTime changedAt) {
        var receivedBySku = receivedItems.stream().collect(java.util.stream.Collectors.toMap(
                OrderItem::sku, OrderItem::quantity));
        boolean reduced = false;
        for (int index = 0; index < items.size(); index++) {
            OrderItem ordered = items.get(index);
            int receivedQuantity = receivedBySku.get(ordered.sku());
            if (receivedQuantity < ordered.quantity()) {
                items.set(index, new OrderItem(ordered.sku(), receivedQuantity, ordered.unitPrice()));
                reduced = true;
            }
        }
        status = reduced ? OrderStatus.ORDER_APPROVED_LESS_ITEMS : OrderStatus.ORDER_APPROVED;
        orderValue = items.stream().map(OrderItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        updateDate = changedAt;
    }


}
