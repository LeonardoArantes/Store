package br.com.back.order.management.core.exception;

public class OrderNotFoundException extends OrderManagementException {
    public OrderNotFoundException(Long orderId) {
        super(ErrorCode.ORDER_NOT_FOUND, String.valueOf(orderId));
    }
}
