package br.com.back.order.management.core.exception;

public class InvalidOrderEventException extends OrderManagementException {
    public InvalidOrderEventException(String code, Object... arguments) {
        super(code, arguments);
    }
}
