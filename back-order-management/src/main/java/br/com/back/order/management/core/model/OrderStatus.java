package br.com.back.order.management.core.model;

public enum OrderStatus {
    ORDER_ISSUED,
    ORDER_APPROVED,
    ORDER_APPROVED_LESS_ITEMS,
    ORDER_WAITING_PAYMENT,
    ORDER_FINALIZED,
    ORDER_CANCELED
}
