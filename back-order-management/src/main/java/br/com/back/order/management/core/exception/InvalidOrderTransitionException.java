package br.com.back.order.management.core.exception;

public class InvalidOrderTransitionException extends OrderManagementException {
    public InvalidOrderTransitionException(String code, Object... arguments) {
        super(code, arguments);
    }
}
